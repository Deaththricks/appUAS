package com.example.appuas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<Booking> bookingList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Booking booking);
    }

    public BookingAdapter(List<Booking> bookingList, OnItemClickListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        
        holder.tvDate.setText(booking.tanggal);
        holder.tvTime.setText(booking.jam);
        holder.tvStatus.setText(booking.status);

        // Fetch Lapangan Name
        DatabaseReference ref = FirebaseDatabase.getInstance("https://appuas-13c79-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("lapangans").child(booking.id_lapangan);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Lapangan lapangan = snapshot.getValue(Lapangan.class);
                    if (lapangan != null) {
                        holder.tvLapanganName.setText(lapangan.nama_lapangan);
                    }
                } else {
                    holder.tvLapanganName.setText("ID: " + booking.id_lapangan);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Update status color
        if ("Konfirmasi".equalsIgnoreCase(booking.status) || "Dikonfirmasi".equalsIgnoreCase(booking.status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
        } else if ("Dibatalkan".equalsIgnoreCase(booking.status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_canceled);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_waiting);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(booking));
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvLapanganName, tvDate, tvTime, tvStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLapanganName = itemView.findViewById(R.id.tvLapanganName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}