package com.example.glucoma;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        TextView txtPrediction = findViewById(R.id.txtPrediction);
        TextView txtConfidence = findViewById(R.id.txtConfidence);

        txtPrediction.setText(
                getIntent().getStringExtra("prediction")
        );

        txtConfidence.setText(
                getIntent().getStringExtra("confidence")
        );
    }
}
