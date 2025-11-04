
package com.example.ep_gerardoolmos_411_unidad3;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements fragment_sensor.OnMovementListener {

    private mapafragment mapFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container_sensor, new fragment_sensor())
                    .commit();

            mapFragment = new mapafragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container_map, mapFragment)
                    .commit();
        }
    }

    @Override
    public void onMovementChanged(String movementType) {
        if (mapFragment != null) {
            mapFragment.updateMarker(movementType);
        }
    }

    @Override
    public void onBruscoMovement(int consecutiveBruscoCount) {
        if (mapFragment != null && consecutiveBruscoCount >= 3) {
            mapFragment.moveMarkerOnBrusco();
        }
    }
}

