package com.userapp.janamkosam;

public class NewsItem {
    private String title;
    private String description;
    private String imageurl;
    private String time;
    private String key;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public NewsItem() {
    }
    public NewsItem(String title, String description, String imageurl, String time) {
        this.title = title;
        this.description = description;
        this.imageurl = imageurl;
        this.time = time;
    }

    public String getImageurl() {
        if (imageurl == null){
            imageurl="";
        }
        return imageurl;
    }

    public void setImageurl(String imageurl) {
        this.imageurl = imageurl;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }



    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return  description.replaceAll("<[^>]*>", "");
    }
}
