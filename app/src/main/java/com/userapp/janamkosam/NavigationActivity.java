package com.userapp.janamkosam;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
//import android.support.design.widget.TabLayout;
//import android.support.v4.app.ActivityCompat;
//import android.support.v4.view.ViewPager;
//import android.support.v7.app.AppCompatActivity;
import android.os.Environment;
import android.provider.Settings;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.TypefaceSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import com.facebook.FacebookSdk;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;

import bolts.AppLinks;
//import com.google.firebase.messaging.FirebaseMessaging;


public class NavigationActivity extends AppCompatActivity
        {
            FirebaseAuth firebaseAuth;
            TabLayout tabLayout;
            ViewPager viewPager;
            ActionBar actionBar;
            BottomNavigationView bottomNavigationView;
            FloatingActionButton floatingActionButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        ActivityCompat.requestPermissions(NavigationActivity.this, new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                android.Manifest.permission.CALL_PHONE, android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS}, 1);

        FirebaseMessaging.getInstance().subscribeToTopic("news")
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        String msg = "Subscribed";
                        if (!task.isSuccessful()) {
                            msg = "Subscribe failed";
                        }
//                        Log.d(TAG, msg);
//                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                });

        // ATTENTION: This was auto-generated to handle app links.

        Intent appLinkIntent = getIntent();
        try {

            String news_id = appLinkIntent.getStringExtra("notification_news_id");

            if (news_id!=null) {
//                Toast.makeText(this, news_id, Toast.LENGTH_SHORT).show();
                Intent i = new Intent(getApplicationContext(), news_data.class);
                i.putExtra("news_id", news_id);
                startActivity(i);
            }
        }catch (Exception e){

        }
        String appLinkAction = appLinkIntent.getAction();
        Uri appLinkData = appLinkIntent.getData();
        FacebookSdk.sdkInitialize(this);
        Uri targetUrl =
                AppLinks.getTargetUrlFromInboundIntent(this, getIntent());
        if (targetUrl != null) {
            String news_id = targetUrl.getQueryParameter("q");
            Intent i = new Intent(getApplicationContext(), news_data.class);
            i.putExtra("news_id",news_id);
            startActivity(i);

        }

        else if (appLinkAction!=null) {
            Log.i("appLinkData", appLinkData.toString());
            String app_link_text = appLinkData.toString();
            String[] separated = app_link_text.split("q=");
            String news_id = separated[1];
            Intent i = new Intent(getApplicationContext(), news_data.class);
            i.putExtra("news_id",news_id);
            startActivity(i);
        }
        if (firebaseAuth.getCurrentUser() == null) {

            Intent i = new Intent(NavigationActivity.this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        }
//        else if{
//
//        }
        else {
//            if (Build.VERSION.SDK_INT >= 30){
//                if (!Environment.isExternalStorageManager()){
//                    Intent getpermission = new Intent();
//                    getpermission.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
//                    startActivity(getpermission);
//                }
//            }
            setContentView(R.layout.activity_navigation);
            actionBar= getSupportActionBar();
            if(actionBar!=null) {
                TextView tv = new TextView(getApplicationContext());
                RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                        ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                        ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

                tv.setLayoutParams(lp);
                tv.setText("జనంకోసం");
                Typeface typeface = Typeface.createFromAsset(getApplication().getAssets(), "fonts/telugu.otf");
                tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
                tv.setTextColor(getResources().getColor(R.color.titleColor));
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

                actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
                actionBar.setCustomView(tv);

                actionBar.setElevation(0);
            }
            bottomNavigationView = findViewById(R.id.bottom_navigation);
            floatingActionButton = findViewById(R.id.newComp);
            bottomNavigationView.setOnNavigationItemSelectedListener(navigationItemSelectedListener);
            floatingActionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(NavigationActivity.this, NewPost.class);
                    startActivity(i);
                }
            });
            loadFragment(new NewsFeed());
        }

    }


            private BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                    Fragment fragment;
                    switch (item.getItemId()){
                        case R.id.news:
                            fragment = new NewsFeed();

                            loadFragment(fragment);
                            return true;
                        case R.id.comp:
                            fragment = new ActiveComplaints();

                            loadFragment(fragment);
                            return true;
                        case R.id.yourcom:
                            fragment = new ViewStatus();

                            loadFragment(fragment);
                            return true;
                        case R.id.profile:
                            fragment = new Profile();

                            loadFragment(fragment);
                            return true;

//                        case R.id.about:
//                            fragment = new about_us();
//
//                            loadFragment(fragment);
//                            return true;

                    }
                    return false;
                };
            };

            private void loadFragment(Fragment fragment){


                if(!isFinishing()) {
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.container, fragment);
                    fragmentTransaction.commitAllowingStateLoss();
                }
            }

            @Override
            public boolean onOptionsItemSelected(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.logout_m) {
                    logout();
                    return true;
                }
                else if(id == R.id.newcomp_m){
                    Intent intent = new Intent(NavigationActivity.this, NewPost.class);
                    //intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                }
                return super.onOptionsItemSelected(item);
            }
            @Override
            public boolean onCreateOptionsMenu(Menu menu) {
                MenuInflater inflater = getMenuInflater();
                inflater.inflate(R.menu.menu, menu);
                MenuItem mColorFullMenuBtn = menu.findItem(R.id.logout_m); // extract the menu item here
                MenuItem mColorFullMenuBtn2 = menu.findItem(R.id.newcomp_m);
                String title = mColorFullMenuBtn.getTitle().toString();
                TypefaceSpan face = new TypefaceSpan("sans-serif");
                if (title != null) {
                    SpannableString s = new SpannableString(title);
                    s.setSpan(face, 0, title.length(), 0);
                    s.setSpan(new ForegroundColorSpan(Color.parseColor("#000000")), 0, s.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE); // provide whatever color you want here.
                    s.setSpan(new RelativeSizeSpan(0.4f), 0, s.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    mColorFullMenuBtn.setTitle(s);
                }
                String title2 = mColorFullMenuBtn2.getTitle().toString();
                if (title2 != null) {
                    SpannableString s = new SpannableString(title2);
                    s.setSpan(face, 0, title2.length(), 0);
                    s.setSpan(new ForegroundColorSpan(Color.parseColor("#000000")), 0, s.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE); // provide whatever color you want here.
                    s.setSpan(new RelativeSizeSpan(0.4f), 0, s.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    mColorFullMenuBtn2.setTitle(s);
                }
                return super.onCreateOptionsMenu(menu);
            }

            private void logout() {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(NavigationActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }


        }
