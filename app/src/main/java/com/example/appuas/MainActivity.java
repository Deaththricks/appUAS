package com.example.appuas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvUserGreeting;
    private RecyclerView rvBookings;
    private MaterialButton btnNewBooking;
    private ImageButton btnLogout;
    
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private BookingAdapter adapter;
    private List<Booking> bookingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        
        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        mDatabase = FirebaseDatabase.getInstance("https://appuas-13c79-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        tvUserGreeting = findViewById(R.id.tvUserGreeting);
        rvBookings = findViewById(R.id.rvBookings);
        btnNewBooking = findViewById(R.id.btnNewBooking);
        btnLogout = findViewById(R.id.btnLogout);

        bookingList = new ArrayList<>();
        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new BookingAdapter(bookingList, booking -> {
            Intent intent = new Intent(MainActivity.this, DetailBookingActivity.class);
            intent.putExtra("bookingId", booking.id_booking);
            startActivity(intent);
        });
        rvBookings.setAdapter(adapter);

        loadUserData(currentUser.getUid());
        loadBookings(currentUser.getUid());
        seedLapanganData();

        btnNewBooking.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddBookingActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void loadUserData(String uid) {
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        tvUserGreeting.setText("Halo, " + user.nama_lengkap + "!");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadBookings(String uid) {
        mDatabase.child("bookings").orderByChild("id_user").equalTo(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        bookingList.clear();
                        for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                            Booking booking = postSnapshot.getValue(Booking.class);
                            bookingList.add(booking);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MainActivity.this, "Error loading bookings", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void seedLapanganData() {
        mDatabase.child("lapangans").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    // Seed initial data if empty
                    String[] ids = {"L001", "L002", "L003", "L004"};
                    String[] names = {"Wembley Arena", "Old Trafford Futsal", "Anfield Court", "Camp Nou Mini"};
                    String[] types = {"Sintetis", "Matras", "Sintetis", "Parquet"};
                    int[] prices = {150000, 120000, 140000, 130000};

                    for (int i = 0; i < ids.length; i++) {
                        Lapangan l = new Lapangan(ids[i], names[i], types[i], prices[i]);
                        mDatabase.child("lapangans").child(ids[i]).setValue(l);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}