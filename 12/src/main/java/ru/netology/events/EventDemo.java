package ru.netology.events;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class EventDemo {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("Этап 1. Подготовка событий пользователей");
        List<Event> events = List.of(
                new Event(1, "Анна", "Вход"),
                new Event(2, "Иван", "Вход"),
                new Event(3, "Анна", "Просмотр товара"),
                new Event(4, "Иван", "Просмотр товара"),
                new Event(5, "Анна", "Покупка"),
                new Event(6, "Мария", "Вход"),
                new Event(7, "Мария", "Просмотр товара"),
                new Event(8, "Иван", "Просмотр товара"),
                new Event(9, "Мария", "Покупка")
        );
        System.out.println("  Всего событий - " + events.size());

        System.out.println("Этап 2. Запись событий в журнал");
        EventLog log = new EventLog();
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            List<Future<?>> tasks = new ArrayList<>();
            for (Event event : events) {
                tasks.add(pool.submit(() -> {
                    log.record(event);
                    System.out.printf("  [%s] ID=%d - %s, %s%n", Thread.currentThread().getName(),
                            event.id(), event.user(), event.action());
                }));
            }
            for (Future<?> task : tasks) {
                task.get();
            }
        }

        System.out.println("Этап 3. Статистика по действиям");
        log.getCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> System.out.println("  " + entry.getKey() + " - " + entry.getValue()));

        Comparator<Event> byId = Comparator.comparingInt(Event::id);
        List<Event> recorded = log.getEvents().stream().sorted(byId).toList();
        List<Event> expected = events.stream().sorted(byId).toList();
        System.out.println("  Записано событий - " + recorded.size());
        System.out.println("  Журнал совпадает с исходным списком - " + recorded.equals(expected));
    }
}
