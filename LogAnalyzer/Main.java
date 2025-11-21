import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class Main {

    private static final int THREAD_COUNT = 4; // adjust as needed

    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage: java Main <log-folder>");
            System.exit(1);
        }

        Path folder = Paths.get(args[0]);

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        ConcurrentHashMap<String, Integer> keywordCounts = new ConcurrentHashMap<>();

        List<Future<Map<String, Integer>>> futures = new ArrayList<>();

        long start = System.currentTimeMillis();

        // submit each file to a separate Callable
        try (Stream<Path> paths = Files.list(folder)) {
            paths.filter(Files::isRegularFile).forEach(path -> {
                futures.add(executor.submit(new LogFileTask(path)));
            });
        }

        // collect results from each thread
        for (Future<Map<String, Integer>> future : futures) {
            Map<String, Integer> fileResult = future.get();

            fileResult.forEach((k, v) ->
                keywordCounts.merge(k, v, Integer::sum)
            );
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        long end = System.currentTimeMillis();

        // print summary
        System.out.println("\n=== Keyword Summary ===");
        keywordCounts.forEach((k, v) -> System.out.println(k + ": " + v));

        System.out.println("\nTotal Execution Time (Concurrent): " + (end - start) + " ms");

        // write result file
        Files.write(
            Paths.get("output/result.txt"),
            keywordCounts.entrySet().stream()
                    .map(e -> e.getKey() + ": " + e.getValue())
                    .collect(Collectors.toList())
        );

        System.out.println("\nResults written to output/result.txt");
    }
}
