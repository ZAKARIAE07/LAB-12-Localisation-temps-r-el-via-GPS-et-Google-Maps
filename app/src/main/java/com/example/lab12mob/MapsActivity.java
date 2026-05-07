package com.example.lab12mob;

import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private RequestQueue requestQueue;

    private final String showUrl = "http://10.0.2.2/localisation/showPositions.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        requestQueue = Volley.newRequestQueue(getApplicationContext());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        setUpMap();
    }

    private void setUpMap() {
        Log.d("GPS_APP", "Chargement des positions depuis: " + showUrl);
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                showUrl,
                null,
                response -> {
                    Log.d("GPS_APP", "Positions reçues: " + response.toString());
                    try {
                        JSONArray positions = response.getJSONArray("positions");
                        if (positions.length() == 0) {
                            Toast.makeText(this, "Aucune position enregistrée", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        mMap.clear(); // Nettoyer la carte avant d'ajouter les nouveaux marqueurs
                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject position = positions.getJSONObject(i);
                            double lat = position.getDouble("latitude");
                            double lon = position.getDouble("longitude");
                            LatLng latLng = new LatLng(lat, lon);

                            mMap.addMarker(new MarkerOptions()
                                    .position(latLng)
                                    .title("Date: " + position.getString("date")));

                            if (i == 0) {
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 12));
                            }
                        }
                    } catch (JSONException e) {
                        Log.e("GPS_APP", "Erreur JSON: " + e.getMessage());
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("GPS_APP", "Erreur chargement positions: " + error.toString());
                    if (error.networkResponse != null) {
                        Log.e("GPS_APP", "Code: " + error.networkResponse.statusCode);
                        Log.e("GPS_APP", "Data: " + new String(error.networkResponse.data));
                    }
                    Toast.makeText(this, "Erreur de chargement: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );

        requestQueue.add(jsonObjectRequest);
    }
}