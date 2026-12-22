package ru.netology.orders;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class OrderService {

    private record Product(String name, BigDecimal price, int discount) {

        static Product parse(String line) {
            String[] fields = line.split(",");
            return new Product(fields[0], new BigDecimal(fields[1]), Integer.parseInt(fields[2]));
        }
    }

    private record OrderData(String id, String user, Product product) {
    }

    private final Executor executor;

    public OrderService(Executor executor) {
        this.executor = executor;
    }

    public List<Order> fetchAllDataAsync(List<String> ids) {
        Order[] orders = new Order[ids.size()];
        List<CompletableFuture<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < ids.size(); i++) {
            int index = i;
            String id = ids.get(i);
            CompletableFuture<String> user = CompletableFuture.supplyAsync(
                    () -> read("users.properties", id), executor);
            CompletableFuture<Product> product = CompletableFuture.supplyAsync(
                    () -> read("products.properties", id), executor)
                    .thenApply(Product::parse);

            CompletableFuture<Void> task = user
                    .thenCombine(product, (name, item) -> new OrderData(id, name, item))
                    .thenApplyAsync(this::calculatePrice, executor)
                    .thenAccept(order -> save(orders, index, order))
                    .exceptionally(error -> {
                        log(id, "ошибка - " + error.getCause().getMessage());
                        return null;
                    });
            tasks.add(task);
        }

        CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).join();
        return successfulOrders(orders);
    }

    public List<Order> fetchAllDataSync(List<String> ids) {
        Order[] orders = new Order[ids.size()];
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            try {
                String user = read("users.properties", id);
                Product product = Product.parse(read("products.properties", id));
                Order order = calculatePrice(new OrderData(id, user, product));
                save(orders, i, order);
            } catch (RuntimeException e) {
                log(id, "ошибка - " + e.getMessage());
            }
        }
        return successfulOrders(orders);
    }

    private String read(String file, String id) {
        delay(100);
        Properties data = new Properties();
        try (var stream = OrderService.class.getResourceAsStream("/" + file)) {
            if (stream == null) {
                throw new IllegalStateException("не найден файл " + file);
            }
            data.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        String value = data.getProperty(id);
        if (value == null) {
            throw new IllegalArgumentException("нет записи в " + file);
        }
        log(id, file + " - " + value);
        return value;
    }

    private Order calculatePrice(OrderData data) {
        delay(50); // Имитируем обращение к сервису скидок
        Product product = data.product();
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(100 - product.discount()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        log(data.id(), "цена со скидкой - " + total + " руб.");
        return new Order(data.id(), data.user(), product.name(), total);
    }

    private void save(Order[] orders, int index, Order order) {
        orders[index] = order;
        log(order.id(), "заказ сохранен - " + order.user() + ", " + order.product());
    }

    private List<Order> successfulOrders(Order[] orders) {
        return Arrays.stream(orders).filter(Objects::nonNull).toList();
    }

    private void delay(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("операция прервана", e);
        }
    }

    private void log(String id, String message) {
        System.out.printf("  [%s] ID=%s - %s%n", Thread.currentThread().getName(), id, message);
    }
}
