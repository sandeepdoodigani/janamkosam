package com.userapp.janamkosam;

/**
 * Created by Abhishek on 03-01-2017.
 */
public class getPostS {
    private String post1;
    private String imageUrl;
    private String phone;
    private String name;
    private String time;
    private String uid;
    private String Location;
    private String videoUrl;




    public getPostS(){


    }

    public getPostS(String post1, String imageUrl, String phone, String name, String time, String uid, String Location,  String videoUrl) {
        this.post1 = post1;
        this.imageUrl = imageUrl;
        this.phone = phone;
        this.name = name;
        this.time = time;
        this.uid = uid;
        this.Location=Location;
        this.videoUrl=videoUrl;
    }


    public void setPost1(String post) {
        this.post1 = post;
    }

    public void setimageUrl(String image) {
        this.imageUrl = image;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getimageUrl() {

        return imageUrl;
    }

    public String getPost1() {
        return post1;
    }

    public String getPhone() {
        return phone;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setvideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }



    public String getName() {
        return name;
    }

    public String getTime() {
        return time;
    }
    public void setUid(String uid) {
        this.uid = uid;
    }



    public String getUid() {
        return uid;
    }

    public String getLocation() {
        return Location;
    }

    public String getvideoUrl() {
        return videoUrl;
    }

    public void setLocation(String Location) {
        this.Location = Location;
    }
}
