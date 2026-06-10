package com.example.appuas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetailBookingActivity extends AppCompatActivity {

    private TextView tvStatus, tvLapanganName, tvDate, tvTime, tvDetailName, tvDetailPhone, tvDetailNotes;
    private MaterialButton btnEdit, btnDelete;
    private MaterialToolbar toolbar;

    private DatabaseReference mDatabase;
    private String bookingId;
    private Booking currentBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_booking);

        bookingId = getIntent().getStringExtra("bookingId");
        mDatabase = FirebaseDatabase.getInstance("https://appuas-13c79-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        tvStatus = findViewById(R.id.tvStatus);
        tvLapanganName = findViewById(R.id.tvLapanganName);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailPhone = findViewById(R.id.tvDetailPhone);
        tvDetailNotes = findViewById(R.id.tvDetailNotes);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadBookingDetails();

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
        btnEdit.setOnClickListener(v -> {
            if (currentBooking != null) {
                Intent intent = new Intent(DetailBookingActivity.this, EditBookingActivity.class);
                intent.putExtra("bookingId", bookingId);
                startActivity(intent);
            }
        });
    }

    private void loadBookingDetails() {
        mDatabase.child("bookings").child(bookingId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentBooking = snapshot.getValue(Booking.class);
                    if (currentBooking != null) {
                        displayData(currentBooking);
                    }
                } else {
                    finish(); // Booking was deleted
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void displayData(Booking booking) {
        tvStatus.setText(booking.status);
        tvDate.setText(booking.tanggal);
        tvTime.setText(booking.jam);
        tvDetailNotes.setText(booking.catatan);

        // Fetch Lapangan Name
        mDatabase.child("lapangans").child(booking.id_lapangan).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Lapangan lapangan = snapshot.getValue(Lapangan.class);
                    if (lapangan != null) {
                        tvLapanganName.setText(lapangan.nama_lapangan);
                    }
                } else {
                    tvLapanganName.setText("Lapangan " + booking.id_lapangan);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Update status color
        if ("Dikonfirmasi".equalsIgnoreCase(booking.status)) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
            btnEdit.setVisibility(View.GONE); // Only view/delete if confirmed
        } else if ("Dibatalkan".equalsIgnoreCase(booking.status)) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_canceled);
            btnEdit.setVisibility(View.GONE);
        } else {
            tvStatus.setBackgroundResource(R.drawable.bg_status_waiting);
            btnEdit.setVisibility(View.VISIBLE);
        }

        // Fetch User Info
        mDatabase.child("users").child(booking.id_user).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        tvDetailName.setText(user.nama_lengkap);
                        tvDetailPhone.setText(user.no_hp);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showDeleteConfirmation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Apakah Anda yakin ingin menghapus booking ini?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteBooking())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteBooking() {
        mDatabase.child("bookings").child(bookingId).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(DetailBookingActivity.this, "Booking berhasil dihapus", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}