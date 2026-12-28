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
    private Double adultPrice;

    @Column(nullable = true)
    private Double childPrice;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = true)
    private double rating;

    @Column(nullable = true)
    private String contactNo;

    @Column(nullable = true)
    private String email;

    @Column(nullable = true)
    private int lockerNo;

    @Column(nullable = true)
    private String serviceOption;

    @Column(nullable = true)
    private Boolean veg;

    @Column(nullable = true)
    private Boolean nonVeg;

    @Column(nullable = true)
    private Boolean breakfast;

    @Column(nullable = true)
    private Boolean breaksnacks;

    @Column(nullable = true)
    private String category;

    @Column(nullable = true)
    private String videoUrl;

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

    public Resort(String name, String location, int rooms, double price, String imageUrl, double rating,
            String contactNo, String email, int lockerNo, String serviceOption,
            Boolean veg, Boolean nonVeg, Boolean breakfast, Boolean breaksnacks, String category) {
        this.name = name;
        this.location = location;
        this.rooms = rooms;
        this.price = price;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.contactNo = contactNo;
        this.email = email;
        this.lockerNo = lockerNo;
        this.serviceOption = serviceOption;
        this.veg = veg;
        this.nonVeg = nonVeg;
        this.breakfast = breakfast;
        this.breaksnacks = breaksnacks;
        this.category = category;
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
        return (adultPrice != null && adultPrice > 0) ? adultPrice : price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Double getAdultPrice() {
        return (adultPrice != null && adultPrice > 0) ? adultPrice : price;
    }

    public void setAdultPrice(Double adultPrice) {
        this.adultPrice = adultPrice;
    }

    public Double getChildPrice() {
        if (childPrice != null && childPrice > 0) {
            return childPrice;
        }
        double base = getAdultPrice();
        return (double) Math.round(base * 0.6);
    }

    public void setChildPrice(Double childPrice) {
        this.childPrice = childPrice;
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

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getLockerNo() {
        return lockerNo;
    }

    public void setLockerNo(int lockerNo) {
        this.lockerNo = lockerNo;
    }

    public String getServiceOption() {
        return serviceOption;
    }

    public void setServiceOption(String serviceOption) {
        this.serviceOption = serviceOption;
    }

    public Boolean getVeg() {
        return veg;
    }

    public void setVeg(Boolean veg) {
        this.veg = veg;
    }

    public Boolean getNonVeg() {
        return nonVeg;
    }

    public void setNonVeg(Boolean nonVeg) {
        this.nonVeg = nonVeg;
    }

    public Boolean getBreakfast() {
        return breakfast;
    }

    public void setBreakfast(Boolean breakfast) {
        this.breakfast = breakfast;
    }

    public Boolean getBreaksnacks() {
        return breaksnacks;
    }

    public void setBreaksnacks(Boolean breaksnacks) {
        this.breaksnacks = breaksnacks;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }
}
