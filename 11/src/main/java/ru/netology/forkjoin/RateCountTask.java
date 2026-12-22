package ru.netology.forkjoin;

import java.util.concurrent.RecursiveTask;

public class RateCountTask extends RecursiveTask<Integer> {

    private static final long serialVersionUID = 1L;
    private static final int BATCH_SIZE = 5;

    private final String[] results;
    private final int from;
    private final int to;

    public RateCountTask(String[] results) {
        this(results, 0, results.length);
    }

    private RateCountTask(String[] results, int from, int to) {
        this.results = results;
        this.from = from;
        this.to = to;
    }

    @Override
    protected Integer compute() {
        if (from == to) {
            return 0;
        }
        if (to - from <= BATCH_SIZE) {
            int count = 0;
            for (int i = from; i < to; i++) {
                if (!results[i].contains("ошибка:")) {
                    count++;
                }
            }
            System.out.printf("  [%s] записи с %d по %d - получено курсов: %d%n",
                    Thread.currentThread().getName(), from + 1, to, count);
            return count;
        }

        int middle = from + (to - from) / 2;
        RateCountTask left = new RateCountTask(results, from, middle);
        RateCountTask right = new RateCountTask(results, middle, to);

        left.fork();
        int rightCount = right.compute();
        return left.join() + rightCount;
    }
}
