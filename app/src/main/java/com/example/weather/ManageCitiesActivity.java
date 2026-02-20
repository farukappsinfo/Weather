package com.example.weather;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ManageCitiesActivity extends AppCompatActivity {

    private EditText citySearchEditText;
    private LinearLayout addedLocationsList;
    private RequestQueue requestQueue;
    private SharedPreferences sharedPreferences;
    private Set<String> citySet;
    private final String API_KEY = "cc50aa374239a7751f7e93b9aba9dbdc";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_cities);

        citySearchEditText = findViewById(R.id.citySearchEditText);
        addedLocationsList = findViewById(R.id.addedLocationsList);
        
        // Error fix: Use settingsBackBtn ID as defined in XML
        ImageView backBtn = findViewById(R.id.settingsBackBtn);
        
        requestQueue = Volley.newRequestQueue(this);
        sharedPreferences = getSharedPreferences("WeatherApp", MODE_PRIVATE);
        citySet = new HashSet<>(sharedPreferences.getStringSet("cities", new HashSet<>()));

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        loadAddedCities();

        citySearchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String city = citySearchEditText.getText().toString().trim();
                if (!city.isEmpty()) {
                    addNewCity(city);
                }
                return true;
            }
            return false;
        });
    }

    private void addNewCity(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
        
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String cityName = response.getString("name");
                        if (!citySet.contains(cityName)) {
                            citySet.add(cityName);
                            sharedPreferences.edit().putStringSet("cities", citySet).apply();
                            addCityCard(cityName, response.getJSONObject("main").getDouble("temp"), 
                                    response.getJSONArray("weather").getJSONObject(0).getString("main"));
                            citySearchEditText.setText("");
                        } else {
                            Toast.makeText(this, "City already added!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }, error -> Toast.makeText(this, "City not found!", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void loadAddedCities() {
        for (String city : citySet) {
            fetchCityData(city);
        }
    }

    private void fetchCityData(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        addCityCard(response.getString("name"), response.getJSONObject("main").getDouble("temp"),
                                response.getJSONArray("weather").getJSONObject(0).getString("main"));
                    } catch (JSONException e) { e.printStackTrace(); }
                }, error -> {});
        requestQueue.add(request);
    }

    private void addCityCard(String name, double temp, String desc) {
        View card = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, addedLocationsList, false);
        card.setBackgroundResource(R.drawable.glass_card);
        card.setPadding(40, 40, 40, 40);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);

        TextView text1 = card.findViewById(android.R.id.text1);
        TextView text2 = card.findViewById(android.R.id.text2);

        text1.setText(name);
        text1.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        text1.setTextSize(22);

        text2.setText(String.format(Locale.getDefault(), "%.0f°C  |  %s", temp, desc));
        text2.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));

        card.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("city", name);
            setResult(RESULT_OK, intent);
            finish();
        });

        addedLocationsList.addView(card);
    }
}