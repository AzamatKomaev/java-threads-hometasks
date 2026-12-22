package ru.netology.loom;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

public class LoomDemo {

    private static final int PLATFORM_BATCH = 200;

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        int count = args.length > 1 ? Integer.parseInt(args[1]) : 10_000;
        if (count < 1) {
            throw new IllegalArgumentException("Количество задач должно быть положительным");
        }

        if (args.length == 0) {
            measure("virtual", count);
            measure("platform", count);
            measure("scope", count);
            ScopeDemo.checkCancellation();
        } else {
            measure(args[0], count);
        }
    }

    private static void measure(String mode, int count) throws InterruptedException, ExecutionException {
        var os = ManagementFactory.getPlatformMXBean(com.sun.management.OperatingSystemMXBean.class);
        AtomicInteger completed = new AtomicInteger();
        Runnable task = () -> {
            System.out.println(Thread.currentThread().getName());
            try {
                Thread.sleep(20);
                completed.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        long cpuStart = os.getProcessCpuTime();
        long start = System.nanoTime();
        switch (mode) {
            case "virtual" -> runThreads(task, count, count, true);
            case "virtual-batch" -> runThreads(task, count, PLATFORM_BATCH, true);
            case "platform" -> runThreads(task, count, PLATFORM_BATCH, false);
            case "scope" -> ScopeDemo.run(task, count);
            default -> throw new IllegalArgumentException("Неизвестный режим " + mode);
        }
        long elapsed = System.nanoTime() - start;
        long cpu = os.getProcessCpuTime() - cpuStart;

        if (completed.get() != count) {
            throw new IllegalStateException("Завершено только " + completed.get() + " из " + count);
        }
        System.err.printf("%s - выполнено %d задач, время %d мс, CPU %d мс%n",
                mode, completed.get(), elapsed / 1_000_000, cpu / 1_000_000);
    }

    private static void runThreads(Runnable task, int count, int batchSize, boolean virtual)
            throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        try {
            for (int i = 0; i < count; i++) {
                Thread thread;
                if (virtual) {
                    thread = Thread.ofVirtual().name("virtual-" + i).start(task);
                } else {
                    thread = new Thread(task, "platform-" + i);
                    thread.start();
                }
                threads.add(thread);

                if (threads.size() == batchSize || i == count - 1) {
                    for (Thread worker : threads) {
                        worker.join();
                    }
                    threads.clear();
                }
            }
        } finally {
            threads.forEach(Thread::interrupt);
        }
    }
}
