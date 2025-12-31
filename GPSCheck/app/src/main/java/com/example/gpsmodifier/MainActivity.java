package com.example.gpsmodifier;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private LocationManager locationManager;
    private LocationListener locationListener;
    private TextView locationTextView;
    private TextView statusTextView; // 新增：状态显示

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationTextView = findViewById(R.id.locationTextView);
        statusTextView = findViewById(R.id.statusTextView); // 初始化状态TextView

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (location != null) {
                    // 检测是否来自模拟提供者
                    if (location.isFromMockProvider()) {
                        statusTextView.setText("检测到GPS位置篡改!"); // 状态显示
                        statusTextView.setTextColor(0xFFFF0000); // 红色警告
                    } else {
                        statusTextView.setText("GPS位置安全。"); // 状态显示
                        statusTextView.setTextColor(0xFF00FF00); // 绿色安全
                    }

                    // 显示经纬度
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    locationTextView.setText("经度: " + longitude + "  纬度: " + latitude);
                } else {
                    locationTextView.setText("经纬度信息未获取，请检查GPS权限");
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(String provider) {}

            @Override
            public void onProviderDisabled(String provider) {
                locationTextView.setText("GPS权限未开启或接口异常！");
                statusTextView.setText(""); // 清除状态
            }
        };

        // 权限检查
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        } else {
            startListeningForLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startListeningForLocation();
            }
        }
    }

    private void startListeningForLocation() {
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
}