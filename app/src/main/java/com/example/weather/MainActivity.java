package com.example.weather;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText searchEditText;
    private TextView cityNameText, tempText, descriptionText, humidityText, windText, feelsLikeText, updatedText;
    private TextView pressureText, sunsetText, visibilityText, aqiText;
    private ImageView weatherIcon, addLocationBtn, moreOptionsBtn;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout forecastList, hourlyList;
    private RequestQueue requestQueue;

    private final String API_KEY = "cc50aa374239a7751f7e93b9aba9dbdc";
    private String currentCity = "Dhaka";
    private static final int REQUEST_CODE_MANAGE_CITIES = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        requestQueue = Volley.newRequestQueue(this);

        getWeatherData(currentCity);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            getWeatherData(currentCity);
        });

        addLocationBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ManageCitiesActivity.class);
            startActivityForResult(intent, REQUEST_CODE_MANAGE_CITIES);
        });

        // ৩ ডট (More) বাটনে ক্লিক করলে পপআপ মেনু দেখানো
        moreOptionsBtn.setOnClickListener(v -> showSettingsPopup(v));

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || 
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                String city = searchEditText.getText().toString().trim();
                if (!city.isEmpty()) {
                    currentCity = city;
                    getWeatherData(city);
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
                }
                return true;
            }
            return false;
        });
    }

    private void showSettingsPopup(View view) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.settings_popup, null);
        PopupWindow popupWindow = new PopupWindow(popupView, 
                LinearLayout.LayoutParams.WRAP_CONTENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT, true);

        TextView settingsOption = popupView.findViewById(R.id.settingsOption);
        settingsOption.setOnClickListener(v -> {
            popupWindow.dismiss();
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        popupWindow.showAsDropDown(view, 0, 10);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_MANAGE_CITIES && resultCode == RESULT_OK && data != null) {
            String city = data.getStringExtra("city");
            if (city != null) {
                currentCity = city;
                getWeatherData(city);
            }
        }
    }

    private void initViews() {
        searchEditText = findViewById(R.id.searchEditText);
        cityNameText = findViewById(R.id.cityNameText);
        tempText = findViewById(R.id.tempText);
        descriptionText = findViewById(R.id.descriptionText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        feelsLikeText = findViewById(R.id.feelsLikeText);
        pressureText = findViewById(R.id.pressureText);
        sunsetText = findViewById(R.id.sunsetText);
        visibilityText = findViewById(R.id.visibilityText);
        aqiText = findViewById(R.id.aqiText);
        weatherIcon = findViewById(R.id.weatherIcon);
        addLocationBtn = findViewById(R.id.addLocationBtn);
        moreOptionsBtn = findViewById(R.id.moreOptionsBtn);
        progressBar = findViewById(R.id.progressBar);
        updatedText = findViewById(R.id.updatedText);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        forecastList = findViewById(R.id.forecastList);
        hourlyList = findViewById(R.id.hourlyList);
    }

    private void getWeatherData(String city) {
        if (!swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        
        String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";

        JsonObjectRequest weatherRequest = new JsonObjectRequest(Request.Method.GET, weatherUrl, null,
                response -> {
                    try {
                        updateCurrentWeatherUI(response);
                        double lat = response.getJSONObject("coord").getDouble("lat");
                        double lon = response.getJSONObject("coord").getDouble("lon");
                        getForecastData(lat, lon);
                        getAirPollutionData(lat, lon);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> handleApiError(error));

        requestQueue.add(weatherRequest);
    }

    private void updateCurrentWeatherUI(JSONObject response) throws JSONException {
        JSONObject main = response.getJSONObject("main");
        JSONObject wind = response.getJSONObject("wind");
        JSONObject weather = response.getJSONArray("weather").getJSONObject(0);
        JSONObject sys = response.getJSONObject("sys");

        long dt = response.getLong("dt");
        updatedText.setText("Updated: " + formatTime(dt));

        cityNameText.setText(response.getString("name") + ", " + sys.getString("country"));
        tempText.setText(Math.round(main.getDouble("temp")) + "°C");
        String desc = weather.getString("description");
        descriptionText.setText(desc.substring(0, 1).toUpperCase() + desc.substring(1));
        
        humidityText.setText(main.getInt("humidity") + "%");
        windText.setText(wind.getDouble("speed") + " km/h");
        feelsLikeText.setText(Math.round(main.getDouble("feels_like")) + "°C");
        pressureText.setText(main.getInt("pressure") + " mbar");
        visibilityText.setText((response.getInt("visibility") / 1000) + " km");
        sunsetText.setText(formatTime(sys.getLong("sunset")));

        String iconUrl = "https://openweathermap.org/img/wn/" + weather.getString("icon") + "@4x.png";
        Glide.with(this).load(iconUrl).into(weatherIcon);
    }

    private void getForecastData(double lat, double lon) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY + "&units=metric";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    try {
                        JSONArray list = response.getJSONArray("list");
                        updateForecastUI(list);
                        updateHourlyUI(list);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> handleApiError(error));
        requestQueue.add(request);
    }

    private void updateForecastUI(JSONArray list) throws JSONException {
        forecastList.removeAllViews();
        for (int i = 0; i < list.length(); i += 8) {
            JSONObject dayObj = list.getJSONObject(i);
            long dateTxt = dayObj.getLong("dt");
            String dayName = new SimpleDateFormat("EEEE", Locale.getDefault()).format(new Date(dateTxt * 1000));
            if (i == 0) dayName = "Today";

            View view = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, null);
            TextView text1 = view.findViewById(android.R.id.text1);
            TextView text2 = view.findViewById(android.R.id.text2);
            
            text1.setText(dayName);
            text1.setTextColor(getResources().getColor(android.R.color.white));
            
            double min = dayObj.getJSONObject("main").getDouble("temp_min");
            double max = dayObj.getJSONObject("main").getDouble("temp_max");
            text2.setText(Math.round(min) + "° / " + Math.round(max) + "°  " + dayObj.getJSONArray("weather").getJSONObject(0).getString("main"));
            text2.setTextColor(getResources().getColor(android.R.color.darker_gray));
            
            forecastList.addView(view);
        }
    }

    private void updateHourlyUI(JSONArray list) throws JSONException {
        hourlyList.removeAllViews();
        for (int i = 0; i < 8; i++) {
            JSONObject hourObj = list.getJSONObject(i);
            View view = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, null);
            TextView text = view.findViewById(android.R.id.text1);
            
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(hourObj.getLong("dt") * 1000));
            String temp = Math.round(hourObj.getJSONObject("main").getDouble("temp")) + "°";
            
            text.setText(time + "\n" + temp);
            text.setTextColor(getResources().getColor(android.R.color.white));
            text.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            text.setPadding(30, 0, 30, 0);
            
            hourlyList.addView(view);
        }
    }

    private void getAirPollutionData(double lat, double lon) {
        String url = "https://api.openweathermap.org/data/2.5/air_pollution?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        int aqi = response.getJSONArray("list").getJSONObject(0).getJSONObject("main").getInt("aqi");
                        String aqiStatus = "Good";
                        if (aqi == 2) aqiStatus = "Fair";
                        else if (aqi == 3) aqiStatus = "Moderate";
                        else if (aqi == 4) aqiStatus = "Poor";
                        else if (aqi == 5) aqiStatus = "Very Poor";
                        aqiText.setText(aqiStatus + " (" + aqi + ")");
                    } catch (JSONException e) { e.printStackTrace(); }
                }, error -> {});
        requestQueue.add(request);
    }

    private String formatTime(long timestamp) {
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date(timestamp * 1000));
    }

    private void handleApiError(com.android.volley.VolleyError error) {
        progressBar.setVisibility(View.GONE);
        swipeRefreshLayout.setRefreshing(false);
        if (error.networkResponse != null && error.networkResponse.statusCode == 401) {
            Toast.makeText(this, "API Key is still activating...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error loading data!", Toast.LENGTH_SHORT).show();
        }
    }
}