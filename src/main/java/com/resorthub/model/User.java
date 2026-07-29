package com.resorthub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String emailOrPhone;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String email;

    @Column(nullable = true)
    private String role;

    @Column(nullable = true)
    private String status;

    @Column(nullable = true)
    private String joinDate;

    @Column(nullable = true)
    private String gender;

    // Constructors
    public User() {
    }

    public User(String emailOrPhone, String password, String name, String email) {
        this.emailOrPhone = emailOrPhone;
        this.password = password;
        this.name = name;
        this.email = email;
        this.role = "1";
        this.status = "Active";
    }

    public User(String emailOrPhone, String password, String name, String email, String role, String status, String joinDate) {
        this.emailOrPhone = emailOrPhone;
        this.password = password;
        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
        this.joinDate = joinDate;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public User(String emailOrPhone, String password, String name) {
        this.emailOrPhone = emailOrPhone;
        this.password = password;
        this.name = name;
        this.role = "1";
        this.status = "Active";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmailOrPhone() {
        return emailOrPhone;
    }

    public void setEmailOrPhone(String emailOrPhone) {
        this.emailOrPhone = emailOrPhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(String joinDate) {
        this.joinDate = joinDate;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
