package com.userapp.janamkosam;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
//import android.support.annotation.NonNull;
//import android.support.annotation.Nullable;
//import android.support.v4.app.ActivityCompat;
//import android.support.v7.app.AppCompatActivity;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.daasuu.gpuv.composer.FillMode;
import com.daasuu.gpuv.composer.GPUMp4Composer;

import com.daasuu.gpuv.egl.filter.GlFilterGroup;
import com.daasuu.gpuv.egl.filter.GlWatermarkFilter;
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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.NotNull;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.iceteck.silicompressorr.SiliCompressor;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static android.content.ContentValues.TAG;

public class NewPost extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {
    DatabaseReference mref2;
    FirebaseAuth mauth;
    EditText data_complaint;
    EditText contact;
    ImageView close, mic;
    String mname;
    private static final int SELECT_FILE1 = 1;
    String imageEncoded;
    String selectedPath1 = "NONE";
    TextView tv,captureVideo;
    ImageView imageView, shareItem;
    ProgressDialog progressDialog;
    double latitude,longitude;
    UUID uid;
    ImageView camera;
    TextView done;
    GoogleApiClient mGoogleApiClient;
    LocationRequest mLocationRequest;
    VideoView videoView;
    MediaController mediaController;
    String videoDownloadUri;
    private static final int CAMERA_REQUEST = 1888;
    private static final int CAMERA_REQUEST_CODE_VEDIO = 100;
    StorageReference videoRef;
    String filepath;
    private static final int REQUEST_CODE_SPEECH_INPUT = 25;
    Map<String,String> lang_map;
    Geocoder geocoder;
    private SpeechRecognizer speechRecognizer;
    AlertDialog speech_dialog;
    static  AlertDialog.Builder b ;
    static LayoutInflater l;
    String speechrecognizedText = "";
    EditText update_speech;
    TextView listen;
    TextView start_recording;
    boolean record_flag = false;
    String strName = "";
    ProgressDialog pd;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_post);
        uid= UUID.randomUUID();
        int SDK_INT = android.os.Build.VERSION.SDK_INT;
        if (SDK_INT > 8)
        {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);
            //your codes here

        }
        ActivityCompat.requestPermissions(NewPost.this, new String[]{android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);



        close = (ImageView) findViewById(R.id.close);
        camera=(ImageView)findViewById(R.id.camera);
        mic=(ImageView)findViewById(R.id.mic);
        videoView=(VideoView) findViewById(R.id.VideoView);
        captureVideo = (TextView)findViewById(R.id.captureVideo);
        imageView=(ImageView)findViewById(R.id.nimage) ;

        geocoder = new Geocoder(this, Locale.getDefault());
        b = new AlertDialog.Builder(this);
        l = getLayoutInflater();
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        ActionBar actionBar = getSupportActionBar();


        if(actionBar!=null) {
            TextView tv = new TextView(this);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("New Complaint");
            Typeface typeface = Typeface.createFromAsset(getAssets(), "fonts/title3.ttf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                // Speech recognition is ready to start
            }

            @Override
            public void onBeginningOfSpeech() {
                // Speech recognition has started
                Log.i("onBeginningOfSpeech", "onBeginningOfSpeech");
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                Log.i("onRmsChanged", String.valueOf(rmsdB));

            }

            @Override
            public void onBufferReceived(byte[] buffer) {

            }

            @Override
            public void onEndOfSpeech() {
                // Speech recognition has ended
                Log.i("onEndOfSpeech", "onEndOfSpeech");
            }

            @Override
            public void onError(int error) {
                // Handle speech recognition error

            }

            @Override
            public void onResults(Bundle results) {
                // Handle speech recognition results

                //start_recording.setText("Continue Recording");


                ArrayList<String> speechResults = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (speechResults != null && !speechResults.isEmpty()) {
                    listen.setVisibility(View.GONE);
                    speech_dialog.dismiss();
                    String recognizedText = speechResults.get(0);
                    //speechrecognizedText = recognizedText;
                    String curr_text = data_complaint.getText().toString();
                    String completetext = curr_text + " " +recognizedText;
                    data_complaint.setText(completetext.trim());// Update the TextView or EditText with recognized text
//                    if (record_flag){
//                        listen.setVisibility(View.VISIBLE);
//                        speechRecognizer.startListening(get_record_intent());
//                    }

                }
                else{
                    listen.setVisibility(View.VISIBLE);
                    speechRecognizer.startListening(get_record_intent());
                }


            }

            @Override
            public void onPartialResults(Bundle partialResults) {

                ArrayList<String> speechResults = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (speechResults != null && !speechResults.isEmpty()) {
                    String recognizedText = speechResults.get(0);
                    //speechrecognizedText = recognizedText;
//                    String curr_text = update_speech.getText().toString();
//                    String completetext = curr_text + " " +recognizedText;
                    update_speech.setText(recognizedText);// Update the TextView or EditText with recognized text
//                    if (record_flag){
//                        listen.setVisibility(View.VISIBLE);
//                        speechRecognizer.startListening(get_record_intent());
//                    }

                }

            }

            @Override
            public void onEvent(int eventType, Bundle params) {

            }

            // Implement other methods as per your requirements
        });
        String filePath;
        mauth= FirebaseAuth.getInstance();
        if (mGoogleApiClient == null) {
            mGoogleApiClient = new GoogleApiClient.Builder(NewPost.this)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .addApi(LocationServices.API)
                    .build();
        }
        if (!canGetLocation()) {
            //DO SOMETHING USEFUL HERE. ALL GPS PROVIDERS ARE CURRENTLY ENABLED
            showSettingsAlert();
        }
        camera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder b = new AlertDialog.Builder(NewPost.this);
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

        captureVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent takeVideoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
                if (takeVideoIntent.resolveActivity(getPackageManager()) != null) {
                    startActivityForResult(takeVideoIntent, CAMERA_REQUEST_CODE_VEDIO);
                }
            }
        });

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             onBackPressed();
                finish();
            }
        });
        mic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(strName)) {
                    display_language_selection();
                }
                else{
                    performSpeechReg();
                }
            }
        });


        if (mauth.getCurrentUser() != null) {
            DatabaseReference m = FirebaseDatabase.getInstance().getReference().child("Users").
                    child(mauth.getCurrentUser().getUid()).child("Name");
            m.keepSynced(true);

            m.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    mname = dataSnapshot.getValue(String.class);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
            createLocationRequest();
            data_complaint = (EditText) findViewById(R.id.data);
            contact = (EditText) findViewById(R.id.phoneNum);
            done = (TextView) findViewById(R.id.done);
            mref2 = FirebaseDatabase.getInstance().getReference().child("Pending").child(uid.toString());

            done.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Date currentDate = new Date();
                    SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH);
                    String mydate = outputFormat.format(currentDate);

                    DatabaseReference mref3 = FirebaseDatabase.getInstance().getReference().child("Users").child(mauth.getCurrentUser().getUid()).child("Complaints").child(uid.toString());
                    data(mydate,mref2);
                    data(mydate,mref3);
                }
            });

        }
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
    public boolean canGetLocation() {
        boolean result = true;
        LocationManager lm;
        boolean gpsEnabled = false;
        boolean networkEnabled = false;

        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // exceptions will be thrown if provider is not permitted.
        try {
            gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ex) {
        }

        try {
            networkEnabled = lm
                    .isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ex) {
        }

        return gpsEnabled && networkEnabled;
    }
    public void showSettingsAlert() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

        // Setting Dialog Title
        alertDialog.setTitle("Alert !!!");

        // Setting Dialog Message
        alertDialog.setMessage("Please turn on location to post a new complaint !!");

        // On pressing Settings button
        alertDialog.setPositiveButton(
                "Ok",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(
                                Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivity(intent);
                    }
                });

        alertDialog.show();
    }


    public void display_language_selection(){
        AlertDialog.Builder builderSingle = new AlertDialog.Builder(NewPost.this);
        builderSingle.setIcon(R.drawable.ic_language_black_24dp);

        lang_map =  new HashMap<String,String>();
//add items
        lang_map.put("English","en");
        lang_map.put("Hindi","Hi");
        lang_map.put("Telugu","te-IN");
        lang_map.put("Tamil","ta-IN");
        lang_map.put("Kannada","kn-IN");
        lang_map.put("Malayalam","ml-IN");

        builderSingle.setTitle("Select Language:-");

        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(NewPost.this, android.R.layout.simple_list_item_1);
        arrayAdapter.add("English");
        arrayAdapter.add("Hindi");
        arrayAdapter.add("Telugu");
        arrayAdapter.add("Tamil");
        arrayAdapter.add("Kannada");
        arrayAdapter.add("Malayalam");


        builderSingle.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builderSingle.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                strName = arrayAdapter.getItem(which);

                dialog.dismiss();
                performSpeechReg();
            }
        });
        builderSingle.show();




    }



    public void performSpeechReg(){
        final Intent intent
                = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                lang_map.get(strName).toString());
