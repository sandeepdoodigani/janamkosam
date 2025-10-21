package com.userapp.janamkosam;

import android.util.Log;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdTimeUtils {
    
    private static final String TAG = "AdTimeUtils";
    
    /**
     * Converts an ad timestamp to "time ago" format (e.g., "2 hours ago", "1 day ago")
     * Uses simple and direct timestamp calculation
     */
    public static String getAdTimeAgo(long timestamp) {
        if (timestamp <= 0) {
            return "just now";
        }
        
        // Debug logging
        Log.d(TAG, "Ad Raw timestamp: " + timestamp);
        
        long currentTime = System.currentTimeMillis();
        long adTime = timestamp;
        long timeDifference = currentTime - adTime;
        
        Log.d(TAG, "Current time: " + currentTime);
        Log.d(TAG, "Ad time: " + adTime);
        Log.d(TAG, "Time difference: " + timeDifference);
        
        // Handle future timestamps
        if (timeDifference < 0) {
            Log.w(TAG, "Ad timestamp appears to be in the future, showing 'just now'");
            return "just now";
        }
        
        long hours = timeDifference / (1000 * 60 * 60);
        long days = hours / 24;
        
        String timeAgo;
        if (days > 0) {
            timeAgo =  days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            timeAgo =  hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else {
            long minutes = timeDifference / (1000 * 60);
            if (minutes > 0) {
                timeAgo =  minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
            } else {
                timeAgo = "just now";
            }
        }
        
        Log.d(TAG, "Ad calculated time ago: " + timeAgo);
        return timeAgo;
    }
    

    
    /**
     * Converts ad timestamp to readable date string
     */
    public static String getAdReadableDate(long timestamp) {
        if (timestamp <= 0) {
            return "Unknown date";
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.ENGLISH);
            return sdf.format(new Date(timestamp));
        } catch (Exception e) {
            Log.e(TAG, "Error formatting ad readable date", e);
            return "Invalid date";
        }
    }
    
    /**
     * Checks if ad timestamp is recent (within specified hours)
     */
    public static boolean isAdRecent(long timestamp, int hours) {
        if (timestamp <= 0) {
            return false;
        }
        
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - timestamp;
        
        return timeDiff >= 0 && timeDiff <= (hours * 60 * 60 * 1000);
    }
}
