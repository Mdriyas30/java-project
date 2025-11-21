import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class LogFileTask implements Callable<Map<String, Integer>> {

    private final Path file;

    public LogFileTask(Path file) {
        this.file = file;
    }

    @Override
    public Map<String, Integer> call() throws Exception {
        Map<String, Integer> map = new HashMap<>();

        try (Stream<String> lines = Files.lines(file)) {
            lines.forEach(line -> {
                // simple keyword match using splitting
                for (String word : line.split("\\W+")) {
                    if (!word.isBlank()) {
                        map.merge(word.toLowerCase(), 1, Integer::sum);
                    }
                }
            });
        }

        System.out.println("Processed: " + file.getFileName() +
                " | Thread: " + Thread.currentThread().getName());

        return map;
    }
}
