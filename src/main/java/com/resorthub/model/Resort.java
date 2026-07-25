package com.resorthub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "resorts")
public class Resort {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private int rooms;

    @Column(nullable = false)
    private double price;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = true)
    private double rating;

    // Constructors
    public Resort() {
    }

    public Resort(String name, String location, int rooms, double price, String imageUrl, double rating) {
        this.name = name;
        this.location = location;
        this.rooms = rooms;
        this.price = price;
        this.imageUrl = imageUrl;
        this.rating = rating;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getRooms() {
        return rooms;
    }

    public void setRooms(int rooms) {
        this.rooms = rooms;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
