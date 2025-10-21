package com.userapp.janamkosam;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.StrictMode;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import com.userapp.janamkosam.Ad;
import com.userapp.janamkosam.AdAdapter;
import com.userapp.janamkosam.UnifiedFeedAdapter;


public class NewsFeed extends Fragment {

    public NewsFeed() {
        // Required empty public constructor
    }

    View view;
    RecyclerView recyclerView;
    UnifiedFeedAdapter unifiedAdapter;
    SwipeRefreshLayout swiper;
    List<Ad> adsList;
    List<NewsItem> allNewsItems;

    static Context mc;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        view = inflater.inflate(R.layout.fragment_news_feed, container, false);

        int SDK_INT = android.os.Build.VERSION.SDK_INT;
        if (SDK_INT > 8)
        {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);
            //your codes here

        }
        recyclerView = view.findViewById(R.id.news_list);
        swiper = (SwipeRefreshLayout) view.findViewById(R.id.swipe);
//        Activity activity = getActivity();
//        if (activity != null) {
//            activity.setTitle("Janam Kosam");
//        }
        mc = getActivity();
        ActionBar actionBar = ((AppCompatActivity) mc).getSupportActionBar();
        if(actionBar!=null) {
            TextView tv = new TextView(mc);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.MATCH_PARENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("జనంకోసం");
            Typeface typeface = Typeface.createFromAsset(mc.getAssets(), "fonts/telugu.otf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);

        }


        // Initialize lists
        adsList = new ArrayList<>();
        allNewsItems = new ArrayList<>();
        
        // Fetch ads from Firebase
        fetchAdsFromFirebase();
        
        // Fetch news from janamkosam_feed Firebase
        fetchNewsFromFirebase();

        // Set up swipe refresh listener
        swiper.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                // Refresh both ads and news
                fetchAdsFromFirebase();
                fetchNewsFromFirebase();
                swiper.setRefreshing(false);
            }
        });

        return view;
    }

    private void fetchNewsFromFirebase() {
        DatabaseReference newsReference = FirebaseDatabase.getInstance().getReference("janamkosam_feed");
        newsReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                allNewsItems.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    NewsItem newsItem = snapshot.getValue(NewsItem.class);
                    if (newsItem != null) {
                        newsItem.setKey(snapshot.getKey());
                        allNewsItems.add(newsItem);
                    }
                }
                
                // Sort news items by time (latest first)
                Collections.sort(allNewsItems, new Comparator<NewsItem>() {
                    @Override
                    public int compare(NewsItem lhs, NewsItem rhs) {
                        return Long.compare(convertTime(rhs.getTime()), convertTime(lhs.getTime()));
                    }
                });
                
                // Create or refresh unified adapter
                if (unifiedAdapter == null) {
                    unifiedAdapter = new UnifiedFeedAdapter(getActivity(), allNewsItems, adsList);
                    recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
                    recyclerView.setAdapter(unifiedAdapter);
                } else {
                    unifiedAdapter.refreshFeed(allNewsItems, adsList);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("NewsFeed", "Error fetching news: " + databaseError.getMessage());
            }
        });
    }

    private static Date currentDate() {
        Calendar calendar = Calendar.getInstance();
        return calendar.getTime();
    }
    
    public static long convertTime(String timeStrings)  {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z");

        Date date = null;
        try {
            date = sdf.parse(timeStrings);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // Convert Date to Timestamp
        long timestamp = date.getTime();

        return timestamp;
    }
    
    public static String getTimeAgo(Date date) throws ParseException {
        long SECOND_MILLIS = 1000;
        long MINUTE_MILLIS = 60 * SECOND_MILLIS;
        long HOUR_MILLIS = 60 * MINUTE_MILLIS;
        long DAY_MILLIS = 24 * HOUR_MILLIS;
        long time = date.getTime();
        if (time < 1000000000000L) {
            time *= 1000;
        }

        long now = currentDate().getTime();
        if (time > now || time <= 0) {
            return "in the future";
        }

        long diff = now - time;
        if (diff < MINUTE_MILLIS) {
            return "moments ago";
        } else if (diff < 2 * MINUTE_MILLIS) {
            return "a minute ago";
        } else if (diff < 60 * MINUTE_MILLIS) {
            return diff / MINUTE_MILLIS + " minutes ago";
        } else if (diff < 2 * HOUR_MILLIS) {
            return "an hour ago";
        } else if (diff < 24 * HOUR_MILLIS) {
            return diff / HOUR_MILLIS + " hours ago";
        } else if (diff < 48 * HOUR_MILLIS) {
            return "yesterday";
        } else {
            return diff / DAY_MILLIS + " days ago";
        }
    }
    
    private void fetchAdsFromFirebase() {
        DatabaseReference adsReference = FirebaseDatabase.getInstance().getReference("Ads");
        adsReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                adsList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Ad ad = snapshot.getValue(Ad.class);
                    if (ad != null) {
                        ad.setKey(snapshot.getKey());
                        // Ensure timestamp is set (Firebase might return it as Long)
                        if (ad.getTimestamp() == 0) {
                            // Try to get timestamp from snapshot if not set in model
                            Object timestampObj = snapshot.child("timestamp").getValue();
                            Log.d("NewsFeed", "Raw timestamp from Firebase: " + timestampObj + " (type: " + (timestampObj != null ? timestampObj.getClass().getSimpleName() : "null") + ")");
                            
                            if (timestampObj instanceof Long) {
                                ad.setTimestamp((Long) timestampObj);
                                Log.d("NewsFeed", "Set timestamp as Long: " + ad.getTimestamp());
                            } else if (timestampObj instanceof String) {
                                try {
                                    long timestamp = Long.parseLong((String) timestampObj);
                                    ad.setTimestamp(timestamp);
                                    Log.d("NewsFeed", "Converted String timestamp to long: " + ad.getTimestamp());
                                } catch (NumberFormatException e) {
                                    Log.e("NewsFeed", "Failed to parse timestamp string: " + timestampObj, e);
                                }
                            } else if (timestampObj instanceof Integer) {
                                ad.setTimestamp(((Integer) timestampObj).longValue());
                                Log.d("NewsFeed", "Set timestamp as Integer converted to long: " + ad.getTimestamp());
                            }
                        }
                        adsList.add(ad);
                    }
                }
                
                // If we have ads and the unified adapter is already set up, refresh it
                if (unifiedAdapter != null && !adsList.isEmpty()) {
                    unifiedAdapter.refreshFeed(allNewsItems, adsList);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("NewsFeed", "Error fetching ads: " + databaseError.getMessage());
            }
        });
    }
}

