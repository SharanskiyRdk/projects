package ru.itis.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertyReader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream inputStream = PropertyReader.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (inputStream == null) {
                throw new RuntimeException("Файл application.properties не найден в classpath");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки файла application.properties", e);
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }
}