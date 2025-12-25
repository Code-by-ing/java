package org.example.util;


import com.alibaba.fastjson.JSONObject;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class BaiduMapUtil {
    // 百度地图AK（替换为自己的AK）
    private static final String BAIDU_MAP_AK = "你的百度地图AK";
    // 地理编码API地址
    private static final String GEOCODING_API = "https://api.map.baidu.com/geocoding/v3/";

    private final OkHttpClient okHttpClient = new OkHttpClient();

    /**
     * 地址转经纬度（BD-09坐标系）
     * @param address 具体地址（如：北京市东城区王府井大街）
     * @param city 城市（可选，如：北京）
     * @return 经纬度结果（lng: 经度, lat: 纬度）
     */
    public GeoResult addressToLngLat(String address, String city) {
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(GEOCODING_API);
        urlBuilder.append("?address=").append(encode(address))
                .append("&output=json")
                .append("&ak=").append(BAIDU_MAP_AK);
        if (city != null && !city.isEmpty()) {
            urlBuilder.append("&city=").append(encode(city));
        }

        Request request = new Request.Builder()
                .url(urlBuilder.toString())
                .get()
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String responseBody = response.body().string();
                JSONObject json = JSONObject.parseObject(responseBody);

                // 解析返回结果
                int status = json.getIntValue("status");
                if (status == 0) { // 0=成功
                    JSONObject result = json.getJSONObject("result");
                    JSONObject location = result.getJSONObject("location");
                    double lng = location.getDoubleValue("lng"); // 经度
                    double lat = location.getDoubleValue("lat"); // 纬度
                    return new GeoResult(true, lng, lat, "解析成功");
                } else {
                    String errMsg = json.getString("message");
                    return new GeoResult(false, 0, 0, "解析失败：" + errMsg);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return new GeoResult(false, 0, 0, "请求失败：" + e.getMessage());
        }
        return new GeoResult(false, 0, 0, "未知错误");
    }

    // URL编码（处理中文地址）
    private String encode(String str) {
        try {
            return java.net.URLEncoder.encode(str, "UTF-8");
        } catch (Exception e) {
            return str;
        }
    }

    // 结果封装类
    public static class GeoResult {
        private boolean success; // 是否成功
        private double lng;      // 经度
        private double lat;      // 纬度
        private String msg;      // 提示信息

        // 构造方法、getter/setter 省略
        public GeoResult(boolean success, double lng, double lat, String msg) {
            this.success = success;
            this.lng = lng;
            this.lat = lat;
            this.msg = msg;
        }

        // getter/setter
        public boolean isSuccess() { return success; }
        public double getLng() { return lng; }
        public double getLat() { return lat; }
        public String getMsg() { return msg; }
    }
}