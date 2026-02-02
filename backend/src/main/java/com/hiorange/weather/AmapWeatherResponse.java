package com.hiorange.weather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Amap weather API response (v3/weather/weatherInfo, extensions=base).
 * Only fields we need are declared.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AmapWeatherResponse {

    /** 1 = success, 0 = failure */
    private String status;
    private String info;
    /** 实况天气列表，base 时通常一条 */
    private List<Live> lives;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public List<Live> getLives() {
        return lives;
    }

    public void setLives(List<Live> lives) {
        this.lives = lives;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Live {
        private String province;
        private String city;
        private String adcode;
        private String weather;
        private String temperature;
        private String winddirection;
        private String windpower;
        private String humidity;
        private String reporttime;

        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getAdcode() { return adcode; }
        public void setAdcode(String adcode) { this.adcode = adcode; }
        public String getWeather() { return weather; }
        public void setWeather(String weather) { this.weather = weather; }
        public String getTemperature() { return temperature; }
        public void setTemperature(String temperature) { this.temperature = temperature; }
        public String getWinddirection() { return winddirection; }
        public void setWinddirection(String winddirection) { this.winddirection = winddirection; }
        public String getWindpower() { return windpower; }
        public void setWindpower(String windpower) { this.windpower = windpower; }
        public String getHumidity() { return humidity; }
        public void setHumidity(String humidity) { this.humidity = humidity; }
        public String getReporttime() { return reporttime; }
        public void setReporttime(String reporttime) { this.reporttime = reporttime; }
    }
}
