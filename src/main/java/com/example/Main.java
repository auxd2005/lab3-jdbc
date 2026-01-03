package com.example;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = Db.getConnection()) {
            System.out.println("✅ Connected to PostgreSQL!");

            // створення таблиці
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS student (
                        id INT PRIMARY KEY,
                        name VARCHAR(50),
                        last_name VARCHAR(50),
                        group_name VARCHAR(20)
                    )
                """);
            }
            System.out.println("✅ Table student ready!");

            // меню (scanner закриється автоматично)
            try (Scanner sc = new Scanner(System.in)) {
                while (true) {
                    System.out.println("\nChoose mode:");
                    System.out.println("1 - UNSAFE (Statement) + SQL Injection demo");
                    System.out.println("2 - SAFE (PreparedStatement)");
                    System.out.println("0 - Exit");
                    System.out.print("> ");

                    String c = sc.nextLine().trim();
                    if (c.equals("0")) break;
                    if (c.equals("1")) UnsafeCrud.run(conn);
                    if (c.equals("2")) SafeCrud.run(conn);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
