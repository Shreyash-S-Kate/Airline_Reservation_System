package com.airline;

import com.airline.controllers.MainController;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            MainController controller = new MainController();
            controller.start();
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }
}
