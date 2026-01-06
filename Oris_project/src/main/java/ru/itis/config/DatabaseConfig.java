package ru.itis.config;

import lombok.Getter;
import lombok.experimental.UtilityClass;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.utils.PropertyReader;

import javax.sql.DataSource;

@UtilityClass
public class DatabaseConfig {

    @Getter
    private final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource());

    private static DataSource dataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(PropertyReader.get("db.url"));
        dataSource.setUser(PropertyReader.get("db.username"));
        dataSource.setPassword(PropertyReader.get("db.password"));
        return dataSource;
    }
}