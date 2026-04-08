package com.example.firebase;

public class Ticket {
    private String id;
    private String userId;
    private String movieTitle;
    private String theaterName;
    private String showtime;
    private String seats;
    private double totalPrice;

    public Ticket() {}

    public Ticket(String id, String userId, String movieTitle, String theaterName, String showtime, String seats, double totalPrice) {
        this.id = id;
        this.userId = userId;
        this.movieTitle = movieTitle;
        this.theaterName = theaterName;
        this.showtime = showtime;
        this.seats = seats;
        this.totalPrice = totalPrice;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public String getTheaterName() { return theaterName; }
    public void setTheaterName(String theaterName) { this.theaterName = theaterName; }
    public String getShowtime() { return showtime; }
    public void setShowtime(String showtime) { this.showtime = showtime; }
    public String getSeats() { return seats; }
    public void setSeats(String seats) { this.seats = seats; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}
