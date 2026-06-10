package com.example.appuas;

public class Lapangan {
    public String id_lapangan;
    public String nama_lapangan;
    public String kategori;
    public int harga;

    public Lapangan() {
        // Required for Firebase
    }

    public Lapangan(String id_lapangan, String nama_lapangan, String kategori, int harga) {
        this.id_lapangan = id_lapangan;
        this.nama_lapangan = nama_lapangan;
        this.kategori = kategori;
        this.harga = harga;
    }
}