//                intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, "10000000000");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);



        try {

//                    startActivityForResult(intent, REQUEST_CODE_SPEECH_INPUT);
            //speechRecognizer.startListening(intent);
            View p = l.inflate(R.layout.record_audio, null);
            b.setView(p);
            update_speech = (EditText) p.findViewById(R.id.text);
            start_recording=(TextView)p.findViewById(R.id.start);
            TextView stop=(TextView)p.findViewById(R.id.stop);
            listen=(TextView)p.findViewById(R.id.listen);
            final TextView confirm=(TextView)p.findViewById(R.id.confirm);
            speech_dialog=b.create();
            listen.setVisibility(View.VISIBLE);
            speechRecognizer.startListening(intent);

            speech_dialog.show();
        }
        catch(ActivityNotFoundException e)
        {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,   Uri.parse("https://market.android.com/details?id=com.example.janamkosam"));
            startActivity(browserIntent);

        }
        catch (Exception e) {
            Toast.makeText(NewPost.this, " " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        speechRecognizer.destroy();
    }

    public Bitmap compress(Bitmap yourBitmap){
        //converted into webp into lowest quality
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        yourBitmap.compress(Bitmap.CompressFormat.WEBP,50,stream);//0=lowest, 100=highest quality
        byte[] byteArray = stream.toByteArray();


        //convert your byteArray into bitmap
        Bitmap finalbitmap = BitmapFactory.decodeByteArray(byteArray,0,byteArray.length);
        return finalbitmap;
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == SELECT_FILE1 && resultCode == RESULT_OK) {
            try {
                Uri selectedImageUri = data.getData();

                //selectedPath1 = getFilePathFromUri(selectedImageUri);

                Bitmap bitmap_1 = getBitmapFromUri(selectedImageUri);
//                bitmap_1 = compress(bitmap_1);
                ProgressDialog progressDialog_i = new ProgressDialog(NewPost.this);
                uploadImage(bitmap_1, progressDialog_i);

            }
            catch (Exception e){
                Toast.makeText(this, "Error reading file !!!", Toast.LENGTH_SHORT).show();
            }


        }
        else if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {
            Bitmap mphoto = (Bitmap) data.getExtras().get("data");
//            mphoto = compress(mphoto);
            storeImage(mphoto);
            ProgressDialog progressDialog_i = new ProgressDialog(NewPost.this);
            uploadImage(mphoto,progressDialog_i);

        }
        else if(requestCode ==CAMERA_REQUEST_CODE_VEDIO && resultCode == RESULT_OK){
            Uri videoUri = data.getData();
//            path = Utils.getRealPathFromURI(videoUri, this);



            try {
                ProgressDialog progressDialog_c = new ProgressDialog(NewPost.this);
                compressVideo(videoUri,progressDialog_c);
            } catch (IOException e) {
                e.printStackTrace();
            }


        }

        else if (requestCode == REQUEST_CODE_SPEECH_INPUT) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> result = data.getStringArrayListExtra(
                        RecognizerIntent.EXTRA_RESULTS);
                data_complaint.setText(
                        Objects.requireNonNull(result).get(0));
            }
        }
    }

    private void uploadVideo(Uri videoUri) {

        if(videoUri != null){
            UploadTask uploadTask = videoRef.putFile(videoUri);
            uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                    while (!uriTask.isSuccessful()) ;
                    videoDownloadUri = uriTask.getResult().toString();
                }
            });
        }else {
            Toast.makeText(getApplicationContext(), "upload failed!", Toast.LENGTH_SHORT).show();
        }

    }
