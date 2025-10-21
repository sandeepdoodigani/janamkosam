package com.userapp.janamkosam;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static android.content.ContentValues.TAG;
import static com.userapp.janamkosam.Profile.decodeFromFirebaseBase64;

public class EditProfile extends AppCompatActivity {
    EditText name_e,email_e,age,address;

    TextView uploadPic;
    ImageView profilePic, close;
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
        setContentView(R.layout.activity_edit_profile);
        name_e=(EditText)findViewById(R.id.name);
        email_e=(EditText)findViewById(R.id.email);
        age=(EditText)findViewById(R.id.age);
        address=(EditText)findViewById(R.id.address);


        submit=(TextView)findViewById(R.id.submit);
        uploadPic=(TextView)findViewById(R.id.uploadPic);
        profilePic=(ImageView) findViewById(R.id.profilePic);
        close = (ImageView) findViewById(R.id.close);

        mauth = FirebaseAuth.getInstance();
        uid = mauth.getUid();
        mref = FirebaseDatabase.getInstance().getReference().child("Users").child(Objects.requireNonNull(uid));

        mref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    name_e.setText(Objects.requireNonNull(snapshot.child("Name").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }

                try {
                    email_e.setText(Objects.requireNonNull(snapshot.child("Email").getValue()).toString());
                }catch (Exception e){
                    e.printStackTrace();
                }
                try {
                    age.setText(Objects.requireNonNull(snapshot.child("Age").getValue()).toString());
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
                    profilePic.setImageBitmap(image1);


                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        uploadPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder b = new AlertDialog.Builder(EditProfile.this);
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

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
                finish();
            }
        });

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name_data = name_e.getText().toString();
                String age_data = age.getText().toString();
                String address_data = address.getText().toString();
                String email_data = email_e.getText().toString();
                DatabaseReference mref1=FirebaseDatabase.getInstance().getReference();
                if (!TextUtils.isEmpty(name_data) &&  !TextUtils.isEmpty(age_data)  && !TextUtils.isEmpty(address_data) &&  !TextUtils.isEmpty(email_data))
                {
                    if (!TextUtils.isEmpty(imageEncoded) ) {
                        Log.i("imageEncoded:", imageEncoded);
                        mref1.child("Users").child(uid).child("profilePic").setValue(imageEncoded);
                    }
                    mref1.child("Users").child(uid).child("Name").setValue(name_data);
                    mref1.child("Users").child(uid).child("Age").setValue(age_data);
                    mref1.child("Users").child(uid).child("Address").setValue(address_data);
                    mref1.child("Users").child(uid).child("Email").setValue(email_data).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            CustomToast customToast = new CustomToast();
                            String submitted_text = "Profile Update";
                            customToast.Show_Toast(getApplicationContext(),findViewById (android.R.id.content).getRootView (),submitted_text);
                            onBackPressed();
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
}
