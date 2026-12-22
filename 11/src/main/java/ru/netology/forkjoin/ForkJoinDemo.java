package ru.netology.forkjoin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;

public class ForkJoinDemo {

    public static void main(String[] args) throws IOException {
        System.out.println("Этап 1. Чтение результатов из задания 09");
        String[] results = readResults();
        System.out.println("  Всего запросов - " + results.length);

        System.out.println("Этап 2. Подсчет курсов по батчам");
        try (ForkJoinPool pool = new ForkJoinPool(4)) {
            int count = pool.invoke(new RateCountTask(results));

            System.out.println("Этап 3. Проверка результата");
            long errors = Arrays.stream(results).filter(line -> line.contains("ошибка:")).count();
            System.out.println("  Получено курсов - " + count);
            System.out.println("  Ошибок - " + errors);
            System.out.println("  Количество запросов совпадает - " + (count + errors == results.length));
        }
    }

    private static String[] readResults() throws IOException {
        var stream = ForkJoinDemo.class.getResourceAsStream("/aggregator.txt");
        if (stream == null) {
            throw new IOException("Не найден файл aggregator.txt");
        }
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> line.contains(" -> ")).toArray(String[]::new);
        }
    }
}
