package com.dbapp.service;

/** Snapshot of the live database connection, shown on the dashboard. */
public record DbInfo(boolean connected, String product, String version, String url,
                     String driver, String user, long connectMillis, String error) {

    public static DbInfo failed(String error) {
        return new DbInfo(false, "-", "-", "-", "-", "-", 0, error);
    }
}
