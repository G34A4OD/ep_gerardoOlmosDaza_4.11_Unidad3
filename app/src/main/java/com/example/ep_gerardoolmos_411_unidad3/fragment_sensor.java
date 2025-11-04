
package com.example.ep_gerardoolmos_411_unidad3;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class fragment_sensor extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private Sensor giroscopio;
    private TextView aceler_x_valor, aceler_y_valor, aceler_z_valor;
    private TextView giro_x_valor, giro_y_valor, giro_z_valor;
    private TextView aceler_precision, giro_precision;

    private ProgressBar aceler_x_bar, aceler_y_bar, accel_z_bar;
    private ProgressBar gyro_x_bar, gyro_y_bar, gyro_z_bar;

    private ArrayList<Float> accelHistoryX = new ArrayList<>();
    private ArrayList<Float> accelHistoryY = new ArrayList<>();
    private ArrayList<Float> accelHistoryZ = new ArrayList<>();
    private int bruscoCount = 0;
    private int consecutiveBruscoCount = 0;

    private OnMovementListener movementListener;

    public interface OnMovementListener {
        void onMovementChanged(String movementType);
        void onBruscoMovement(int consecutiveBruscoCount);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            movementListener = (OnMovementListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement OnMovementListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sensor, container, false);

        aceler_x_valor = view.findViewById(R.id.aceler_x_valor);
        aceler_y_valor = view.findViewById(R.id.aceler_y_valor);
        aceler_z_valor = view.findViewById(R.id.aceler_z_valor);
        giro_x_valor = view.findViewById(R.id.giro_x_valor);
        giro_y_valor = view.findViewById(R.id.giro_y_valor);
        giro_z_valor = view.findViewById(R.id.giro_z_valor);

        aceler_precision = view.findViewById(R.id.aceler_precision);
        giro_precision = view.findViewById(R.id.giro_precision);

        aceler_x_bar = view.findViewById(R.id.aceler_x_bar);
        aceler_y_bar = view.findViewById(R.id.aceler_y_bar);
        accel_z_bar = view.findViewById(R.id.aceler_z_bar);

        gyro_x_bar = view.findViewById(R.id.giro_x_bar);
        gyro_y_bar = view.findViewById(R.id.giro_y_bar);
        gyro_z_bar = view.findViewById(R.id.giro_z_bar);

        sensorManager = (SensorManager) getActivity().getSystemService(Context.SENSOR_SERVICE);
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        sensorManager.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            aceler_x_valor.setText(String.format("%.2f", x));
            aceler_y_valor.setText(String.format("%.2f", y));
            aceler_z_valor.setText(String.format("%.2f", z));

            aceler_x_bar.setProgress((int) (50 + x * 5));
            aceler_y_bar.setProgress((int) (50 + y * 5));
            accel_z_bar.setProgress((int) (50 + z * 5));

            manageAccelHistory(x, y, z);
            classifyMovement(x, y, z);

        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            giro_x_valor.setText(String.format("%.2f", x));
            giro_y_valor.setText(String.format("%.2f", y));
            giro_z_valor.setText(String.format("%.2f", z));

            gyro_x_bar.setProgress((int) (50 + x * 10));
            gyro_y_bar.setProgress((int) (50 + y * 10));
            gyro_z_bar.setProgress((int) (50 + z * 10));
        }
    }

    private void manageAccelHistory(float x, float y, float z) {
        if (accelHistoryX.size() >= 10) {
            accelHistoryX.remove(0);
            accelHistoryY.remove(0);
            accelHistoryZ.remove(0);
        }
        accelHistoryX.add(x);
        accelHistoryY.add(y);
        accelHistoryZ.add(z);
    }

    private void classifyMovement(float x, float y, float z) {
        if ((x > 5 || x < -5) || (y > 5 || y < -5) || (z > 5 || z < -5)) {
            movementListener.onMovementChanged("Brusco");
            bruscoCount = bruscoCount + 1;
            consecutiveBruscoCount = consecutiveBruscoCount + 1;
            movementListener.onBruscoMovement(consecutiveBruscoCount);
        } else if ((x > 2 || x < -2) || (y > 2 || y < -2) || (z > 2 || z < -2)) {
            movementListener.onMovementChanged("Moderado");
            consecutiveBruscoCount = 0;
        } else {
            movementListener.onMovementChanged("Suave");
            consecutiveBruscoCount = 0;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String precisionText = "Precisión: ";
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                precisionText += "Alta";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                precisionText += "Media";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                precisionText += "Baja";
                break;
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                precisionText += "No confiable";
                break;
        }
        if (sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            aceler_precision.setText(precisionText);
        } else if (sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            giro_precision.setText(precisionText);
        }
    }
}
