package com.userapp.janamkosam;

import android.util.Log;

public class Ad {
    private String ad_link;
    private String duration;
    private String image_url;
    private String phone_number;
    private String description;
    private long timestamp;
    private String key;

    public Ad() {
        // Required empty constructor for Firebase
    }

    public Ad(String ad_link, String duration, String image_url, String phone_number, String description, long timestamp) {
        this.ad_link = ad_link;
        this.duration = duration;
        this.image_url = image_url;
        this.phone_number = phone_number;
        this.description = description;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getAd_link() {
        return ad_link;
    }

    public void setAd_link(String ad_link) {
        this.ad_link = ad_link;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getTimestamp() {
        Log.i("Timestamp Ad:", String.valueOf(timestamp));
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}

