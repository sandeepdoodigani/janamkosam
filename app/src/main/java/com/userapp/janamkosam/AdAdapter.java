package com.userapp.janamkosam;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

public class AdAdapter extends RecyclerView.Adapter<AdAdapter.AdViewHolder> {
    private List<Ad> adList;
    private Context context;

    public AdAdapter(List<Ad> adList, Context context) {
        this.adList = adList;
        this.context = context;
    }

    @Override
    public AdViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.ad_card, parent, false);
        return new AdViewHolder(view);
    }

    @Override
    public void onBindViewHolder(AdViewHolder holder, int position) {
        Ad ad = adList.get(position);
        holder.bind(ad);
    }

    @Override
    public int getItemCount() {
        return adList.size();
    }

    public class AdViewHolder extends RecyclerView.ViewHolder {
        private ImageView adImage;
        private TextView adDescription;
        private TextView adTimestamp;
        private ImageView phoneIcon;

        public AdViewHolder(View itemView) {
            super(itemView);
            adImage = itemView.findViewById(R.id.adImage);
            adDescription = itemView.findViewById(R.id.adDescription);
            adTimestamp = itemView.findViewById(R.id.adTimestamp);
            phoneIcon = itemView.findViewById(R.id.phoneIcon);
        }

        public void bind(Ad ad) {
            // Set description
            if (ad.getDescription() != null && !ad.getDescription().isEmpty()) {
                adDescription.setText(ad.getDescription());
                adDescription.setVisibility(View.VISIBLE);
            } else {
                adDescription.setVisibility(View.GONE);
            }

            // Set timestamp
            if (ad.getTimestamp() > 0) {
                String timeAgo = AdTimeUtils.getAdTimeAgo(ad.getTimestamp());
                Log.d("AdAdapter", "Time ago: " + timeAgo);
                adTimestamp.setText(timeAgo);
                adTimestamp.setVisibility(View.VISIBLE);
            } else {
                adTimestamp.setVisibility(View.GONE);
            }

            // Load ad image with error handling
            if (ad.getImage_url() != null && !ad.getImage_url().isEmpty()) {
                Picasso.with(context)
                        .load(ad.getImage_url())
                        .error(android.R.drawable.ic_menu_gallery) // Fallback image on error
                        .placeholder(android.R.drawable.ic_menu_gallery) // Placeholder while loading
                        .into(adImage, new com.squareup.picasso.Callback() {
                            @Override
                            public void onSuccess() {
                                // Image loaded successfully
                            }

                            @Override
                            public void onError() {
                                // Set default image on error
                                adImage.setImageResource(android.R.drawable.ic_menu_gallery);
                                Log.w("AdAdapter", "Failed to load ad image: " + ad.getImage_url());
                            }
                        });
            } else {
                // Set default image if no URL provided
                adImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Handle phone icon click
            if (ad.getPhone_number() != null && !ad.getPhone_number().isEmpty()) {
                phoneIcon.setVisibility(View.VISIBLE);
                phoneIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        try {
                            makePhoneCall(ad.getPhone_number());
                        } catch (Exception e) {
                            Log.e("AdAdapter", "Error making phone call", e);
                            showErrorMessage("Unable to make phone call. Please try again.");
                        }
                    }
                });
            } else {
                // Hide phone icon if no phone number available
                phoneIcon.setVisibility(View.GONE);
            }

            // Handle ad click with comprehensive exception handling
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        handleAdClick(ad);
                    } catch (Exception e) {
                        Log.e("AdAdapter", "Error handling ad click", e);
                        showErrorMessage("Something went wrong. Please try again.");
                    }
                }
            });
        }

        private void handleAdClick(Ad ad) {
            try {
                // Check if ad has a valid link
                if (ad.getAd_link() != null && !ad.getAd_link().isEmpty()) {
                    openAdLink(ad.getAd_link());
                } else if (ad.getPhone_number() != null && !ad.getPhone_number().isEmpty()) {
                    // Fallback to phone call if no link
                    makePhoneCall(ad.getPhone_number());
                } else {
                    // No action available
                    showErrorMessage("No action available for this ad.");
                }
            } catch (Exception e) {
                Log.e("AdAdapter", "Error in handleAdClick", e);
                showErrorMessage("Unable to process ad action. Please try again.");
            }
        }

        private void openAdLink(String adLink) {
            try {
                // Validate URL format
                if (!android.util.Patterns.WEB_URL.matcher(adLink).matches()) {
                    throw new IllegalArgumentException("Invalid URL format: " + adLink);
                }

                // Create intent to open browser
                Intent intent = new Intent(Intent.ACTION_VIEW);
                Uri uri = Uri.parse(adLink);
                intent.setData(uri);
                
                // Add flags for better user experience
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                
                // Check if there's an app to handle this intent
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    Toast.makeText(context, "Opening link...", Toast.LENGTH_SHORT).show();
                } else {
                    throw new android.content.ActivityNotFoundException("No app found to handle this link");
                }
                
            } catch (android.content.ActivityNotFoundException e) {
                Log.w("AdAdapter", "No app to handle link: " + adLink, e);
                showErrorMessage("No browser app found to open this link.");
            } catch (IllegalArgumentException e) {
                Log.w("AdAdapter", "Invalid URL: " + adLink, e);
                showErrorMessage("Invalid link format. Please contact support.");
            } catch (Exception e) {
                Log.e("AdAdapter", "Unexpected error opening link: " + adLink, e);
                showErrorMessage("Something went wrong. Please try again.");
            }
        }

        private void makePhoneCall(String phoneNumber) {
            try {
                // Validate phone number format
                if (!android.util.Patterns.PHONE.matcher(phoneNumber).matches()) {
                    throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber);
                }

                // Create intent to dial phone number
                Intent intent = new Intent(Intent.ACTION_DIAL);
                Uri uri = Uri.parse("tel:" + phoneNumber);
                intent.setData(uri);
                
                // Check if there's an app to handle this intent
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    Toast.makeText(context, "Opening dialer...", Toast.LENGTH_SHORT).show();
                } else {
                    throw new android.content.ActivityNotFoundException("No app found to handle phone calls");
                }
                
            } catch (android.content.ActivityNotFoundException e) {
                Log.w("AdAdapter", "No app to handle phone call", e);
                showErrorMessage("No phone app found to make calls.");
            } catch (IllegalArgumentException e) {
                Log.w("AdAdapter", "Invalid phone number: " + phoneNumber, e);
                showErrorMessage("Invalid phone number format.");
            } catch (Exception e) {
                Log.e("AdAdapter", "Unexpected error making phone call", e);
                showErrorMessage("Unable to make phone call. Please try again.");
            }
        }

        private void showErrorMessage(String message) {
            try {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Log.e("AdAdapter", "Error showing error message", e);
                // Fallback to system toast if custom toast fails
                try {
                    Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_LONG).show();
                } catch (Exception fallbackException) {
                    Log.e("AdAdapter", "Fallback toast also failed", fallbackException);
                }
            }
        }

        private String getTimeAgo(long timestamp) {
            // Debug logging to see what timestamp we're receiving
            android.util.Log.d("AdAdapter", "Raw timestamp: " + timestamp);
            
            long currentTime = System.currentTimeMillis();
            android.util.Log.d("AdAdapter", "Current time: " + currentTime);
            
            // Check if timestamp is in seconds instead of milliseconds
            long adjustedTimestamp = timestamp;
            if (timestamp < 1000000000000L) {
                // If timestamp is in seconds, convert to milliseconds
                adjustedTimestamp = timestamp * 1000;
                android.util.Log.d("AdAdapter", "Converted timestamp to milliseconds: " + adjustedTimestamp);
            }
            
            // Check if timestamp is in a different epoch (like microseconds or nanoseconds)
            if (timestamp > 1000000000000000L) {
                // If timestamp is in microseconds, convert to milliseconds
                adjustedTimestamp = timestamp / 1000;
                android.util.Log.d("AdAdapter", "Converted timestamp from microseconds to milliseconds: " + adjustedTimestamp);
            }
            
            long timeDiff = currentTime - adjustedTimestamp;
            android.util.Log.d("AdAdapter", "Time difference: " + timeDiff);
            
            // Handle future timestamps - this suggests the timestamp might be in a different format
            if (timeDiff < 0) {
                // Try to convert from a different epoch or format
                android.util.Log.w("AdAdapter", "Timestamp appears to be in the future, trying alternative conversion");
                
                // Check if it's a Unix timestamp in a different epoch
                // Some systems use different reference dates
                long alternativeTimestamp = timestamp;
                
                // Try dividing by 1000 if it's too large
                if (timestamp > 1000000000000000L) {
                    alternativeTimestamp = timestamp / 1000;
                    android.util.Log.d("AdAdapter", "Trying alternative timestamp: " + alternativeTimestamp);
                }
                
                // Try subtracting a large offset if it's a different epoch
                if (alternativeTimestamp > 1000000000000L) {
                    alternativeTimestamp = alternativeTimestamp - 1000000000000L;
                    android.util.Log.d("AdAdapter", "Trying offset timestamp: " + alternativeTimestamp);
                }
                
                timeDiff = currentTime - alternativeTimestamp;
                if (timeDiff > 0) {
                    android.util.Log.d("AdAdapter", "Alternative conversion successful, time difference: " + timeDiff);
                    adjustedTimestamp = alternativeTimestamp;
                } else {
                    // If still in future, just show "Just now"
                    return "Just now";
                }
            }
            
            long seconds = timeDiff / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;
            
            android.util.Log.d("AdAdapter", "Final calculated: " + days + " days, " + hours + " hours, " + minutes + " minutes");
            
            // Also log the actual dates for debugging
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ENGLISH);
                String timestampDate = sdf.format(new java.util.Date(adjustedTimestamp));
                String currentDate = sdf.format(new java.util.Date(currentTime));
                android.util.Log.d("AdAdapter", "Timestamp date: " + timestampDate + ", Current date: " + currentDate);
            } catch (Exception e) {
                android.util.Log.e("AdAdapter", "Error formatting dates", e);
            }
            
            if (days > 0) {
                return days + " day" + (days > 1 ? "s" : "") + " ago";
            } else if (hours > 0) {
                return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else if (minutes > 0) {
                return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
            } else if (seconds > 0) {
                return seconds + " second" + (seconds > 1 ? "s" : "") + " ago";
            } else {
                return "Just now";
            }
        }
    }
}

