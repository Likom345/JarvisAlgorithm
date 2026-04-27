import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class DatasetGenerator {

    private static final Path DATASETS_DIR = Paths.get("datasets");
    private static final int DATASET_COUNT = 100;
    private static final int STEP = 100;
    private static final int MIN_COORD = -100_000;
    private static final int MAX_COORD = 100_000;

    public static void main(String[] args) {
        try {
            Files.createDirectories(DATASETS_DIR);

            for (int i = 1; i <= DATASET_COUNT; i++) {
                int pointCount = i * STEP;
                Path file = DATASETS_DIR.resolve(String.format("test_%03d_%d.txt", i, pointCount));
                writeDataset(file, pointCount, new Random(i));
            }

            System.out.println("Набор данных сгенерирован в " + DATASETS_DIR.toAbsolutePath());
        } catch (IOException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private static void writeDataset(Path file, int pointCount, Random random) throws IOException {
        Set<String> used = new HashSet<>();

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(file))) {
            writer.println(pointCount);

            while (used.size() < pointCount) {
                int x = randomCoordinate(random);
                int y = randomCoordinate(random);
                String key = x + " " + y;

                if (used.add(key)) {
                    writer.println(key);
                }
            }
        }
    }

    private static int randomCoordinate(Random random) {
        return random.nextInt(MAX_COORD - MIN_COORD + 1) + MIN_COORD;
    }
}
