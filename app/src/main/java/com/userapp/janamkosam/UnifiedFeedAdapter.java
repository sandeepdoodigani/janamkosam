package com.userapp.janamkosam;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import com.userapp.janamkosam.AdTimeUtils;

public class UnifiedFeedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private static final int TYPE_NEWS = 0;
    private static final int TYPE_AD = 1;
    
    private List<Object> feedItems;
    private Context context;
    private NewsAdapter newsAdapter;
    private AdAdapter adAdapter;
    
    public UnifiedFeedAdapter(Context context, List<NewsItem> newsItems, List<Ad> ads) {
        this.context = context;
        this.feedItems = new ArrayList<>();
        
        // Create individual adapters
        this.newsAdapter = new NewsAdapter(newsItems, context);
        this.adAdapter = new AdAdapter(ads, context);
        
        // Build feed with strategic ad placement
        buildFeedWithAds(newsItems, ads);
    }
    
    private void buildFeedWithAds(List<NewsItem> newsItems, List<Ad> ads) {
        feedItems.clear();
        
        if (ads == null || ads.isEmpty()) {
            // No ads, just add all news
            feedItems.addAll(newsItems);
            return;
        }
        
        // Sort ads by timestamp (latest first)
        List<Ad> sortedAds = new ArrayList<>(ads);
        Collections.sort(sortedAds, new Comparator<Ad>() {
            @Override
            public int compare(Ad ad1, Ad ad2) {
                return Long.compare(ad2.getTimestamp(), ad1.getTimestamp());
            }
        });
        
        // Add latest ad at the top
        feedItems.add(sortedAds.get(0));
        
        // Add news items
        feedItems.addAll(newsItems);
        
        // Add remaining ads randomly distributed in the middle
        if (sortedAds.size() > 1 && newsItems.size() > 3) {
            List<Ad> remainingAds = sortedAds.subList(1, sortedAds.size());
            Random random = new Random();
            
            for (Ad ad : remainingAds) {
                // Random position between 1/3 and 2/3 of the news items
                int minPos = Math.max(1, newsItems.size() / 3);
                int maxPos = Math.min(newsItems.size() - 1, (2 * newsItems.size()) / 3);
                int randomPos = minPos + random.nextInt(maxPos - minPos + 1);
                
                // Insert ad at random position
                feedItems.add(randomPos + 1, ad); // +1 because we already added first ad
            }
        }
    }
    
    @Override
    public int getItemViewType(int position) {
        Object item = feedItems.get(position);
        if (item instanceof Ad) {
            return TYPE_AD;
        } else {
            return TYPE_NEWS;
        }
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_AD) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.ad_card, parent, false);
            return new AdViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.news_feed_card, parent, false);
            return new NewsViewHolder(view);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = feedItems.get(position);
        
        if (holder instanceof AdViewHolder && item instanceof Ad) {
            ((AdViewHolder) holder).bind((Ad) item);
        } else if (holder instanceof NewsViewHolder && item instanceof NewsItem) {
            ((NewsViewHolder) holder).bind((NewsItem) item);
        }
    }
    
    @Override
    public int getItemCount() {
        return feedItems.size();
    }
    
    // Ad ViewHolder
    public static class AdViewHolder extends RecyclerView.ViewHolder {
        private ImageView adImage;
        private TextView adDescription;
        private TextView adTimestamp;
        private ImageView phoneIcon;
        
        public AdViewHolder(@NonNull View itemView) {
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
                adTimestamp.setText(timeAgo);
                adTimestamp.setVisibility(View.VISIBLE);
            } else {
                adTimestamp.setVisibility(View.GONE);
            }

            // Load ad image with error handling
            if (ad.getImage_url() != null && !ad.getImage_url().isEmpty()) {
                com.squareup.picasso.Picasso.with(itemView.getContext())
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
                                android.util.Log.w("UnifiedFeedAdapter", "Failed to load ad image: " + ad.getImage_url());
                            }
                        });
            } else {
                // Set default image if no URL provided
                adImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Handle ad click with comprehensive exception handling
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        handleAdClick(ad, view.getContext());
                    } catch (Exception e) {
                        android.util.Log.e("UnifiedFeedAdapter", "Error handling ad click", e);
                        showErrorMessage(view.getContext(), "Something went wrong. Please try again.");
                    }
                }
            });

            // Handle phone icon click
            if (ad.getPhone_number() != null && !ad.getPhone_number().isEmpty()) {
                phoneIcon.setVisibility(View.VISIBLE);
                phoneIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        try {
                            makePhoneCall(ad.getPhone_number(), view.getContext());
                        } catch (Exception e) {
                            android.util.Log.e("UnifiedFeedAdapter", "Error making phone call", e);
                            showErrorMessage(view.getContext(), "Unable to make phone call. Please try again.");
                        }
                    }
                });
            } else {
                // Hide phone icon if no phone number available
                phoneIcon.setVisibility(View.GONE);
            }
        }

        private void handleAdClick(Ad ad, android.content.Context context) {
            try {
                // Check if ad has a valid link
                if (ad.getAd_link() != null && !ad.getAd_link().isEmpty()) {
                    openAdLink(ad.getAd_link(), context);
                } else if (ad.getPhone_number() != null && !ad.getPhone_number().isEmpty()) {
                    // Fallback to phone call if no link
                    makePhoneCall(ad.getPhone_number(), context);
                } else {
                    // No action available
                    showErrorMessage(context, "No action available for this ad.");
                }
            } catch (Exception e) {
                android.util.Log.e("UnifiedFeedAdapter", "Error in handleAdClick", e);
                showErrorMessage(context, "Unable to process ad action. Please try again.");
            }
        }

        private void openAdLink(String adLink, android.content.Context context) {
            try {
                // Validate URL format
                if (!android.util.Patterns.WEB_URL.matcher(adLink).matches()) {
                    throw new IllegalArgumentException("Invalid URL format: " + adLink);
                }

                // Create intent to open browser
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
                android.net.Uri uri = android.net.Uri.parse(adLink);
                intent.setData(uri);
                
                // Add flags for better user experience
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NO_HISTORY);
                
                // Check if there's an app to handle this intent
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    android.widget.Toast.makeText(context, "Opening link...", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    throw new android.content.ActivityNotFoundException("No app found to handle this link");
                }
                
            } catch (android.content.ActivityNotFoundException e) {
                android.util.Log.w("UnifiedFeedAdapter", "No app to handle link: " + adLink, e);
                showErrorMessage(context, "No browser app found to open this link.");
            } catch (IllegalArgumentException e) {
                android.util.Log.w("UnifiedFeedAdapter", "Invalid URL: " + adLink, e);
                showErrorMessage(context, "Invalid link format. Please contact support.");

            }
            catch (Exception e) {
                android.util.Log.e("UnifiedFeedAdapter", "Unexpected error opening link: " + adLink, e);
                showErrorMessage(context, "Something went wrong. Please try again.");
            }
        }

        private void makePhoneCall(String phoneNumber, android.content.Context context) {
            try {
                // Validate phone number format
                if (!android.util.Patterns.PHONE.matcher(phoneNumber).matches()) {
                    throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber);
                }

                // Create intent to dial phone number
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                android.net.Uri uri = android.net.Uri.parse("tel:" + phoneNumber);
                intent.setData(uri);
                
                // Check if there's an app to handle this intent
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    android.widget.Toast.makeText(context, "Opening dialer...", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    throw new android.content.ActivityNotFoundException("No app found to handle phone calls");
                }
                
            } catch (android.content.ActivityNotFoundException e) {
                android.util.Log.w("UnifiedFeedAdapter", "No app to handle phone call", e);
                showErrorMessage(context, "No phone app found to make calls.");
            } catch (IllegalArgumentException e) {
                android.util.Log.w("UnifiedFeedAdapter", "Invalid phone number: " + phoneNumber, e);
                showErrorMessage(context, "Invalid phone number format.");
            } catch (Exception e) {
                android.util.Log.e("UnifiedFeedAdapter", "Unexpected error making phone call", e);
                showErrorMessage(context, "Unable to make phone call. Please try again.");
            }
        }

        private void showErrorMessage(android.content.Context context, String message) {
            try {
                android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                android.util.Log.e("UnifiedFeedAdapter", "Error showing error message", e);
                // Fallback to system toast if custom toast fails
                try {
                    android.widget.Toast.makeText(context.getApplicationContext(), message, android.widget.Toast.LENGTH_LONG).show();
                } catch (Exception fallbackException) {
                    android.util.Log.e("UnifiedFeedAdapter", "Fallback toast also failed", fallbackException);
                }
            }
        }
    }
    
    // News ViewHolder
    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        private TextView titleTextView;
        private TextView descriptionTextView;
        private TextView time_news;
        private ImageView image;
        private ImageView shareItem;
        private androidx.media3.ui.PlayerView playerView;
        
        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.newsTitle);
            descriptionTextView = itemView.findViewById(R.id.newsDescription);
            time_news = itemView.findViewById(R.id.time_news);
            image = itemView.findViewById(R.id.newsImage);
            shareItem = itemView.findViewById(R.id.shareItem);
            playerView = itemView.findViewById(R.id.video_view);
        }
        
        public void bind(NewsItem newsItem) {
            // This will be a simplified binding - you may want to copy the full binding logic from NewsAdapter
            titleTextView.setText(newsItem.getTitle());
            
            String desc = newsItem.getDescription();
            String resultString = desc.replace("nbsp;", "").replace("&amp;", "");
            
            if (resultString.length() > 350) {
                String sub = resultString.substring(0, 350);
                descriptionTextView.setText(android.text.Html.fromHtml(sub + "<font color='#9F59FA'> Read More...</font>"));
            } else {
                descriptionTextView.setText(android.text.Html.fromHtml(resultString));
            }
            
            // Set time
            String dateString = newsItem.getTime();
            try {
                java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", java.util.Locale.ENGLISH);
                java.util.Date date = inputFormat.parse(dateString);
                dateString = NewsFeed.getTimeAgo(date);
            } catch (java.text.ParseException e) {
                e.printStackTrace();
            }
            time_news.setText(dateString);
            
            // Load image
            String Image_url = newsItem.getImageurl();
            if (Image_url != null && !Image_url.isEmpty()) {
                com.squareup.picasso.Picasso.with(itemView.getContext())
                        .load(Image_url)
                        .into(image);
            }
            
            // Handle click
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // Handle news item click - you may want to copy the full logic from NewsAdapter
                    android.content.Intent i = new android.content.Intent(itemView.getContext(), news_data.class);
                    i.putExtra("news_id", newsItem.getKey());
                    itemView.getContext().startActivity(i);
                }
            });
        }
    }
    
    // Method to refresh the feed
    public void refreshFeed(List<NewsItem> newsItems, List<Ad> ads) {
        buildFeedWithAds(newsItems, ads);
        notifyDataSetChanged();
    }
}
