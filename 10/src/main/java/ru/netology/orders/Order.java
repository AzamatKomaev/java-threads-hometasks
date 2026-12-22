package ru.netology.orders;

import java.math.BigDecimal;

public record Order(String id, String user, String product, BigDecimal total) {
}
