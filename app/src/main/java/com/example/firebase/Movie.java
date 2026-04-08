package com.example.firebase;

import java.io.Serializable;

public class Movie implements Serializable {
    private String id;
    private String title;
    private String description;
    private String posterUrl;
    private double rating;
    private String duration;
    private String genre;
    private String showtime; // Thêm giờ chiếu
    private String theater;  // Thêm rạp chiếu

    public Movie() {} // Required for Firebase

    public Movie(String id, String title, String description, String posterUrl, double rating, String duration, String genre, String showtime, String theater) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.posterUrl = posterUrl;
        this.rating = rating;
        this.duration = duration;
        this.genre = genre;
        this.showtime = showtime;
        this.theater = theater;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getShowtime() { return showtime; }
    public void setShowtime(String showtime) { this.showtime = showtime; }
    public String getTheater() { return theater; }
    public void setTheater(String theater) { this.theater = theater; }
}
