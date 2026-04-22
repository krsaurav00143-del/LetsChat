package com.example.letschat;

public class User {

    public String uid;
    public String name;
    public String email;
    public String profileImage;
    public String status;

    public User() {}

    public User(String uid, String name, String email, String profileImage, String status) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.profileImage = profileImage;
        this.status = status;
    }
}