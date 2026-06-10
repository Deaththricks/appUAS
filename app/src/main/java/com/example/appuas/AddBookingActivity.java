package com.example.appuas;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddBookingActivity extends AppCompatActivity {

    private TextInputEditText etName, etDate, etTime, etNotes;
    private AutoCompleteTextView actLapangan;
    private MaterialButton btnSubmit;
    private MaterialToolbar toolbar;
    
    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private List<Lapangan> lapanganList = new ArrayList<>();
    private String selectedLapanganId = ""; 

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_booking);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance("https://appuas-13c79-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        etName = findViewById(R.id.etName);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etNotes = findViewById(R.id.etNotes);
        actLapangan = findViewById(R.id.actLapangan);
        btnSubmit = findViewById(R.id.btnSubmit);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadLapangans();

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());

        btnSubmit.setOnClickListener(v -> saveBooking());
    }

    private void loadLapangans() {
        mDatabase.child("lapangans").addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                lapanganList.clear();
                List<String> names = new ArrayList<>();
                for (com.google.firebase.database.DataSnapshot ds : snapshot.getChildren()) {
                    Lapangan lapangan = ds.getValue(Lapangan.class);
                    if (lapangan != null) {
                        lapanganList.add(lapangan);
                        names.add(lapangan.nama_lapangan + " (" + lapangan.kategori + ")");
                    }
                }
                
                ArrayAdapter<String> adapter = new ArrayAdapter<>(AddBookingActivity.this, 
                        android.R.layout.simple_list_item_1, names);
                actLapangan.setAdapter(adapter);
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                Toast.makeText(AddBookingActivity.this, "Gagal memuat data lapangan", Toast.LENGTH_SHORT).show();
            }
        });

        actLapangan.setOnItemClickListener((parent, view, position, id) -> {
            selectedLapanganId = lapanganList.get(position).id_lapangan;
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            etDate.setText(String.format(Locale.getDefault(), "%02d-%02d-%d", dayOfMonth, month + 1, year));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            etTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void saveBooking() {
        String name = etName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String lapanganName = actLapangan.getText().toString();

        if (name.isEmpty() || date.isEmpty() || time.isEmpty() || lapanganName.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        String bookingId = mDatabase.child("bookings").push().getKey();

        Booking booking = new Booking(bookingId, userId, selectedLapanganId, date, time, notes, "Menunggu");

        if (bookingId != null) {
            mDatabase.child("bookings").child(bookingId).setValue(booking)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            showSuccessDialog();
                        } else {
                            Toast.makeText(AddBookingActivity.this, "Gagal simpan booking", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void showSuccessDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Booking Complete")
                .setMessage("Pesanan Anda telah berhasil disimpan!")
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}