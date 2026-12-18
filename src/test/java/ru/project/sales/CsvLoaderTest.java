package ru.project.sales;

import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class CsvLoaderTest {
    @Test void readsSlashDateFromCsv() throws Exception {
        Path file=Files.createTempFile("sales-test",".csv");
        Files.writeString(file,"Region,Country,Item Type,Sales Channel,Order Priority,Order Date,Units Sold,Total Profit\n"+
            "Europe,France,Meat,Online,H,6/22/2017,100,2500.50\n");
        var result=new CsvLoader().load(file);
        assertEquals(1,result.size());
        assertEquals("France",result.get(0).country());
        assertEquals(java.time.LocalDate.of(2017,6,22),result.get(0).orderDate());
        assertEquals(100,result.get(0).unitsSold());
        assertEquals(2500.50,result.get(0).totalProfit(),0.001);
        Files.deleteIfExists(file);
    }

    @Test void readsDottedDateFromCsv() throws Exception {
        Path file=Files.createTempFile("sales-test",".csv");
        Files.writeString(file,"Region,Country,Item Type,Sales Channel,Order Priority,Order Date,Units Sold,Total Profit\n"+
            "Europe,France,Meat,Online,H,08.12.2010,100,2500.50\n");
        var result=new CsvLoader().load(file);
        assertEquals(java.time.LocalDate.of(2010,12,8),result.get(0).orderDate());
        Files.deleteIfExists(file);
    }

    @Test void rejectsNegativeUnits() {
        assertThrows(IllegalArgumentException.class,()->new ProductSale(
            "Europe","France","Meat","Online","H",java.time.LocalDate.now(),-1,10));
    }
}