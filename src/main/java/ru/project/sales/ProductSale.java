package ru.project.sales;

import java.time.LocalDate;

/** Один объект — одна строка исходного набора продаж. */
public record ProductSale(String region, String country, String itemType,
                          String salesChannel, String orderPriority,
                          LocalDate orderDate, int unitsSold, double totalProfit) {
    public ProductSale {
        if (region == null || country == null || itemType == null ||
            salesChannel == null || orderPriority == null || orderDate == null) {
            throw new IllegalArgumentException("Поля продажи не должны быть пустыми");
        }
        if (unitsSold < 0 || totalProfit < 0) {
            throw new IllegalArgumentException("Числовые показатели не могут быть отрицательными");
        }
    }
}