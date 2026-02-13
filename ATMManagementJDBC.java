package com.tap;

import java.sql.*;
import java.util.Scanner;

public class ATMManagementJDBC {

    private static final String URL = "jdbc:mysql://localhost:3306/atm_db?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Gpcet@123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static boolean login(int accNo, int pin) {
        String sql = "SELECT * FROM accounts WHERE acc_no=? AND pin=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accNo);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void checkBalance(int accNo) {
        String sql = "SELECT balance FROM accounts WHERE acc_no=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Current Balance: " + rs.getDouble("balance"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deposit(int accNo, double amount) {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE acc_no=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setInt(2, accNo);

            ps.executeUpdate();
            System.out.println("Deposit Successful");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void withdraw(int accNo, double amount) {
        String checkSql = "SELECT balance FROM accounts WHERE acc_no=?";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE acc_no=?";

        try (Connection con = getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkSql)) {

            checkPs.setInt(1, accNo);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");

                if (balance >= amount) {
                    PreparedStatement updatePs = con.prepareStatement(updateSql);
                    updatePs.setDouble(1, amount);
                    updatePs.setInt(2, accNo);

                    updatePs.executeUpdate();
                    System.out.println(" Withdrawal Successful");
                } else {
                    System.out.println(" Insufficient Balance!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Account Number: ");
        int accNo = sc.nextInt();

        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        if (login(accNo, pin)) {
            System.out.println(" Login Successful");

            while (true) {
                System.out.println("\n---- ATM MENU ----");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        checkBalance(accNo);
                        break;

                    case 2:
                        System.out.print("Enter deposit amount: ");
                        double dep = sc.nextDouble();
                        deposit(accNo, dep);
                        break;

                    case 3:
                        System.out.print("Enter withdraw amount: ");
                        double with = sc.nextDouble();
                        withdraw(accNo, with);
                        break;

                    case 4:
                        System.out.println("Thank you for using ATM");
                        System.exit(0);

                    default:
                        System.out.println(" Invalid Choice");
                }
            }

        } else {
            System.out.println("Invalid Account Number or PIN");
        }

        sc.close();
    }
}
