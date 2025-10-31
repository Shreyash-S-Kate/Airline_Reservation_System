package com.airline.models;

public class Flight {
    private int id;
    private String flightNumber;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int totalSeats;
    private int availableSeats;
    private double price;
    private String flightType; // DOMESTIC or INTERNATIONAL

    // Constructor
    public Flight() {}

    public Flight(String flightNumber, String source, String destination, 
                 String departureTime, String arrivalTime, int totalSeats, 
                 double price, String flightType) {
        this.flightNumber = flightNumber;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats; // Initially all seats are available
        this.price = price;
        this.flightType = flightType.toUpperCase();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getFlightType() { return flightType; }
    public void setFlightType(String flightType) { this.flightType = flightType.toUpperCase(); }

    @Override
    public String toString() {
        return String.format("%-10s %-15s %-15s %-15s %-15s %-10s $%.2f", 
                flightNumber, source, destination, 
                departureTime, arrivalTime, 
                availableSeats + "/" + totalSeats, price);
    }
}
