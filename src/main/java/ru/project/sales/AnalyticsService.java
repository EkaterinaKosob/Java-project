package ru.project.sales;

import java.sql.*;
import java.util.*;

/** Содержит аналитические SQL-запросы для варианта с мировыми продажами. */
public class AnalyticsService {
    private final Database database;
    public AnalyticsService(Database database) { this.database = database; }

    public Map<String, Double> profitByItemType() throws SQLException {
        return query("SELECT t.name, ROUND(SUM(s.total_profit),2) AS value " +
            "FROM sales s JOIN item_types t ON s.item_type_id=t.item_type_id " +
            "GROUP BY t.name ORDER BY value DESC");
    }
    public Map<String, Double> unitsByRegion() throws SQLException {
        return query("SELECT r.name, SUM(s.units_sold) AS value FROM sales s " +
            "JOIN countries c ON s.country_id=c.country_id JOIN regions r ON c.region_id=r.region_id " +
            "GROUP BY r.name ORDER BY value DESC");
    }
    public Map<String, Double> profitByChannel() throws SQLException {
        return query("SELECT ch.name, ROUND(SUM(s.total_profit),2) AS value FROM sales s " +
            "JOIN sales_channels ch ON s.channel_id=ch.channel_id GROUP BY ch.name ORDER BY value DESC");
    }
    public Map<String, Double> profitByYear() throws SQLException {
        return query("SELECT substr(order_date,1,4) AS name, ROUND(SUM(total_profit),2) AS value " +
            "FROM sales GROUP BY substr(order_date,1,4) ORDER BY name");
    }
    public String topCountry() throws SQLException {
        String sql = "SELECT c.name, SUM(s.units_sold) total FROM sales s " +
            "JOIN countries c ON s.country_id=c.country_id GROUP BY c.name ORDER BY total DESC LIMIT 1";
        try(Connection c=database.connect(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)) {
            return rs.next() ? rs.getString(1)+" — "+rs.getLong(2)+" единиц" : "Нет данных";
        }
    }
    /** Страна с самой высокой прибылью продажи в диапазоне 420–440 тыс. среди двух регионов. */
    public String topCountryInProfitRange() throws SQLException {
        String sql = """
            SELECT c.name, r.name, s.total_profit
            FROM sales s
            JOIN countries c ON s.country_id = c.country_id
            JOIN regions r ON c.region_id = r.region_id
            WHERE r.name IN ('Middle East and North Africa', 'Sub-Saharan Africa')
              AND s.total_profit BETWEEN 420000 AND 440000
            ORDER BY s.total_profit DESC
            LIMIT 1
            """;
        try(Connection c=database.connect(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)) {
            if (!rs.next()) return "Нет данных";
            return String.format("%s (%s): %,.2f", rs.getString(1), rs.getString(2), rs.getDouble(3));
        }
    }
    private Map<String, Double> query(String sql) throws SQLException {
        Map<String,Double> result = new LinkedHashMap<>();
        try(Connection c=database.connect(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)) {
            while(rs.next()) result.put(rs.getString(1),rs.getDouble(2));
        }
        return result;
    }
}