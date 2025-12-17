package com.example.glucoma;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glucoma.network.model.HistoryResponse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class HistoryAdapter
        extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<HistoryResponse> list;

    public HistoryAdapter(List<HistoryResponse> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        HistoryResponse item = list.get(position);

        holder.txtPrediction.setText(item.prediction);
        holder.txtConfidence.setText(item.confidence);
        if (item.timestamp != null && item.timestamp.$date != null) {
            holder.txtTime.setText(formatDate(item.timestamp.$date));
        } else {
            holder.txtTime.setText("N/A");
        }


        // 🔹 Decode Base64 image safely
        if (item.image_base64 != null && !item.image_base64.isEmpty()) {
            Bitmap bitmap = decodeBase64(item.image_base64);
            if (bitmap != null) {
                holder.imgRetina.setImageBitmap(bitmap);
            } else {
                holder.imgRetina.setImageResource(R.drawable.ic_image_placeholder);
            }
        } else {
            holder.imgRetina.setImageResource(R.drawable.ic_image_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgRetina;
        TextView txtPrediction, txtConfidence, txtTime;

        ViewHolder(View v) {
            super(v);
            imgRetina = v.findViewById(R.id.imgRetina);
            txtPrediction = v.findViewById(R.id.txtPrediction);
            txtConfidence = v.findViewById(R.id.txtConfidence);
            txtTime = v.findViewById(R.id.txtTime);
        }
    }

    /* -------------------------
       Base64 → Bitmap (SAFE)
     ------------------------- */
    private Bitmap decodeBase64(String base64) {
        try {
            byte[] decodedBytes =
                    Base64.decode(base64, Base64.DEFAULT);

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2; // 🔥 memory safe

            return BitmapFactory.decodeByteArray(
                    decodedBytes,
                    0,
                    decodedBytes.length,
                    options
            );
        } catch (Exception e) {
            return null;
        }
    }

    private String formatDate(String iso) {
        try {
            // Example ISO: 2025-12-17T15:41:55.827Z
            SimpleDateFormat inputFormat =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());

            inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = inputFormat.parse(iso);

            SimpleDateFormat outputFormat =
                    new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

            return outputFormat.format(date);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

}