//    public String getPath(Uri uri) {
//        String[] projection = { MediaStore.Images.Media.DATA };
//        Cursor cursor = managedQuery(uri, projection, null, null, null);
//        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
//        cursor.moveToFirst();
//        return cursor.getString(column_index);
//    }
//    public String getFilePathFromUri(Uri uri) {
//        String filePath = null;
//
//        if (uri.getScheme().equals("file")) {
//            // If the URI is a file URI (e.g., file://...), simply get the path
//            filePath = uri.getPath();
//        } else if (uri.getScheme().equals("content")) {
//            // If the URI is a content URI (e.g., content://...), use ContentResolver
//            ContentResolver contentResolver = getContentResolver();
//            String[] projection = {MediaStore.Images.Media.DATA};
//
//            // Query the content resolver to get the file path
//            Cursor cursor = contentResolver.query(uri, projection, null, null, null);
//            if (cursor != null && cursor.moveToFirst()) {
//                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
//                Log.i("columnIndex::", String.valueOf(columnIndex));
//                filePath = cursor.getString(columnIndex);
//                Log.i("filePath::", filePath);
//                cursor.close();
//            }
//        }
//
//        return filePath;
//    }

    // Java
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
    public Bitmap encodeBitmapAndSaveToFirebase(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 30, baos);
        imageEncoded = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
        return bitmap;


    }
    private void uploadImage(Bitmap image_bitmap, ProgressDialog progressDialog_c) {
        try {

            progressDialog_c.setMessage("Uploading Image, Please wait !!!");
            progressDialog_c.setCancelable(false);
            progressDialog_c.show();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            image_bitmap.compress(Bitmap.CompressFormat.JPEG, 30, bytes);
            String path = MediaStore.Images.Media.insertImage(getContentResolver(), image_bitmap, "Title", null);
            Uri image_uri =  Uri.parse(path);

            StorageReference storageRef1 = FirebaseStorage.getInstance().getReference();
            String uuid = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
            String filename = "file_" + uuid + ".jpg";
            StorageReference ref = storageRef1.child( "/images/" + uid + "/" + filename);

            //uploads the image
            ref.putFile(image_uri).addOnSuccessListener( new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    ref.getDownloadUrl().addOnSuccessListener( new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            final Uri downloadUrl = uri;

                            imageEncoded = downloadUrl.toString();
                            imageView.setImageBitmap(image_bitmap);
                            imageView.setVisibility(View.VISIBLE);
                            progressDialog_c.dismiss();

                        }
                    } ).addOnFailureListener( new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception exception) {
                            progressDialog_c.dismiss();
                        }
                    } );


                }
            } );
        }catch (Exception e){
            progressDialog_c.dismiss();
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
    void data(String mydate, DatabaseReference mref2){

        if (!TextUtils.isEmpty(data_complaint.getText()) && !TextUtils.isEmpty(contact.getText()) ) {
            String address = "";
            mref2.child("post1").setValue(data_complaint.getText().toString());
            Calendar calendar = Calendar.getInstance();
            long timestamp = calendar.getTimeInMillis();
            mref2.child("timestamp").setValue(timestamp);

            mref2.child("time").setValue(mydate);
            if (!TextUtils.isEmpty(imageEncoded) ) {
                mref2.child("imageUrl").setValue(imageEncoded);
            }
            else if (!TextUtils.isEmpty(filepath)){
                mref2.child("videoUrl").setValue(filepath);
            }
            mref2.child("name").setValue(mname);
//            Long tsLong = System.currentTimeMillis()/1000;
//            mref2.child("inverted_timestamp").setValue(-tsLong);
            address = getAddress(latitude,longitude);
            if (!TextUtils.isEmpty(address)){
                mref2.child("Location").setValue(address);
            }
            else{
                mref2.child("Location").setValue("N.A");
            }
            //mref2.child("Location").setValue("https://www.google.com/maps/?q="+latitude+","+longitude);
            mref2.child("uid").setValue(mauth.getCurrentUser().getUid().toString());
            mref2.child("phone").setValue(contact.getText().toString());
            mref2.child("Approval Status").setValue("Pending");
            CustomToast customToast = new CustomToast();
            String submitted_text = "Complaint successfully submitted, please wait for the Admin Approval";
            customToast.Show_Toast(getApplicationContext(),findViewById (android.R.id.content).getRootView (),submitted_text);
            onBackPressed();
        }
        else{
            Toast.makeText(this, "Please fill all the details !!!", Toast.LENGTH_SHORT).show();
        }

    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        if (ActivityCompat.checkSelfPermission(NewPost.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(NewPost.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
    public void onConnectionFailed(@NotNull ConnectionResult connectionResult) {

    }

    @Override
    public void onLocationChanged(Location location) {
        latitude=location.getLatitude();
        longitude=location.getLongitude();

    }

    public Intent get_record_intent(){
        final Intent intent
                = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                lang_map.get(strName).toString());
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        return intent;
    }

    public Bitmap getResizedBitmap(Bitmap image, int bitmapWidth, int bitmapHeight) {
        return Bitmap.createScaledBitmap(image, bitmapWidth, bitmapHeight, true);
    }

    public void compressVideo(Uri videouri, ProgressDialog progressDialog_c) throws IOException {
//        if (Build.VERSION.SDK_INT >= 30){
//            if (!Environment.isExternalStorageManager()){
//                Intent getpermission = new Intent();
//                getpermission.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
//                startActivity(getpermission);
//            }
//        }



        FileInputStream fis = (FileInputStream) getContentResolver().openInputStream(videouri);
        File temp= new File(NewPost.this.getCacheDir(),"/video.mp4");
        File temp_res= new File(NewPost.this.getCacheDir(),"/video_comp.mp4");
        String detPath = temp_res.getPath();

        FileOutputStream fos = new FileOutputStream(temp);
        byte[] buf = new byte[1024];
        int len;
        while ((len = fis.read(buf)) > 0) {
            fos.write(buf, 0, len);

        }

        fos.flush();
        fos.getFD().sync();
        fos.close();
        String srcMp4Path = temp.getPath();

//        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
//        retriever.setDataSource(srcMp4Path);
//        int width = Integer.valueOf(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
//        int height = Integer.valueOf(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));

        int new_width = 400;
        int new_height = 500;
//        retriever.release();
        Bitmap logo = BitmapFactory.decodeResource(getApplicationContext().getResources(),
                R.drawable.logo_wbg);

        int width_logo = (int)(new_width*0.2);
        int height_logo = (int)(new_height*0.3);

        logo = getResizedBitmap(logo,width_logo ,height_logo );
        progressDialog_c.setMessage("Loading Video, Please wait !!!");
        progressDialog_c.setCancelable(false);
        progressDialog_c.show();
        new GPUMp4Composer(srcMp4Path, detPath)
                .fillMode(FillMode.PRESERVE_ASPECT_CROP )
                .size(new_width,  new_height)
                .filter(new GlFilterGroup(new GlWatermarkFilter(logo)))
                .listener(new GPUMp4Composer.Listener() {
                    @Override
                    public void onProgress(double progress) {
                        Log.d(TAG, "onProgress = " + progress);
                    }

                    @Override
                    public void onCompleted() {
                        String final_path = detPath;
                        Log.d(TAG, "onCompleted()");
                        //Log.d(TAG, "onCompleted()");
                        Uri finalvideouri = Uri.fromFile(new File(final_path));
                        try {
                            final_path = SiliCompressor.with(NewPost.this)
                                    .compressVideo(finalvideouri, final_path);
                        } catch (URISyntaxException e) {
                            e.printStackTrace();
                        }
                        String final_path1 = final_path;
                        runOnUiThread(() -> {


                            Uri finalvideouri_1 = Uri.fromFile(new File(final_path1));
                            videoView.setVideoURI(finalvideouri_1);
                            videoView.setVisibility(View.VISIBLE);
                            mediaController = new MediaController(NewPost.this);

                            // sets the anchor view
                            // anchor view for the videoView
                            mediaController.setAnchorView(videoView);

                            // sets the media player to the videoView
                            mediaController.setMediaPlayer(videoView);

                            // sets the media controller to the videoView
                            videoView.setMediaController(mediaController);

                            // starts the video
                            videoView.start();
                            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
                            String uuid = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
                            String filename = "file_" + uuid + ".mp4";
                            filepath = "/videos/" + uid + "/" + filename;
                            videoRef = storageRef.child(filepath);

                            uploadVideo(finalvideouri);
                            progressDialog_c.dismiss();

                        });
                    }

                    @Override
                    public void onCanceled() {
                        Log.d(TAG, "onCanceled");
                        runOnUiThread(() -> {

                            progressDialog_c.dismiss();
                        });

                    }

                    @Override
                    public void onFailed(Exception exception) {
                        Log.e(TAG, "onFailed()", exception);
                        runOnUiThread(() -> {

                            progressDialog_c.dismiss();
                        });
                    }
                })
                .start();
//        new Mp4Composer(srcMp4Path, detPath)
//
//                .filter(new GlWatermarkFilter(logo))
//                .listener(new Mp4Composer.Listener() {
//                    @Override
//                    public void onProgress(double progress) {
//                        Log.d(TAG, "onProgress = " + progress);
//                    }
//
//                    @Override
//                    public void onCurrentWrittenVideoTime(long timeUs) {
//
//                    }
//
//                    @Override
//                    public void onCompleted() {
//                        Log.d(TAG, "onCompleted()");
//                        Uri finalvideouri = Uri.fromFile(new File(detPath));
//
//                        videoView.setVideoURI(finalvideouri);
//                        videoView.setVisibility(View.VISIBLE);
//                        mediaController = new MediaController(NewPost.this);
//
//                        // sets the anchor view
//                        // anchor view for the videoView
//                        mediaController.setAnchorView(videoView);
//
//                        // sets the media player to the videoView
//                        mediaController.setMediaPlayer(videoView);
//
//                        // sets the media controller to the videoView
//                        videoView.setMediaController(mediaController);
//
//                        // starts the video
//                        videoView.start();
//                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
//                        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
//                        String uuid = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
//                        String filename = "file_"+uuid+".mp4";
//                        filepath = "/videos/" + uid+ "/" + filename;
//                        videoRef = storageRef.child(filepath);
//
//                        uploadVideo(finalvideouri);
//                    }
//
//                    @Override
//                    public void onCanceled() {
//                        Log.d(TAG, "onCanceled");
//                    }
//
//                    @Override
//                    public void onFailed(Exception exception) {
//                        Log.e(TAG, "onFailed()");
//                        exception.printStackTrace();
//                    }
//                })
//                .start();

    }
}
