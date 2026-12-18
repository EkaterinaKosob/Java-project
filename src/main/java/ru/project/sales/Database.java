package ru.project.sales;

import java.sql.*;
import java.util.List;

/** Отвечает за создание SQLite, таблиц и загрузку объектов в БД. */
public class Database {
    private final String url;
    public Database(String file) { this.url = "jdbc:sqlite:" + file; }

    public Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public void createSchema() throws SQLException {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS regions(
                  region_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL UNIQUE)
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS countries(
                  country_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL UNIQUE,
                  region_id INTEGER NOT NULL REFERENCES regions(region_id))
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS item_types(
                  item_type_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL UNIQUE)
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sales_channels(
                  channel_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL UNIQUE)
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS priorities(
                  priority_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL UNIQUE)
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sales(
                  sale_id INTEGER PRIMARY KEY AUTOINCREMENT,
                  country_id INTEGER NOT NULL REFERENCES countries(country_id),
                  item_type_id INTEGER NOT NULL REFERENCES item_types(item_type_id),
                  channel_id INTEGER NOT NULL REFERENCES sales_channels(channel_id),
                  priority_id INTEGER NOT NULL REFERENCES priorities(priority_id),
                  order_date TEXT NOT NULL,
                  units_sold INTEGER NOT NULL CHECK(units_sold >= 0),
                  total_profit REAL NOT NULL CHECK(total_profit >= 0))
                """);
        }
    }

    public void insertAll(List<ProductSale> sales) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                // При повторном запуске очищаем факты, чтобы не дублировать продажи.
                try (Statement clear = c.createStatement()) { clear.executeUpdate("DELETE FROM sales"); }
                for (ProductSale s : sales) {
                    int regionId = id(c, "regions", "name", s.region(), null);
                    int countryId = id(c, "countries", "name", s.country(), regionId);
                    int itemId = id(c, "item_types", "name", s.itemType(), null);
                    int channelId = id(c, "sales_channels", "name", s.salesChannel(), null);
                    int priorityId = id(c, "priorities", "name", s.orderPriority(), null);
                    try (PreparedStatement ps = c.prepareStatement("""
                        INSERT INTO sales(country_id,item_type_id,channel_id,priority_id,order_date,units_sold,total_profit)
                        VALUES(?,?,?,?,?,?,?)""")) {
                        ps.setInt(1,countryId); ps.setInt(2,itemId); ps.setInt(3,channelId);
                        ps.setInt(4,priorityId); ps.setString(5,s.orderDate().toString());
                        ps.setInt(6,s.unitsSold()); ps.setDouble(7,s.totalProfit()); ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback(); throw e;
            } finally { c.setAutoCommit(true); }
        }
    }

    private int id(Connection c, String table, String column, String value, Integer regionId) throws SQLException {
        String select = "SELECT " + table.substring(0, table.length()-1) + "_id FROM " + table + " WHERE " + column + "=?";
        // У таблиц с нестандартными именами используем явное имя первичного ключа.
        String key = switch(table) {
            case "regions" -> "region_id"; case "countries" -> "country_id";
            case "item_types" -> "item_type_id"; case "sales_channels" -> "channel_id";
            default -> "priority_id";
        };
        try (PreparedStatement ps = c.prepareStatement("SELECT "+key+" FROM "+table+" WHERE "+column+"=?")) {
            ps.setString(1,value); try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return rs.getInt(1); }
        }
        String sql = regionId == null ? "INSERT INTO "+table+"("+column+") VALUES(?)"
                                     : "INSERT INTO "+table+"("+column+",region_id) VALUES(?,?)";
        try (PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,value); if(regionId!=null) ps.setInt(2,regionId); ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){ if(rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Не удалось добавить значение справочника: "+value);
    }
}