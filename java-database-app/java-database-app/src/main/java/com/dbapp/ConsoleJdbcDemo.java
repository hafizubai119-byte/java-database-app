package com.dbapp;

import java.sql.*;

/**
 * Plain-Java JDBC walkthrough (no Spring). Run this class directly from your IDE.
 *
 * Steps: 1) get a Connection  2) create a PreparedStatement  3) execute  4) read the ResultSet
 *        5) close everything (try-with-resources).
 *
 * Optional args: <jdbcUrl> <user> <password>   (defaults to an in-memory H2 database)
 */
public class ConsoleJdbcDemo {

    public static void main(String[] args) {
        String url  = args.length > 0 ? args[0] : "jdbc:h2:mem:demo;MODE=MySQL";
        String user = args.length > 1 ? args[1] : "sa";
        String pass = args.length > 2 ? args[2] : "";

        // 1) Connect
        try (Connection con = DriverManager.getConnection(url, user, pass)) {
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("Connected to " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());

            // 2) Create table
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS students (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL, marks INT)");
            }

            // 3) INSERT with a PreparedStatement (safe from SQL injection)
            String insert = "INSERT INTO students (name, marks) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                String[] names = {"Ali", "Sara", "Hamza"};
                int[] marks = {82, 91, 76};
                for (int i = 0; i < names.length; i++) {
                    ps.setString(1, names[i]);
                    ps.setInt(2, marks[i]);
                    ps.executeUpdate();
                }
            }

            // 4) SELECT and read the ResultSet
            try (PreparedStatement ps = con.prepareStatement("SELECT id, name, marks FROM students WHERE marks >= ? ORDER BY marks DESC")) {
                ps.setInt(1, 80);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("Students with 80+ marks:");
                    while (rs.next()) {
                        System.out.printf("  #%d %-6s %d%n", rs.getInt("id"), rs.getString("name"), rs.getInt("marks"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
