package ru.netology.orders;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class OrderDemo {

    public static void main(String[] args) {
        List<String> ids = List.of("101", "102", "103", "104", "105");
        ThreadFactory factory = Thread.ofPlatform().name("order-", 1).daemon().factory();

        try (ExecutorService executor = Executors.newFixedThreadPool(4, factory)) {
            OrderService service = new OrderService(executor);

            System.out.println("Этап 1. Последовательная обработка заказов");
            long start = System.nanoTime();
            List<Order> sync = service.fetchAllDataSync(ids);
            long syncTime = (System.nanoTime() - start) / 1_000_000;

            System.out.println();
            System.out.println("Этап 2. Обработка заказов через CompletableFuture");
            start = System.nanoTime();
            List<Order> async = service.fetchAllDataAsync(ids);
            long asyncTime = (System.nanoTime() - start) / 1_000_000;

            System.out.println();
            System.out.println("Этап 3. Сравнение результатов");
            System.out.println("  Сохранено заказов - " + async.size() + " из " + ids.size());
            System.out.println("  Результаты совпадают - " + sync.equals(async));
            System.out.println("  Последовательно - " + syncTime + " мс");
            System.out.println("  Асинхронно - " + asyncTime + " мс");
        }
    }
}
