package com.example.lab12mob;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_LOC = 100;
    private TextView tvLat, tvLon;
    private RequestQueue requestQueue;
    private LocationManager locationManager;

    // Remplacer par l'IP de votre PC (ex: 192.168.1.XX)
    private final String insertUrl = "http://10.0.2.2/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLat = findViewById(R.id.tvLat);
        tvLon = findViewById(R.id.tvLon);
        Button btnMap = findViewById(R.id.btnMap);

        requestQueue = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapsActivity.class)));

        askLocationPermissionAndStart();
    }

    private void askLocationPermissionAndStart() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOC);
        } else {
            startGpsUpdates();
        }
    }

    @SuppressLint("MissingPermission")
    private void startGpsUpdates() {
        // 5s et 0m pour les tests rapides
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 0, new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();

                tvLat.setText(String.format(Locale.getDefault(), "Lat: %.6f", lat));
                tvLon.setText(String.format(Locale.getDefault(), "Lon: %.6f", lon));

                String msg = String.format(getResources().getString(R.string.new_location),
                        String.valueOf(lat), String.valueOf(lon),
                        String.valueOf(location.getAltitude()), String.valueOf(location.getAccuracy()));

                addPosition(lat, lon);
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addPosition(double lat, double lon) {
        Log.d("GPS_APP", "Tentative d'envoi: lat=" + lat + ", lon=" + lon);
        StringRequest request = new StringRequest(Request.Method.POST, insertUrl,
                response -> Log.d("GPS_APP", "Réponse serveur: " + response),
                error -> {
                    String message = "Erreur inconnue";
                    if (error instanceof TimeoutError) message = "Timeout - Serveur injoignable (Vérifiez l'IP)";
                    else if (error instanceof NoConnectionError) message = "Pas de connexion internet";
                    else if (error instanceof AuthFailureError) message = "Erreur d'authentification";
                    else if (error instanceof ServerError) {
                        NetworkResponse response = error.networkResponse;
                        if (response != null) message = "Erreur Serveur " + response.statusCode;
                    } else if (error instanceof ParseError) message = "Erreur de parsing de la réponse";

                    Log.e("GPS_APP", "Erreur Volley: " + message);
                    if (error.networkResponse != null) {
                        Log.e("GPS_APP", "Code statut: " + error.networkResponse.statusCode);
                        Log.e("GPS_APP", "Données: " + new String(error.networkResponse.data));
                    }
                    Toast.makeText(this, "Erreur réseau: " + message, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("latitude", String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));
                params.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
                params.put("imei", Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID));
                return params;
            }
        };
        requestQueue.add(request);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOC && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startGpsUpdates();
        }
    }
}
