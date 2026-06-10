package com.example.appuas;

public class Booking {
    public String id_booking;
    public String id_user;
    public String id_lapangan;
    public String tanggal;
    public String jam;
    public String catatan;
    public String status;

    public Booking() {
        // Required for Firebase
    }

    public Booking(String id_booking, String id_user, String id_lapangan, String tanggal, String jam, String catatan, String status) {
        this.id_booking = id_booking;
        this.id_user = id_user;
        this.id_lapangan = id_lapangan;
        this.tanggal = tanggal;
        this.jam = jam;
        this.catatan = catatan;
        this.status = status;
    }
}