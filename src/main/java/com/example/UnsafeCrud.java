package com.example;

import java.sql.*;
import java.util.Scanner;

public class UnsafeCrud {

    public static void run(Connection conn) {
        System.out.println("\n=== UNSAFE CRUD (Statement) ===");
        System.out.println("Commands: add | list | find | update | delete | exit");
        System.out.println("Injection demo in 'find': enter 1 OR 1=1");

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("\ncmd(unsafe)> ");
            String cmd = sc.nextLine().trim().toLowerCase();

            try {
                switch (cmd) {
                    case "add" -> add(conn, sc);
                    case "list" -> list(conn);
                    case "find" -> find(conn, sc);      // SQL injection тут
                    case "update" -> update(conn, sc);
                    case "delete" -> delete(conn, sc);
                    case "exit" -> { return; }
                    default -> System.out.println("Unknown command");
                }
            } catch (SQLException e) {
                System.out.println("SQL ERROR: " + e.getMessage());
            }
        }
    }

    private static void add(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        String id = sc.nextLine();
        System.out.print("name: ");
        String name = sc.nextLine();
        System.out.print("last_name: ");
        String last = sc.nextLine();
        System.out.print("group_name: ");
        String group = sc.nextLine();

        String sql = "INSERT INTO student(id, name, last_name, group_name) VALUES (" +
                id + ", '" + name + "', '" + last + "', '" + group + "')";

        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("OK");
        }
    }

    private static void list(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM student ORDER BY id")) {
            print(rs);
        }
    }

    // ❌ небезпечно: id підставляється як текст
    private static void find(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id (try: 1 OR 1=1): ");
        String id = sc.nextLine();

        String sql = "SELECT * FROM student WHERE id = " + id;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            print(rs);
        }
    }

    private static void update(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        String id = sc.nextLine();
        System.out.print("new name: ");
        String name = sc.nextLine();

        String sql = "UPDATE student SET name = '" + name + "' WHERE id = " + id;

        try (Statement st = conn.createStatement()) {
            int u = st.executeUpdate(sql);
            System.out.println("Updated rows: " + u);
        }
    }

    private static void delete(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        String id = sc.nextLine();

        String sql = "DELETE FROM student WHERE id = " + id;

        try (Statement st = conn.createStatement()) {
            int u = st.executeUpdate(sql);
            System.out.println("Deleted rows: " + u);
        }
    }

    private static void print(ResultSet rs) throws SQLException {
        System.out.println("--- RESULT ---");
        while (rs.next()) {
            System.out.println(
                    "id=" + rs.getInt("id") +
                    ", name=" + rs.getString("name") +
                    ", last_name=" + rs.getString("last_name") +
                    ", group_name=" + rs.getString("group_name")
            );
        }
    }
}
