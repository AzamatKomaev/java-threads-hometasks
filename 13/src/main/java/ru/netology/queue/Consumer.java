package ru.netology.queue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

public class Consumer implements Runnable {

    public static final int STOP = -1;

    private final BlockingQueue<Integer> queue;
    private final List<Integer> processed = new ArrayList<>();

    public Consumer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int number = queue.take();
                if (number == STOP) {
                    return;
                }

                Thread.sleep(100); // Имитируем время обработки запроса
                int result = number * number;
                processed.add(number);
                System.out.printf("  [%s] квадрат числа %d - %d%n",
                        Thread.currentThread().getName(), number, result);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public List<Integer> getProcessed() {
        return List.copyOf(processed);
    }
}
