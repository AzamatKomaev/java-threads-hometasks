package ru.netology.queue;

import java.util.concurrent.BlockingQueue;

public class Producer implements Runnable {

    private final BlockingQueue<Integer> queue;
    private final int first;
    private final int count;

    public Producer(BlockingQueue<Integer> queue, int first, int count) {
        this.queue = queue;
        this.first = first;
        this.count = count;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < count; i++) {
                int number = first + i;
                queue.put(number);
                System.out.printf("  [%s] добавлена задача %d%n", Thread.currentThread().getName(), number);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
