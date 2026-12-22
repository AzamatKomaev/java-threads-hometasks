package ru.netology.loom;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;

public class ScopeDemo {

    public static void run(Runnable task, int count) throws InterruptedException, ExecutionException {
        var factory = Thread.ofVirtual().name("scope-", 0).factory();
        try (var scope = new StructuredTaskScope.ShutdownOnFailure("requests", factory)) {
            for (int i = 0; i < count; i++) {
                scope.fork(() -> {
                    task.run();
                    return null;
                });
            }
            scope.join().throwIfFailed();
        }
    }

    public static void checkCancellation() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            scope.fork(() -> {
                started.countDown();
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    System.err.println("Ожидающая задача прервана");
                    throw e;
                }
                return null;
            });
            scope.fork(() -> {
                started.await();
                throw new IllegalStateException("Ошибка при загрузке данных");
            });
            scope.join().throwIfFailed();
        } catch (ExecutionException e) {
            System.err.println("Ошибка в группе - " + e.getCause().getMessage());
        }
    }
}
