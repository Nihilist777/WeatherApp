package com.example.weatherapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText user_field = findViewById(R.id.user_field);
        Button main_btn = findViewById(R.id.main_btn);
        TextView result_info = findViewById(R.id.result_info);

        main_btn.setOnClickListener(v -> {
            String city = user_field.getText().toString().trim();
            if (city.isEmpty()) {
                Toast.makeText(MainActivity.this, R.string.no_user_input, Toast.LENGTH_LONG).show();
                return;
            }

            String key = "89d9a5b223c24f6215d067c7a8ced923";
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + key + "&units=metric&lang=en";

            result_info.setText(getString(R.string.result_waiting));

            executor.execute(() -> {
                try {
                    URL url = new URL(urlStr);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.connect();

                    InputStream stream = connection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
                    StringBuilder buffer = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        buffer.append(line).append("\n");
                    }

                    String result = buffer.toString();
                    connection.disconnect();
                    reader.close();

                    String weatherInfo = parseWeatherData(result);

                    runOnUiThread(() -> result_info.setText(weatherInfo));

                } catch (IOException | JSONException e) {
                    Log.e(TAG, "Error fetching weather data", e);
                    runOnUiThread(() -> result_info.setText(getString(R.string.result_error)));
                }
            });
        });
    }

    private String parseWeatherData(String json) throws JSONException {
        JSONObject jsonObject = new JSONObject(json);
        double temp = jsonObject.getJSONObject("main").getDouble("temp");
        double feelsLike = jsonObject.getJSONObject("main").getDouble("feels_like");
        int humidity = jsonObject.getJSONObject("main").getInt("humidity");
        String description = jsonObject
                .getJSONArray("weather")
                .getJSONObject(0)
                .getString("description");
        double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");

        return "Temperature: " + temp + "°C\n"
                + "Feels like: " + feelsLike + "°C\n"
                + "Humidity: " + humidity + "%\n"
                + "Wind speed: " + windSpeed + " m/s\n"
                + "Condition: " + description;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
