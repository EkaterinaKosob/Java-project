package ru.project.sales;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Читает CSV и превращает строки файла в объекты ProductSale. */
public class CsvLoader {
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
        DateTimeFormatter.ofPattern("M/d/uuuu"),
        DateTimeFormatter.ofPattern("dd.MM.uuuu"),
        DateTimeFormatter.ISO_LOCAL_DATE
    );

    public List<ProductSale> load(Path path) throws IOException {
        List<ProductSale> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) throw new IOException("CSV-файл пустой");
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] p = line.split(",", -1);
                if (p.length != 8) throw new IOException("Некорректная строка CSV: " + lineNumber);
                try {
                    result.add(new ProductSale(p[0].trim(), p[1].trim(), p[2].trim(),
                        p[3].trim(), p[4].trim(), parseDate(p[5].trim()),
                        Integer.parseInt(p[6].trim()), Double.parseDouble(p[7].trim())));
                } catch (RuntimeException ex) {
                    throw new IOException("Ошибка данных в строке " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }
        return result;
    }

    private LocalDate parseDate(String value) {
        for (DateTimeFormatter format : DATE_FORMATS) {
            try { return LocalDate.parse(value, format); }
            catch (DateTimeParseException ignored) { }
        }
        throw new IllegalArgumentException("Неизвестный формат даты: " + value);
    }
}