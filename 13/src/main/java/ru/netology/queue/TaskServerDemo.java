package ru.netology.queue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.stream.IntStream;

public class TaskServerDemo {

    private static final int PRODUCERS = 2;
    private static final int CONSUMERS = 3;
    private static final int TASKS_PER_PRODUCER = 6;

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);
        List<Consumer> consumers = new ArrayList<>();
        List<Thread> workers = new ArrayList<>();
        List<Thread> producers = new ArrayList<>();

        try {
            System.out.println("Этап 1. Запуск потребителей");
            for (int i = 1; i <= CONSUMERS; i++) {
                Consumer consumer = new Consumer(queue);
                consumers.add(consumer);
                workers.add(Thread.ofPlatform().name("consumer-" + i).start(consumer));
            }

            System.out.println("Этап 2. Создание и обработка задач");
            for (int i = 0; i < PRODUCERS; i++) {
                int first = i * TASKS_PER_PRODUCER + 1;
                Producer producer = new Producer(queue, first, TASKS_PER_PRODUCER);
                producers.add(Thread.ofPlatform().name("producer-" + (i + 1)).start(producer));
            }

            for (Thread producer : producers) {
                producer.join();
            }
            for (int i = 0; i < CONSUMERS; i++) {
                queue.put(Consumer.STOP);
            }
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException e) {
            producers.forEach(Thread::interrupt);
            workers.forEach(Thread::interrupt);
            throw e;
        }

        System.out.println("Этап 3. Проверка результатов");
        List<Integer> expected = IntStream.rangeClosed(1, PRODUCERS * TASKS_PER_PRODUCER).boxed().toList();
        List<Integer> processed = consumers.stream()
                .flatMap(consumer -> consumer.getProcessed().stream())
                .sorted()
                .toList();

        System.out.println("  Создано задач - " + expected.size());
        System.out.println("  Обработано задач - " + processed.size());
        System.out.println("  Каждая задача обработана один раз - " + processed.equals(expected));
        System.out.println("  Очередь пуста - " + queue.isEmpty());
    }
}
