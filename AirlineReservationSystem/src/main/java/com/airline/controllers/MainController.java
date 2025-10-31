package com.airline.controllers;

import com.airline.database.DatabaseConnection;
import com.airline.models.Flight;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainController {
    private final Scanner scanner;
    private Connection connection;

    public MainController() {
        this.scanner = new Scanner(System.in);
    }

    public void start() throws SQLException {
        System.out.println("=== Airline Reservation System ===");
        
        // Initialize database connection
        try {
            this.connection = DatabaseConnection.getConnection();
            System.out.println("✓ Connected to database");
            
            // Show main menu
            showMainMenu();
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            throw e;
        } finally {
            // Close resources
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            scanner.close();
        }
    }

    private void showMainMenu() throws SQLException {
        while (true) {
            System.out.println("\n=== Main Menu ===");
            System.out.println("1. View All Flights");
            System.out.println("2. Search Flights");
            System.out.println("3. Book a Flight");
            System.out.println("4. View Bookings");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            
            switch (choice) {
                case 1:
                    viewAllFlights();
                    break;
                case 2:
                    searchFlights();
                    break;
                case 3:
                    bookFlight();
                    break;
                case 4:
                    viewBookings();
                    break;
                case 5:
                    System.out.println("Thank you for using Airline Reservation System. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void viewAllFlights() {
        System.out.println("\n=== Available Flights ===");
        List<Flight> flights = getAllFlights();
        
        if (flights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        
        // Print header
        System.out.printf("%-5s %-10s %-15s %-15s %-15s %-15s %-10s %-10s\n",
                "ID", "Flight #", "From", "To", "Departure", "Arrival", "Seats", "Price");
        System.out.println("-".repeat(100));
        
        // Print each flight
        for (Flight flight : flights) {
            System.out.printf("%-5d %-10s %-15s %-15s %-15s %-15s %-10s $%.2f\n",
                    flight.getId(),
                    flight.getFlightNumber(),
                    flight.getSource(),
                    flight.getDestination(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    flight.getAvailableSeats() + "/" + flight.getTotalSeats(),
                    flight.getPrice());
        }
    }

    private List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_time";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Flight flight = new Flight(
                    rs.getString("flight_number"),
                    rs.getString("source"),
                    rs.getString("destination"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getInt("total_seats"),
                    rs.getDouble("price"),
                    rs.getString("flight_type")
                );
                flight.setId(rs.getInt("id"));
                flight.setAvailableSeats(rs.getInt("available_seats"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching flights: " + e.getMessage());
        }
        
        return flights;
    }

    private void searchFlights() {
        System.out.println("\n=== Search Flights ===");
        System.out.print("From (leave empty for any): ");
        String from = scanner.nextLine().trim();
        
        System.out.print("To (leave empty for any): ");
        String to = scanner.nextLine().trim();
        
        System.out.print("Flight Type (DOMESTIC/INTERNATIONAL/any): ");
        String flightType = scanner.nextLine().trim().toUpperCase();
        
        // Build the SQL query
        StringBuilder sql = new StringBuilder("SELECT * FROM flights WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (!from.isEmpty()) {
            sql.append(" AND source LIKE ?");
            params.add("%" + from + "%");
        }
        
        if (!to.isEmpty()) {
            sql.append(" AND destination LIKE ?");
            params.add("%" + to + "%");
        }
        
        if (!flightType.isEmpty() && !flightType.equals("ANY")) {
            sql.append(" AND flight_type = ?");
            params.add(flightType);
        }
        
        sql.append(" ORDER BY departure_time");
        
        // Execute the query
        try (PreparedStatement pstmt = connection.prepareStatement(sql.toString())) {
            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            // Display results
            System.out.println("\n=== Search Results ===");
            System.out.printf("%-5s %-10s %-15s %-15s %-15s %-15s %-10s %-10s\n",
                    "ID", "Flight #", "From", "To", "Departure", "Arrival", "Seats", "Price");
            System.out.println("-".repeat(100));
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-10s %-15s %-15s %-15s %-15s %-10s $%.2f\n",
                        rs.getInt("id"),
                        rs.getString("flight_number"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("departure_time"),
                        rs.getString("arrival_time"),
                        rs.getInt("available_seats") + "/" + rs.getInt("total_seats"),
                        rs.getDouble("price"));
            }
            
            if (!found) {
                System.out.println("No flights found matching your criteria.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching flights: " + e.getMessage());
        }
    }

    private void bookFlight() {
        System.out.println("\n=== Book a Flight ===");
        
        // Show available flights
        viewAllFlights();
        
        System.out.print("\nEnter Flight ID to book (or 0 to cancel): ");
        int flightId;
        try {
            flightId = Integer.parseInt(scanner.nextLine());
            if (flightId == 0) {
                System.out.println("Booking cancelled.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid flight ID.");
            return;
        }
        
        // Get passenger details
        System.out.print("Passenger Name: ");
        String passengerName = scanner.nextLine().trim();
        
        System.out.print("Passenger Email: ");
        String passengerEmail = scanner.nextLine().trim();
        
        int seatCount;
        try {
            System.out.print("Number of Seats: ");
            seatCount = Integer.parseInt(scanner.nextLine());
            if (seatCount <= 0) {
                System.out.println("Number of seats must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of seats.");
            return;
        }
        
        // Check flight availability and book
        try {
            // Start transaction
            connection.setAutoCommit(false);
            
            // Check available seats
            String checkSql = "SELECT available_seats, price FROM flights WHERE id = ? FOR UPDATE";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setInt(1, flightId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (!rs.next()) {
                    System.out.println("Flight not found.");
                    return;
                }
                
                int availableSeats = rs.getInt("available_seats");
                double price = rs.getDouble("price");
                
                if (availableSeats < seatCount) {
                    System.out.println("Not enough seats available. Only " + availableSeats + " seat(s) left.");
                    connection.rollback();
                    return;
                }
                
                // Update available seats
                String updateSql = "UPDATE flights SET available_seats = available_seats - ? WHERE id = ?";
                try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, seatCount);
                    updateStmt.setInt(2, flightId);
                    updateStmt.executeUpdate();
                }
                
                // Create booking
                String bookingSql = "INSERT INTO bookings (flight_id, passenger_name, passenger_email, seat_count, total_amount) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement bookingStmt = connection.prepareStatement(bookingSql, Statement.RETURN_GENERATED_KEYS)) {
                    bookingStmt.setInt(1, flightId);
                    bookingStmt.setString(2, passengerName);
                    bookingStmt.setString(3, passengerEmail);
                    bookingStmt.setInt(4, seatCount);
                    bookingStmt.setDouble(5, price * seatCount);
                    
                    int affectedRows = bookingStmt.executeUpdate();
                    
                    if (affectedRows > 0) {
                        try (ResultSet generatedKeys = bookingStmt.getGeneratedKeys()) {
                            if (generatedKeys.next()) {
                                int bookingId = generatedKeys.getInt(1);
                                connection.commit();
                                System.out.println("\nBooking successful!");
                                System.out.println("Booking ID: " + bookingId);
                                System.out.println("Total Amount: $" + (price * seatCount));
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
            }
            System.err.println("Error processing booking: " + e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }

    private void viewBookings() {
        System.out.println("\n=== View Bookings ===");
        System.out.print("Enter Passenger Email: ");
        String email = scanner.nextLine().trim();
        
        String sql = """
            SELECT b.id as booking_id, b.passenger_name, b.seat_count, b.total_amount, b.booking_date,
                   f.flight_number, f.source, f.destination, f.departure_time
            FROM bookings b
            JOIN flights f ON b.flight_id = f.id
            WHERE b.passenger_email = ?
            ORDER BY b.booking_date DESC""";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\n=== Your Bookings ===");
            System.out.printf("%-10s %-15s %-15s %-15s %-15s %-10s %-15s\n",
                    "Booking #", "Flight", "From", "To", "Departure", "Seats", "Amount");
            System.out.println("-".repeat(100));
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10d %-15s %-15s %-15s %-15s %-10d $%-14.2f\n",
                        rs.getInt("booking_id"),
                        rs.getString("flight_number"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("departure_time"),
                        rs.getInt("seat_count"),
                        rs.getDouble("total_amount"));
            }
            
            if (!found) {
                System.out.println("No bookings found for this email.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching bookings: " + e.getMessage());
        }
    }
}
