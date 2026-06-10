package com.example.appuas;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EditBookingActivity extends AppCompatActivity {

    private TextInputEditText etName, etDate, etTime, etNotes;
    private AutoCompleteTextView actLapangan;
    private MaterialButton btnUpdate;
    private TextView btnDelete;
    private MaterialToolbar toolbar;

    private DatabaseReference mDatabase;
    private String bookingId;
    private Booking currentBooking;
    private List<Lapangan> lapanganList = new ArrayList<>();
    private String selectedLapanganId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_booking);

        bookingId = getIntent().getStringExtra("bookingId");
        mDatabase = FirebaseDatabase.getInstance("https://appuas-13c79-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        etName = findViewById(R.id.etName);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etNotes = findViewById(R.id.etNotes);
        actLapangan = findViewById(R.id.actLapangan);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadLapangans();
        loadBookingData();

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());

        btnUpdate.setOnClickListener(v -> updateBooking());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void loadLapangans() {
        mDatabase.child("lapangans").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                lapanganList.clear();
                List<String> names = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Lapangan lapangan = ds.getValue(Lapangan.class);
                    if (lapangan != null) {
                        lapanganList.add(lapangan);
                        names.add(lapangan.nama_lapangan + " (" + lapangan.kategori + ")");
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(EditBookingActivity.this,
                        android.R.layout.simple_list_item_1, names);
                actLapangan.setAdapter(adapter);

                if (currentBooking != null) {
                    setInitialLapangan();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        actLapangan.setOnItemClickListener((parent, view, position, id) -> {
            selectedLapanganId = lapanganList.get(position).id_lapangan;
        });
    }

    private void setInitialLapangan() {
        for (Lapangan l : lapanganList) {
            if (l.id_lapangan.equals(selectedLapanganId)) {
                actLapangan.setText(l.nama_lapangan + " (" + l.kategori + ")", false);
                break;
            }
        }
    }

    private void loadBookingData() {
        mDatabase.child("bookings").child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentBooking = snapshot.getValue(Booking.class);
                    if (currentBooking != null) {
                        etDate.setText(currentBooking.tanggal);
                        etTime.setText(currentBooking.jam);
                        etNotes.setText(currentBooking.catatan);
                        selectedLapanganId = currentBooking.id_lapangan;

                        setInitialLapangan();

                        // Fetch User Name
                        mDatabase.child("users").child(currentBooking.id_user).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    User user = snapshot.getValue(User.class);
                                    if (user != null) etName.setText(user.nama_lengkap);
                                }
                            }
                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {}
                        });
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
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

    private void updateBooking() {
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show();
            return;
        }

        mDatabase.child("bookings").child(bookingId).child("tanggal").setValue(date);
        mDatabase.child("bookings").child(bookingId).child("jam").setValue(time);
        mDatabase.child("bookings").child(bookingId).child("catatan").setValue(notes);
        mDatabase.child("bookings").child(bookingId).child("id_lapangan").setValue(selectedLapanganId)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(EditBookingActivity.this, "Booking diperbarui", Toast.LENGTH_SHORT).show();
                        finish();
                    }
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
                        Toast.makeText(EditBookingActivity.this, "Booking berhasil dihapus", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(EditBookingActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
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