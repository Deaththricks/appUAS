package com.example.appuas;

public class User {
    public String id_user;
    public String nama_lengkap;
    public String email;
    public String no_hp;

    public User() {
        // Required for Firebase
    }

    public User(String id_user, String nama_lengkap, String email, String no_hp) {
        this.id_user = id_user;
        this.nama_lengkap = nama_lengkap;
        this.email = email;
        this.no_hp = no_hp;
    }
}