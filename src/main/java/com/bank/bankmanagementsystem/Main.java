
package com.bank.bankmanagementsystem;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.login.Login;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Check Database Connection

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn != null) {
                System.out.println(
                    "Database connected successfully!"
                );
            }

        } catch (SQLException e) {

            System.err.println(
                "Connection failed: " + e.getMessage()
            );
        }

        // Launch Application

        SwingUtilities.invokeLater(() -> {

            Login login = new Login();

            AppWindow.showRootView(
                null,
                "Bank Management System",
                login,
                1200,
                750
            );

        });
    }
}
