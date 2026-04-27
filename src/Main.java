import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    private static final Path DATASETS_DIR = Paths.get("datasets");
    private static final Path RESULTS_FILE = Paths.get("results", "jarvis_measurements.csv");

    public static void main(String[] args) {
        try {
            List<Path> datasetFiles = getDatasetFiles(DATASETS_DIR);

            if (datasetFiles.isEmpty()) {
                System.out.println("Файлы с наборами данных не найдены: " + DATASETS_DIR.toAbsolutePath());
                return;
            }

            List<Measurement> measurements = new ArrayList<>();

            printHeader();

            for (Path datasetFile : datasetFiles) {
                List<Point> points = readPoints(datasetFile);
                Point[] pointArray = points.toArray(new Point[0]);

                JarvisResult listResult = JarvisAlgorithm.convexHull(points);
                JarvisResult arrayResult = JarvisAlgorithm.convexHull(pointArray);

                Measurement measurement = new Measurement(
                        datasetFile.getFileName().toString(),
                        points.size(),
                        listResult,
                        arrayResult
                );

                measurements.add(measurement);
                printMeasurement(measurement);
            }

            writeCsv(measurements, RESULTS_FILE);
            System.out.println("Результаты тут: " + RESULTS_FILE.toAbsolutePath());
        } catch (IOException exception) {
            System.out.println("Ошибка при работе с файлом: " + exception.getMessage());
        }
    }

    private static List<Path> getDatasetFiles(Path datasetsDir) throws IOException {
        List<Path> files = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(datasetsDir, "*.txt")) {
            for (Path file : stream) {
                files.add(file);
            }
        }

        Collections.sort(files);
        return files;
    }

    private static List<Point> readPoints(Path file) throws IOException {
        try (Scanner scanner = new Scanner(file)) {
            int pointCount = scanner.nextInt();
            List<Point> points = new ArrayList<>(pointCount);

            for (int i = 0; i < pointCount; i++) {
                int x = scanner.nextInt();
                int y = scanner.nextInt();
                points.add(new Point(x, y));
            }

            return points;
        }
    }

    private static void writeCsv(List<Measurement> measurements, Path file) throws IOException {
        Files.createDirectories(file.getParent());

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(file))) {
            writer.println("file,n,hull,listIterations,arrayIterations,listTimeMs,arrayTimeMs,theoryNh,theoryN2");

            for (Measurement measurement : measurements) {
                int n = measurement.pointCount;
                int hull = measurement.listResult.getHull().size();

                writer.printf(
                        Locale.US,
                        "%s,%d,%d,%d,%d,%.6f,%.6f,%d,%d%n",
                        measurement.fileName,
                        n,
                        hull,
                        measurement.listResult.getIterations(),
                        measurement.arrayResult.getIterations(),
                        measurement.listResult.getTimeMs(),
                        measurement.arrayResult.getTimeMs(),
                        n * hull,
                        n * n
                );
            }
        }
    }

    private static void printHeader() {
        System.out.printf(
                "%-24s %8s %8s %14s %14s %14s %14s%n",
                "Файл",
                "Точек",
                "Вершин",
                "Итер. List",
                "Итер. массив",
                "Время List",
                "Время массив"
        );
    }

    private static void printMeasurement(Measurement measurement) {
        System.out.printf(
                Locale.US,
                "%-24s %8d %8d %14d %14d %14.6f %14.6f%n",
                measurement.fileName,
                measurement.pointCount,
                measurement.listResult.getHull().size(),
                measurement.listResult.getIterations(),
                measurement.arrayResult.getIterations(),
                measurement.listResult.getTimeMs(),
                measurement.arrayResult.getTimeMs()
        );
    }

    private static class Measurement {
        private final String fileName;
        private final int pointCount;
        private final JarvisResult listResult;
        private final JarvisResult arrayResult;

        private Measurement(String fileName, int pointCount, JarvisResult listResult, JarvisResult arrayResult) {
            this.fileName = fileName;
            this.pointCount = pointCount;
            this.listResult = listResult;
            this.arrayResult = arrayResult;
        }
    }
}
