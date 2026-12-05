package com.example.modul_5;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialButton btnSecondActivity = findViewById(R.id.btnSecondActivity);
        MaterialButton btnOpenBrowser = findViewById(R.id.btnOpenBrowser);
        MaterialButton btnCalculator = findViewById(R.id.btnCalculator);

        // Explicit Intent: pindah ke SecondActivity
        btnSecondActivity.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
        });

        // Implicit Intent: membuka browser ke dokumentasi Android Intent
        btnOpenBrowser.setOnClickListener(v -> {
            Uri webpage = Uri.parse(getString(R.string.browser_url));
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, webpage);
            try {
                startActivity(browserIntent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.browser_error, Toast.LENGTH_SHORT).show();
            }
        });

        // Explicit Intent: pindah ke ElectricityCalculatorActivity
        btnCalculator.setOnClickListener(v -> {
            Intent calcIntent = new Intent(MainActivity.this, ElectricityCalculatorActivity.class);
            startActivity(calcIntent);
        });
    }
}
