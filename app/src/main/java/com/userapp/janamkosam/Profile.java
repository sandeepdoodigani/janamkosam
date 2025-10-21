package com.userapp.janamkosam;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;


/**
 * A simple {@link Fragment} subclass.
 */
public class Profile extends Fragment  {

    public Profile() {
        // Required empty public constructor
    }

    TextView name,name1, email, phone, logout, age,address, editProfile;
    DatabaseReference mref;
    FirebaseAuth mauth;
    ImageView profilepic_d;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        name = view.findViewById(R.id.name);
        name1 = view.findViewById(R.id.name1);
        email = view.findViewById(R.id.email);
        age = view.findViewById(R.id.age);
        address = view.findViewById(R.id.adress);
        logout = view.findViewById(R.id.logout);
        editProfile = view.findViewById(R.id.editProfile);

        profilepic_d = view.findViewById(R.id.profilepic_d);


        mauth = FirebaseAuth.getInstance();

        mref = FirebaseDatabase.getInstance().getReference().child("Users").child(Objects.requireNonNull(mauth.getUid()));
        Activity activity = getActivity();
        Context mc = getActivity();
        ActionBar actionBar = ((AppCompatActivity) mc).getSupportActionBar();
        if(actionBar!=null) {
            TextView tv = new TextView(mc);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("ప్రొఫైల్");
            Typeface typeface = Typeface.createFromAsset(mc.getAssets(), "fonts/telugu.otf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }

        mref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    name.setText(Objects.requireNonNull(snapshot.child("Name").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }
                try {
                    name1.setText(Objects.requireNonNull(snapshot.child("Name").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }
                try {
                    email.setText(Objects.requireNonNull(snapshot.child("Email").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }
                try {
                    age.setText(Objects.requireNonNull(snapshot.child("Age").getValue()).toString() + " Years");
                }catch (Exception e){
                    e.printStackTrace();
                }
                try {
                    address.setText(Objects.requireNonNull(snapshot.child("Address").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }

                try {
                    String profilepic_encoded = snapshot.child("profilePic").getValue().toString();
                    Bitmap image1 = decodeFromFirebaseBase64(profilepic_encoded);
                    //image.setVisibility(View.VISIBLE);
                    profilepic_d.setImageBitmap(image1);


                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
        editProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getActivity(), EditProfile.class);
                startActivity(i);
            }
        });

        return view;
    }

    public static Bitmap decodeFromFirebaseBase64(String image) throws IOException {
        byte[] decodedByteArray = android.util.Base64.decode(image, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedByteArray, 0, decodedByteArray.length);
    }
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }

}
