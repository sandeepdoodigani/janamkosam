package com.userapp.janamkosam;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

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
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

import static android.content.ContentValues.TAG;

public class Register extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {
    EditText name_e,email_e,age,address;

    TextView uploadPic;
    ImageView profilePic;
    TextView submit;
    String uid;
    FirebaseAuth mauth;
    DatabaseReference mref;
    View parentLayout;
    String imageEncoded;
    private static final int SELECT_FILE1 = 1;
    private static final int CAMERA_REQUEST = 1888;
    GoogleApiClient mGoogleApiClient;
    double latitude,longitude;
    LocationRequest mLocationRequest;
    Geocoder geocoder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mauth=FirebaseAuth.getInstance();
        uid=mauth.getCurrentUser().getUid();
        mref=FirebaseDatabase.getInstance().getReference();
        parentLayout = findViewById(android.R.id.content);
        name_e=(EditText)findViewById(R.id.name);
        email_e=(EditText)findViewById(R.id.email);
        age=(EditText)findViewById(R.id.age);
        address=(EditText)findViewById(R.id.address);


        submit=(TextView)findViewById(R.id.submit);
        uploadPic=(TextView)findViewById(R.id.uploadPic);
        profilePic=(ImageView) findViewById(R.id.profilePic);

        ActionBar actionBar= getSupportActionBar();
        if(actionBar!=null) {
            TextView tv = new TextView( getApplicationContext());
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("జనంకోసం");
            Typeface typeface = Typeface.createFromAsset( getApplicationContext().getAssets(), "fonts/telugu.otf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }


        if (mGoogleApiClient == null) {
            mGoogleApiClient = new GoogleApiClient.Builder(Register.this)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .addApi(LocationServices.API)
                    .build();
        }
        
        createLocationRequest();
        geocoder = new Geocoder(Register.this, Locale.getDefault());
        uploadPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder b = new AlertDialog.Builder(Register.this);
                LayoutInflater l = getLayoutInflater();
                View v1 = l.inflate(R.layout.selection, null);
                TextView gal=(TextView) v1.findViewById(R.id.gallery);
                TextView cam=(TextView)v1.findViewById(R.id.camera);
                b.setView(v1);
                final AlertDialog a=b.create();
                a.show();
                gal.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        a.dismiss();
                        openGallery(SELECT_FILE1);
                    }
                });
                cam.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        a.dismiss();
                        takeImageFromCamera(v);
                    }
                });
            }
        });



        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name_data = name_e.getText().toString();
                String age_data = age.getText().toString();
                String address_data = address.getText().toString();
                String email_data = email_e.getText().toString();

                if (!TextUtils.isEmpty(name_data) &&  !TextUtils.isEmpty(age_data)  && !TextUtils.isEmpty(address_data) &&  !TextUtils.isEmpty(email_data))
                {
                    if (!TextUtils.isEmpty(imageEncoded) ) {
                        mref.child("Users").child(uid).child("profilePic").setValue(imageEncoded);
                    }
                    mref.child("Users").child(uid).child("Name").setValue(name_data);
                    mref.child("Users").child(uid).child("Age").setValue(age_data);
                    mref.child("Users").child(uid).child("Address").setValue(address_data);
                    mref.child("Users").child(uid).child("Email").setValue(email_data).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Intent i = new Intent(Register.this, NavigationActivity.class);
                            startActivity(i);
                            finish();
                        }
                    });
                }
                else{
                    Snackbar snackbar = Snackbar
                            .make(parentLayout, "Please Fill all the details !!!", Snackbar.LENGTH_LONG);

                    snackbar.show();
                }

            }
        });

    }

    public void takeImageFromCamera(View view) {
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
    }
    public void openGallery(int req_code){

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent,"Select file to upload "), req_code);
    }

    public Bitmap getBitmapFromUri(Uri uri) {
        try {
            // Use ContentResolver to open the URI and fetch the bitmap
            ContentResolver contentResolver = getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(uri);
            return BitmapFactory.decodeStream(inputStream);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    public void encodeBitmapAndSaveToFirebase(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
        imageEncoded = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);


    }

    private void storeImage(Bitmap image) {
        String imageFilePath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/name.png";
        File pictureFile = new File(imageFilePath);
        if (pictureFile == null) {
            Log.d(TAG,
                    "Error creating media file, check storage permissions: ");// e.getMessage());
            return;
        }
        try {
            FileOutputStream fos = new FileOutputStream(pictureFile);
            image.compress(Bitmap.CompressFormat.PNG, 90, fos);
            fos.close();

//            selectedPath1 = imageFilePath;
//            tv.setText("Selected File paths : " + selectedPath1);
        } catch (FileNotFoundException e) {
            Log.d(TAG, "File not found: " + e.getMessage());
        } catch (IOException e) {
            Log.d(TAG, "Error accessing file: " + e.getMessage());
        }
    }
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == SELECT_FILE1 && resultCode == RESULT_OK) {
            try {
                Uri selectedImageUri = data.getData();

                //selectedPath1 = getFilePathFromUri(selectedImageUri);

                Bitmap bitmap_1 = getBitmapFromUri(selectedImageUri);
                encodeBitmapAndSaveToFirebase(bitmap_1);
                profilePic.setImageBitmap(bitmap_1);
                profilePic.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                Toast.makeText(this, "Error reading file !!!", Toast.LENGTH_SHORT).show();
            }


        } else if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {
            Bitmap mphoto = (Bitmap) data.getExtras().get("data");
            storeImage(mphoto);
            encodeBitmapAndSaveToFirebase(mphoto);
            profilePic.setImageBitmap(mphoto);
            profilePic.setVisibility(View.VISIBLE);
        }
    }
    public void onStart() {
        mGoogleApiClient.connect();
        super.onStart();
    }
    public void onStop() {
        mGoogleApiClient.disconnect();
        super.onStop();
    }

    String getAddress(double latitude, double longitude){
        List<Address> addresses = null;
        String location = "";
        try {
            addresses = geocoder.getFromLocation(latitude, longitude, 1);
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (addresses != null && addresses.size() > 0) {
            Address address = addresses.get(0);
            String addressLine = address.getAddressLine(0); // Full address
            String city = address.getLocality(); // City
            String state = address.getAdminArea(); // State
            String country = address.getCountryName(); // Country
            // Use the retrieved address information as needed
            location = addressLine;
        }
        return location;
    }
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        if (ActivityCompat.checkSelfPermission(Register.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(Register.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        try{
            LocationServices.FusedLocationApi.requestLocationUpdates(
                    mGoogleApiClient, mLocationRequest,this
            );
        }catch (Exception  e){
            e.printStackTrace();
        }
    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        latitude=location.getLatitude();
        longitude=location.getLongitude();
        if (TextUtils.isEmpty(address.getText())) {
            String address_geocode = getAddress(latitude, longitude);
            address.setText(address_geocode);
        }

    }

    protected void createLocationRequest() {
//        if (!canGetLocation()) {
//            //DO SOMETHING USEFUL HERE. ALL GPS PROVIDERS ARE CURRENTLY ENABLED
//            showSettingsAlert();
//        }
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(1000 * 10);
        mLocationRequest.setFastestInterval(1000 * 5);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder lBuilder = new LocationSettingsRequest.Builder().addLocationRequest(mLocationRequest);
        lBuilder.setAlwaysShow(true);

        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(mGoogleApiClient, lBuilder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(LocationSettingsResult result) {
                final Status status = result.getStatus();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        break;
                }
            }
        });

    }
}
