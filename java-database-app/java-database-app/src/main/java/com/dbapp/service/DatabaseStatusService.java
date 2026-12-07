package com.dbapp.service;

import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

/** Opens a connection and reads DatabaseMetaData to prove the Java <-> database link works. */
@Service
public class DatabaseStatusService {

    private final DataSource dataSource;

    public DatabaseStatusService(DataSource dataSource) { this.dataSource = dataSource; }

    public DbInfo check() {
        long start = System.nanoTime();
        try (Connection con = dataSource.getConnection()) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            DatabaseMetaData meta = con.getMetaData();
            return new DbInfo(con.isValid(2), meta.getDatabaseProductName(), meta.getDatabaseProductVersion(),
                    meta.getURL(), meta.getDriverName(), meta.getUserName(), ms, null);
        } catch (Exception e) {
            return DbInfo.failed(e.getMessage());
        }
    }
}
