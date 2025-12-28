package com.example.currencyconverterapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;


import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;

import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CurrencyConverterActivity extends AppCompatActivity {

    private android.widget.AutoCompleteTextView autoCompleteFrom, autoCompleteTo;
    private EditText etAmount;
    private Button btnConvert;
    private TextView tvResult;

    // Expanded currency list
    private final String[] currencies = {
            "USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "CNY", "SEK", "NZD",
            "MXN", "SGD", "HKD", "NOK", "KRW", "TRY", "RUB", "INR", "BRL", "ZAR",
            "AED", "AFN", "ALL", "AMD", "ANG", "AOA", "ARS", "AWG", "AZN", "BAM",
            "BBD", "BDT", "BGN", "BHD", "BIF", "BMD", "BND", "BOB", "BSD", "BTN",
            "BWP", "BYN", "BZD", "CDF", "CLP", "COP", "CRC", "CUP", "CVE", "CZK",
            "DJF", "DKK", "DOP", "DZD", "EGP", "ERN", "ETB", "FJD", "FKP", "FOK",
            "GEL", "GGP", "GHS", "GIP", "GMD", "GNF", "GTQ", "GYD", "HNL", "HRK",
            "HTG", "HUF", "IDR", "ILS", "IMP", "IQD", "IRR", "ISK", "JEP", "JMD",
            "JOD", "KES", "KGS", "KHR", "KID", "KMF", "KWD", "KYD", "KZT", "LAK",
            "LBP", "LKR", "LRD", "LSL", "LYD", "MAD", "MDL", "MGA", "MKD", "MMK",
            "MNT", "MOP", "MRU", "MUR", "MVR", "MWK", "MYR", "MZN", "NAD", "NGN",
            "NIO", "NPR", "OMR", "PAB", "PEN", "PGK", "PHP", "PKR", "PLN", "PYG",
            "QAR", "RON", "RSD", "RWF", "SAR", "SBD", "SCR", "SDG", "SHP", "SLE",
            "SLL", "SOS", "SRD", "SSP", "STN", "SYP", "SZL", "THB", "TJS", "TMT",
            "TND", "TOP", "TTD", "TVD", "TWD", "TZS", "UAH", "UGX", "UYU", "UZS",
            "VES", "VND", "VUV", "WST", "XAF", "XCD", "XDR", "XOF", "XPF", "YER",
            "ZMW", "ZWL"
    };
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_converter);
        
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        autoCompleteFrom = findViewById(R.id.autoCompleteFrom);
        autoCompleteTo = findViewById(R.id.autoCompleteTo);
        etAmount = findViewById(R.id.etAmount);
        btnConvert = findViewById(R.id.btnConvert);
        tvResult = findViewById(R.id.tvResult);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                currencies
        );
        
        autoCompleteFrom.setAdapter(adapter);
        autoCompleteTo.setAdapter(adapter);
        
        // Set defaults without filtering
        autoCompleteFrom.setText(currencies[0], false);
        autoCompleteTo.setText(currencies[1], false);

        android.view.View ivReverse = findViewById(R.id.ivReverse);
        ivReverse.setOnClickListener(v -> {
            String from = autoCompleteFrom.getText().toString();
            String to = autoCompleteTo.getText().toString();
            autoCompleteFrom.setText(to, false);
            autoCompleteTo.setText(from, false);
        });

        btnConvert.setOnClickListener(v -> convertWithApi());
    }

    private void convertWithApi() {
        String from = autoCompleteFrom.getText().toString();
        String to = autoCompleteTo.getText().toString();
        String amountStr = etAmount.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount < 0) {
            Toast.makeText(this, "Amount must be positive", Toast.LENGTH_SHORT).show();
            return;
        }

        if (from.equals(to)) {
            tvResult.setText(new DecimalFormat("#,##0.00").format(amount));
            return;
        }

        tvResult.setText("Loading...");

        executor.execute(() -> {
            try {
                // ExchangeRate-API (Free, standard URL)
                String urlStr = "https://open.er-api.com/v6/latest/" + from;

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000); // Shorter timeout to fall back quickly
                conn.setReadTimeout(5000);

                int code = conn.getResponseCode();
                if (code != 200) {
                    throw new RuntimeException("HTTP Error: " + code);
                }

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                conn.disconnect();

                JSONObject json = new JSONObject(sb.toString());
                JSONObject rates = json.getJSONObject("rates");

                if (!rates.has(to)) {
                   throw new RuntimeException("Rate not found for " + to);
                }

                double rate = rates.getDouble(to);
                
                // Cache the rate
                getSharedPreferences("RatesCache", MODE_PRIVATE)
                        .edit()
                        .putFloat(from + "_" + to, (float) rate)
                        .apply();

                double converted = amount * rate;

                runOnUiThread(() -> {
                    DecimalFormat df = new DecimalFormat("#,##0.00");
                    tvResult.setText(df.format(converted));
                    saveToHistory(from, to, amount, converted);
                });

            } catch (Exception ex) {
                // Fallback to cache
                android.content.SharedPreferences prefs = getSharedPreferences("RatesCache", MODE_PRIVATE);
                float cachedRate = prefs.getFloat(from + "_" + to, -1);

                if (cachedRate != -1) {
                    double converted = amount * cachedRate;
                    runOnUiThread(() -> {
                        DecimalFormat df = new DecimalFormat("#,##0.00");
                        tvResult.setText(df.format(converted));
                        Toast.makeText(this, "Offline Mode: Using cached rate", Toast.LENGTH_SHORT).show();
                        // Optional: Don't save offline conversions to history effectively to avoid syncing issues? 
                        // Or save them. Let's save them.
                        saveToHistory(from, to, amount, converted);
                    });
                } else {
                    runOnUiThread(() -> {
                        tvResult.setText("Error");
                        Toast.makeText(this, "Failed. Check internet.", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private void saveToHistory(String from, String to, double amount, double result) {
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            ConversionHistory history = new ConversionHistory(
                    from, to, amount, result, com.google.firebase.Timestamp.now()
            );
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .collection("history")
                    .add(history);
        }
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.menu_logout) {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.menu_chat) {
            startActivity(new Intent(this, ChatActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
