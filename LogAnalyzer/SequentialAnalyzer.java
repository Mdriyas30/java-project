import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SequentialAnalyzer {

    public static Map<String, Integer> run(Path folder) throws Exception {
        Map<String, Integer> keywordCounts = new HashMap<>();

        long start = System.currentTimeMillis();

        try (Stream<Path> paths = Files.list(folder)) {
            for (Path file : paths.filter(Files::isRegularFile).toList()) {
                try (Stream<String> lines = Files.lines(file)) {
                    lines.forEach(line -> {
                        for (String word : line.split("\\W+")) {
                            if (!word.isBlank()) {
                                keywordCounts.merge(word.toLowerCase(),
                                                    1, Integer::sum);
                            }
                        }
                    });
                }
            }
        }

        long end = System.currentTimeMillis();
        System.out.println("\nSequential Execution Time: " + (end - start) + " ms");

        return keywordCounts;
    }
}
