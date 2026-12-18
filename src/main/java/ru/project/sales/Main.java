package ru.project.sales;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Path csv = Path.of(args.length>0 ? args[0] : "data/sales.csv");
        try {
            CsvLoader loader=new CsvLoader();
            var sales=loader.load(csv);
            Database db=new Database("database/sales.db");
            db.createSchema();
            db.insertAll(sales);
            AnalyticsService analytics=new AnalyticsService(db);

            header("АНАЛИЗ МИРОВЫХ ПРОДАЖ");
            System.out.println("Загружено записей: " + sales.size());

            print("Прибыль по типам товаров", analytics.profitByItemType(), 2);
            print("Продано единиц по регионам", analytics.unitsByRegion(), 0);
            print("Прибыль по каналам продаж", analytics.profitByChannel(), 2);
            print("Прибыль по годам", analytics.profitByYear(), 2);

            section("Страна с наибольшим количеством проданных единиц");
            System.out.println(analytics.topCountry());

            section("Задача: самый высокий доход от 420 до 440 тыс.");
            System.out.println("Регионы: Ближний Восток и Северная Африка, Субсахарская Африка");
            System.out.println(analytics.topCountryInProfitRange());

            new ChartGenerator().saveBarChart(analytics.unitsByRegion(),
                "Продажи по регионам (единицы)", "charts/units_by_region.png");

            System.out.println();
            System.out.println("Диаграмма: charts/units_by_region.png");
            System.out.println("База данных: database/sales.db");
        } catch(Exception e) {
            System.err.println("Ошибка выполнения: "+e.getMessage());
            e.printStackTrace();
        }
    }
    private static void header(String title) {
        String line = "=".repeat(64);
        System.out.println(line);
        System.out.println("  " + title);
        System.out.println(line);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("-".repeat(64));
    }

    /** Выводит таблицу «название — значение» с выровненными столбцами. */
    private static void print(String title, Map<String,Double> values, int decimals) {
        section(title);
        String row = "%-32s %,18." + decimals + "f%n";
        values.forEach((name, value) -> System.out.printf(row, name, value));
    }
}
