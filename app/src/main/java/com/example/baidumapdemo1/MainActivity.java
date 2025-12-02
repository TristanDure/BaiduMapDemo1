package com.example.baidumapdemo1;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.maps.AMap;
import com.amap.api.maps.LocationSource;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.MyLocationStyle;

public class MainActivity extends AppCompatActivity implements LocationSource, AMapLocationListener {

    private MapView mMapView = null;
    private AMap aMap = null;

    // 定位需要的对象
    private OnLocationChangedListener mListener;
    private AMapLocationClient mlocationClient;
    private AMapLocationClientOption mViewOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.amap.api.maps.MapsInitializer.updatePrivacyShow(this, true, true);
        com.amap.api.maps.MapsInitializer.updatePrivacyAgree(this, true);
        setContentView(R.layout.activity_main);

        // 1. 获取地图控件引用
        mMapView = findViewById(R.id.map);
        // 在activity执行onCreate时执行mMapView.onCreate(savedInstanceState)，创建地图
        mMapView.onCreate(savedInstanceState);

        // 2. 检查权限，如果权限通过则初始化地图
        checkPermissions();
    }

    /**
     * 初始化地图和定位设置
     */
    private void init() {
        if (aMap == null) {
            aMap = mMapView.getMap();
        }

        // 设置定位监听
        aMap.setLocationSource(this);
        // 设置为true表示显示定位层并可触发定位，false表示隐藏定位层并不可触发定位，默认false
        aMap.setMyLocationEnabled(true);

        // --- 核心设置：自定义定位蓝点 ---
        MyLocationStyle myLocationStyle;
        myLocationStyle = new MyLocationStyle();

        // 初始化定位蓝点样式类
        // LOCATION_TYPE_LOCATE: 定位一次，且将视角移动到地图中心点。
        // 这就是你要的功能：自动移到你的位置！
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE);

        // 设置连续定位模式下的定位间隔，只在连续定位模式下生效，单次定位模式下不会生效。单位为毫秒。
        myLocationStyle.interval(2000);

        // 设置蓝点的图标等，如果不设置就是默认的小蓝点
        // myLocationStyle.myLocationIcon(BitmapDescriptorFactory.fromResource(R.drawable.your_icon));

        // 设置定位蓝点的Style
        aMap.setMyLocationStyle(myLocationStyle);

        // 开启以显示室内地图
        aMap.showIndoorMap(true);
    }

    /**
     * 必须重写的方法：定位成功后的回调
     */
    @Override
    public void onLocationChanged(AMapLocation amapLocation) {
        if (mListener != null && amapLocation != null) {
            if (amapLocation.getErrorCode() == 0) {
                // 显示系统小蓝点
                mListener.onLocationChanged(amapLocation);
                Log.d("AMap", "定位成功: " + amapLocation.getAddress());
            } else {
                String errText = "定位失败," + amapLocation.getErrorCode()+ ": " + amapLocation.getErrorInfo();
                Log.e("AmapError", errText);
                Toast.makeText(this, errText, Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * 必须重写的方法：激活定位
     */
    @Override
    public void activate(OnLocationChangedListener listener) {
        mListener = listener;
        if (mlocationClient == null) {
            try {
                // 初始化定位
                AMapLocationClient.updatePrivacyShow(this, true, true);
                AMapLocationClient.updatePrivacyAgree(this, true);

                mlocationClient = new AMapLocationClient(this);
                mViewOptions = new AMapLocationClientOption();
                // 设置定位监听
                mlocationClient.setLocationListener(this);
                // 设置为高精度定位模式
                mViewOptions.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
                // 设置定位参数
                mlocationClient.setLocationOption(mViewOptions);
                // 启动定位
                mlocationClient.startLocation();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 必须重写的方法：停止定位
     */
    @Override
    public void deactivate() {
        mListener = null;
        if (mlocationClient != null) {
            mlocationClient.stopLocation();
            mlocationClient.onDestroy();
        }
        mlocationClient = null;
    }

    /**
     * 动态权限申请
     */
    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
            } else {
                init();
            }
        } else {
            init();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                init();
            } else {
                Toast.makeText(this, "必须授权才能定位", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- 下面是地图生命周期管理，非常重要，高德地图必须加 ---

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(mMapView != null) {
            mMapView.onDestroy();
        }
        if(mlocationClient != null){
            mlocationClient.onDestroy();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(mMapView != null) {
            mMapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if(mMapView != null) {
            mMapView.onPause();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if(mMapView != null) {
            mMapView.onSaveInstanceState(outState);
        }
    }
}
