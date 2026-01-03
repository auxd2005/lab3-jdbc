package com.example;

import java.sql.*;
import java.util.Scanner;

public class SafeCrud {

    public static void run(Connection conn) {
        System.out.println("\n=== SAFE CRUD (PreparedStatement) ===");
        System.out.println("Commands: add | list | find | update | delete | exit");
        System.out.println("В 'find' інʼєкція НЕ пройде.");

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("\ncmd(safe)> ");
            String cmd = sc.nextLine().trim().toLowerCase();

            try {
                switch (cmd) {
                    case "add" -> add(conn, sc);
                    case "list" -> list(conn);
                    case "find" -> find(conn, sc);      // тут PreparedStatement
                    case "update" -> update(conn, sc);
                    case "delete" -> delete(conn, sc);
                    case "exit" -> { return; }
                    default -> System.out.println("Unknown command");
                }
            } catch (SQLException e) {
                System.out.println("SQL ERROR: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Input error: id must be a number");
            }
        }
    }

    private static void add(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("name: ");
        String name = sc.nextLine();
        System.out.print("last_name: ");
        String last = sc.nextLine();
        System.out.print("group_name: ");
        String group = sc.nextLine();

        String sql = "INSERT INTO student(id, name, last_name, group_name) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, last);
            ps.setString(4, group);
            ps.executeUpdate();
            System.out.println("OK");
        }
    }

    private static void list(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM student ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            print(rs);
        }
    }

    private static void find(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id (only number, injection won't work): ");
        int id = Integer.parseInt(sc.nextLine());

        String sql = "SELECT * FROM student WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                print(rs);
            }
        }
    }

    private static void update(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("new name: ");
        String name = sc.nextLine();

        String sql = "UPDATE student SET name = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, id);
            int u = ps.executeUpdate();
            System.out.println("Updated rows: " + u);
        }
    }

    private static void delete(Connection conn, Scanner sc) throws SQLException {
        System.out.print("id: ");
        int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM student WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int u = ps.executeUpdate();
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
