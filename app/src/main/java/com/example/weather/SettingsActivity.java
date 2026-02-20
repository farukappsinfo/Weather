package com.example.weather;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private TextView tempUnitText, windUnitText, pressureUnitText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences("WeatherPrefs", MODE_PRIVATE);

        initViews();
        loadSettings();
    }

    private void initViews() {
        ImageView backBtn = findViewById(R.id.settingsBackBtn);
        backBtn.setOnClickListener(v -> finish());

        tempUnitText = findViewById(R.id.tempUnitText);
        windUnitText = findViewById(R.id.windUnitText);
        pressureUnitText = findViewById(R.id.pressureUnitText);

        findViewById(R.id.tempUnitRow).setOnClickListener(v -> showTempUnitDialog());
        findViewById(R.id.windUnitRow).setOnClickListener(v -> showWindUnitDialog());
        findViewById(R.id.pressureUnitRow).setOnClickListener(v -> showPressureUnitDialog());
        
        findViewById(R.id.feedbackRow).setOnClickListener(v -> showFeedbackDialog());
        
        findViewById(R.id.privacyPolicyRow).setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.aboutDeveloperRow).setOnClickListener(v -> showAboutDeveloperDialog());
    }

    private void loadSettings() {
        tempUnitText.setText(sharedPreferences.getString("temp_unit", "°C"));
        windUnitText.setText(sharedPreferences.getString("wind_unit", "Kilometres per hour (km/h)"));
        pressureUnitText.setText(sharedPreferences.getString("pressure_unit", "Millibar (mbar)"));
    }

    private void showAboutDeveloperDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_about_developer, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Email Click Listener
        dialogView.findViewById(R.id.developerEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:faruk.appsinfo@gmail.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "SkyCast App Feedback");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });

        // Contact Number Click Listener
        dialogView.findViewById(R.id.developerContact).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:01302060434"));
            startActivity(intent);
        });

        dialogView.findViewById(R.id.btnCloseAbout).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showFeedbackDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_feedback, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        dialogView.findViewById(R.id.btnLater).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnRateNow).setOnClickListener(v -> {
            Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showTempUnitDialog() {
        String[] options = {"°C", "°F"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Temperature units");
        builder.setItems(options, (dialog, which) -> {
            String selected = options[which];
            sharedPreferences.edit().putString("temp_unit", selected).apply();
            tempUnitText.setText(selected);
        });
        builder.show();
    }

    private void showWindUnitDialog() {
        String[] options = {"Beaufort scale", "Kilometres per hour (km/h)", "Metres per second (m/s)", "Miles per hour (mph)", "Knot (kn)"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Wind speed units");
        builder.setItems(options, (dialog, which) -> {
            String selected = options[which];
            sharedPreferences.edit().putString("wind_unit", selected).apply();
            windUnitText.setText(selected);
        });
        builder.show();
    }

    private void showPressureUnitDialog() {
        String[] options = {"Hectopascal (hPa)", "Millibar (mbar)", "Millimetre of mercury (mmHg)", "Inch of mercury (inHg)", "Standard atmosphere (atm)"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Atmospheric pressure units");
        builder.setItems(options, (dialog, which) -> {
            String selected = options[which];
            sharedPreferences.edit().putString("pressure_unit", selected).apply();
            pressureUnitText.setText(selected);
        });
        builder.show();
    }
}