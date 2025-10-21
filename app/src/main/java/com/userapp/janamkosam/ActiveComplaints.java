package com.userapp.janamkosam;


import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
//import android.support.design.widget.FloatingActionButton;
//import android.support.v4.app.ActivityCompat;
//import android.support.v4.app.Fragment;
//import android.support.v4.widget.SwipeRefreshLayout;
//import android.support.v7.widget.LinearLayoutManager;
//import android.support.v7.widget.RecyclerView;
import android.os.StrictMode;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.datasource.cache.CacheDataSink;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.NoOpCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.LoadControl;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.trackselection.TrackSelector;
import androidx.media3.exoplayer.upstream.BandwidthMeter;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.firebase.ui.database.FirebaseRecyclerAdapter;


import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StreamDownloadTask;
import com.squareup.picasso.Picasso;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import static android.os.Build.VERSION.SDK_INT;
import static androidx.constraintlayout.widget.Constraints.TAG;
import static com.userapp.janamkosam.NewsFeed.getTimeAgo;


public class ActiveComplaints extends Fragment {
    static DatabaseReference mref;
//    Query postsq;
    RecyclerView mview;
    static Context mc;
    static Context mc1;
    FirebaseAuth mauth;
    static ProgressDialog progressDialog;
    SwipeRefreshLayout swiper;
    static DatabaseReference mref2;
    ProgressBar progressBar;

    FirebaseRecyclerAdapter<getPost, viewholder1> firebaseRecyclerAdapter;
    FloatingActionButton floatingActionButton;
    View view;
    Query query;
    static SimpleCache simpleCache;


    public ActiveComplaints() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mc = getActivity();
        mc1 = getContext();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        view = inflater.inflate(R.layout.fragment_active_complaints, container, false);

        mauth = FirebaseAuth.getInstance();
        swiper = (SwipeRefreshLayout) view.findViewById(R.id.swipe);
        progressBar = (ProgressBar) view.findViewById(R.id.progressbar_f);
//        Activity activity = getActivity();
//        if (activity != null) {
//            activity.setTitle("Active Complaints");
//        }

        ActionBar actionBar = ((AppCompatActivity) mc).getSupportActionBar();

        if(actionBar!=null) {
            TextView tv = new TextView(mc);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("ఆక్టివ్ కంప్లయింట్స్");
            Typeface typeface = Typeface.createFromAsset(mc.getAssets(), "fonts/telugu.otf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }

        if (SDK_INT > 8)
        {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);
            //your codes here

        }

        swiper.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {

            @Override
            public void onRefresh() {
                mview.setAdapter(firebaseRecyclerAdapter);

                swiper.setRefreshing(false);
            }
        });
//        floatingActionButton = (FloatingActionButton) view.findViewById(R.id.newPost);
        mref =  FirebaseDatabase.getInstance().getReference().child("posts");

        mref.keepSynced(true);
        query = mref.orderByChild("timestamp");
        mview = (RecyclerView) view.findViewById(R.id.helpNest);

        mview.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        layoutManager.setStackFromEnd(true);
        layoutManager.setReverseLayout(true);
        mview.setLayoutManager(layoutManager);




        return view;
    }

    public void onStart() {
        super.onStart();
        ActivityCompat.requestPermissions(getActivity(), new String[]{android.Manifest.permission.CALL_PHONE}, 1);

        firebaseRecyclerAdapter = new FirebaseRecyclerAdapter<getPost, viewholder1>(getPost.class, R.layout.list, viewholder1.class, query)
        {
            private int currentVisibleItem = -1;


            public void onViewDetachedFromWindow(@NonNull viewholder1 holder) {
//                super.onViewDetachedFromWindow(holder);
                // Pause or release ExoPlayer when the view is detached
                //Log.i("Detached::", String.valueOf(currentVisibleItem));
               holder.pauseplayer();

            }

            @Override
            protected void populateViewHolder(viewholder1 viewHolder, getPost model, int position) {

                final String key = firebaseRecyclerAdapter.getRef(position).getKey();

                currentVisibleItem = position;

                viewHolder.setpost1(model.getPost1());
                viewHolder.setusername(model.getName());
                viewHolder.setTime(model.getTime());
                viewHolder.setLocation(model.getLocation());


                if (model.getvideoUrl() != null) {

                    try {
                        viewHolder.setVideo(getActivity(),model.getvideoUrl().toString());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                if (model.getimageUrl() != null) {
                    try {
                        viewHolder.setimage(getActivity(), model.getimageUrl());

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }


                if (model.getUid() != null) {

                    if (model.getUid().equals(mauth.getCurrentUser().getUid().toString())) {
                        viewHolder.setmore(key);

                    }


                }


            }
        };

//        firebaseRecyclerAdapter.startListening();
        mview.setAdapter(firebaseRecyclerAdapter);
//        mview.setItemAnimator(null);
       

//        progressBar.setVisibility(View.GONE);

    }

    public static void share(String data) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, data);
        sendIntent.setType("text/html");

        mc.startActivity(sendIntent);


    }

    public static void call(final String data) {
        final Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + data));

        if (ActivityCompat.checkSelfPermission(mc, android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        } else {
            AlertDialog.Builder ad = new AlertDialog.Builder(mc);

            ad.setMessage("Call :" + data)
                    .setPositiveButton("Call", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            if (ActivityCompat.checkSelfPermission(mc, android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                                // TODO: Consider calling
                                //    ActivityCompat#requestPermissions
                                // here to request the missing permissions, and then overriding
                                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                //                                          int[] grantResults)
                                // to handle the case where the user grants the permission. See the documentation
                                // for ActivityCompat#requestPermissions for more details.
                                return;
                            }
                            mc.startActivity(intent);
                        }
                    })
                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // User cancelled the dialog
                            dialog.dismiss();
                        }
                    });

            AlertDialog dialog = ad.create();
            dialog.setOnShowListener( new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface arg0) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setBackgroundColor(mc.getResources().getColor(R.color.background_color));

                }
            });
            dialog.show();

        }
    }

    private static void downloadVideo(String videoUrl, String share_data, String filename) throws ExecutionException, InterruptedException {
//        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "video.mp4");


        downloadvideoa d = new downloadvideoa();


        d.execute(videoUrl, share_data, filename);

    }
    public static class viewholder1 extends RecyclerView.ViewHolder  {
        View view1;
        int po;
        ImageView image;
        String post;
        String phone1,username;
        String location_d, video_url= "", image_ext_url = "";
        boolean flag = true;
        ExoPlayer player;
        ImageView exo_pause;
        ImageView exo_play;

        ImageView share;
        FirebaseRecyclerAdapter firebaseRecyclerAdapter1;

        public viewholder1(View itemView) {
            super(itemView);
            view1 = itemView;
            final ImageView more1 = (ImageView) view1.findViewById(R.id.more);
            progressDialog = new ProgressDialog(mc);


            image = (ImageView) view1.findViewById(R.id.callPost);
            share = (ImageView) view1.findViewById(R.id.sharePost);
            share.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    progressDialog.setMessage("Downloading File !!!");
                    progressDialog.setCancelable(false);
                    progressDialog.show();
                    String new_url = "";
                    String link_type = "";


                    if (!TextUtils.isEmpty(video_url)) {
                        new_url = video_url;
                        link_type = "Video Link :";
                    }
                    else if (!TextUtils.isEmpty(image_ext_url)) {
                        new_url = image_ext_url;
                        link_type = "Image Link :";
                    }
                    String short_url = urlShortner(new_url);
                    if (short_url!=null){
                        new_url = short_url;
                    }


                    String share_data = "Complaint by : " + username + "\n\n" + "Complaint : " + post + "\n\n" + "Location: " + location_d + "\n\n" + link_type + new_url;
//
//                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
//                        shareIntent.setType("text/plain");
//                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Janam Kosam");
//                        shareIntent.putExtra(android.content.Intent.EXTRA_TITLE, "Janam Kosam");
//                        shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);

                    // Save the thumbnail to external storage
//                            File thumbnailFile = new File(mc.getExternalCacheDir(), "thumbnail.jpg");
//                            try {
//                                FileOutputStream fos = new FileOutputStream(thumbnailFile);
//                                thumbnail.compress(Bitmap.CompressFormat.JPEG, 20, fos);
//                                fos.close();
//                            } catch (IOException e) {
//                                e.printStackTrace();
//                            }

                    File thumbnailFile = null;
                    try {
                        if (!TextUtils.isEmpty(video_url)) {
                            downloadVideo(video_url, share_data, "video.mp4");
                        }
                        else if(!TextUtils.isEmpty(image_ext_url)) {
                            downloadVideo(image_ext_url, share_data, "image.jpg");
                        }
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

//                        Log.i("thumbnailFile", thumbnailFile.toString());
//
//                        // Generate a content URI for the thumbnail file using FileProvider
//                        Uri thumbnailUri = FileProvider.getUriForFile(mc, "com.example.janamkosamadmin", thumbnailFile);
//
//                        // Add the thumbnail as an extra to the shareIntent
//                        shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
//                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        // Start the activity to share the video URL
//                        mc.startActivity(Intent.createChooser(shareIntent, "Share Video URL"));
//                        progressDialog.dismiss();
//                        Thread mThread = new Thread() {
//                            @Override
//                            public void run() {
////                            Bitmap thumbnail = generateThumbnailFromURL(video_url);
//
//                            }
//                        };
//                        mThread.start();


                }
            });
            image.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    call(phone1);
                }
            });



        };

        public void setpost1(String post1) {
            post=post1;
            TextView name = (TextView) view1.findViewById(R.id.post);

            name.setText(post1);
        }

        public void setimage(Context mc, String Image) throws IOException {
            ImageView image = (ImageView) view1.findViewById(R.id.imagePost);
            PlayerView playerView = view1.findViewById(R.id.video_view);
            playerView.setVisibility(View.GONE);
            image.setVisibility(View.VISIBLE);
            Picasso.with(mc)
                    .load(Image)
                    .into(image);
            image_ext_url = Image;



        }

        public void pauseplayer(){

            if (player!=null && player.isPlaying()){
                player.pause();
                if (exo_play!=null && exo_pause!=null) {
                    exo_play.setVisibility(View.VISIBLE);
                    exo_pause.setVisibility(View.INVISIBLE);
                }
            }
        }

        public void setVideo(final Context mc, String videoUrl) throws IOException {
            boolean  flag = false;

            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            StorageReference dateRef = storageRef.child(videoUrl);
            dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                @Override
                public void onSuccess(Uri downloadUrl) {
                    Log.i("downloadUrl ::", downloadUrl.toString());
                    video_url = downloadUrl.toString();
                    TrackSelector trackSelector= new DefaultTrackSelector(mc);

                    LoadControl loadControl= new DefaultLoadControl();
                    PlayerView playerView = view1.findViewById(R.id.video_view);
                    player = new ExoPlayer.Builder(mc).setLoadControl(loadControl)
                                                                .setTrackSelector(trackSelector)
                                                                .build();
                    playerView.setPlayer(player);

                    playerView.setVisibility(View.VISIBLE);
//                    ImageView  btFullScreen= playerView.findViewById(R.id.bt_fullscreen);
                    ImageView btQuality= playerView.findViewById(R.id.bt_quality);
                    exo_pause= playerView.findViewById(R.id.exo_pause);
                    exo_play= playerView.findViewById(R.id.exo_play);
                    FrameLayout exo_playpause= playerView.findViewById(R.id.play_pause_layout);

                    btQuality.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            PopupMenu popup= new PopupMenu(mc,view);

                            popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                                @Override
                                public boolean onMenuItemClick(MenuItem menuItem) {

                                    Toast.makeText(mc,"Clicked",Toast.LENGTH_LONG).show();

                                    return false;
                                }
                            });


                            Menu menu= popup.getMenu();
                            menu.add(Menu.NONE,0,0,"Video quality");
                            popup.show();




                        }
                    });




                    exo_playpause.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                                    if (player.isPlaying()){
                                        player.pause();
                                        exo_play.setVisibility(View.VISIBLE);
                                        exo_pause.setVisibility(View.INVISIBLE);

                                    }
                                    else if (player.getPlaybackState() == Player.STATE_ENDED){
                                        player.seekTo(0);
                                        player.play();
                                        exo_play.setVisibility(View.INVISIBLE);
                                        exo_pause.setVisibility(View.VISIBLE);
                                    }
                                    else {
                                        player.play();
                                        exo_play.setVisibility(View.INVISIBLE);
                                        exo_pause.setVisibility(View.VISIBLE);
                                    }
                        }
                    });

                    player.addListener(new Player.Listener() {
                        @Override
                        public void onPlaybackStateChanged(int playbackState) {
                            Log.i("playbackState ::", String.valueOf(playbackState));
                            if (playbackState == ExoPlayer.STATE_ENDED){
                                //player back ended
                                exo_play.setVisibility(View.VISIBLE);
                                exo_pause.setVisibility(View.INVISIBLE);
                            }
                        }
                    });



                    image.setVisibility(View.GONE);
                    File cacheDirectory = new File(mc.getCacheDir(), "exoplayer_cache");

                    if (simpleCache == null) {
                        simpleCache = new SimpleCache(cacheDirectory, new NoOpCacheEvictor());
                    }
                    DefaultHttpDataSource.Factory dataSourceFactory = new DefaultHttpDataSource.Factory();



                    CacheDataSink.Factory cacheSink = new CacheDataSink.Factory();
                    cacheSink.setCache(simpleCache);
                    DataSource.Factory cacheDataSourceFactory =
                            new CacheDataSource.Factory()
                                    .setCache(simpleCache)
                                    .setCacheReadDataSourceFactory(new FileDataSource.Factory())
                                    .setUpstreamDataSourceFactory(dataSourceFactory)
                                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                                    .setCacheWriteDataSinkFactory(cacheSink);


                    MediaItem mediaItem = MediaItem.fromUri(downloadUrl);
                    ProgressiveMediaSource mediaSource =
                            new ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                                    .createMediaSource(mediaItem);
                    // Set the media item to be played.
                    player.setMediaSource(mediaSource);
                    // Prepare the player.
                    player.prepare();
                    playerView.requestFocus();



                    // Start the playback.
//                    player.play();


//                    SimpleExoPlayerView exoPlayerView = (SimpleExoPlayerView) view1.findViewById(R.id.idExoPlayerVIew);
//                    exoPlayerView.setVisibility(View.VISIBLE);
//                    BandwidthMeter bandwidthMeter = new DefaultBandwidthMeter();
//
//                    // track selector is used to navigate between
//                    // video using a default seekbar.
//                    TrackSelector trackSelector = new DefaultTrackSelector(new AdaptiveTrackSelection.Factory(bandwidthMeter));
//
//                    // we are adding our track selector to exoplayer.
//                    SimpleExoPlayer exoPlayer = ExoPlayerFactory.newSimpleInstance(mc, trackSelector);
//
//                    // we are parsing a video url
//                    // and parsing its video uri.
//
//                    // we are creating a variable for datasource factory
//                    // and setting its user agent as 'exoplayer_view'
//                    DefaultHttpDataSourceFactory dataSourceFactory = new DefaultHttpDataSourceFactory("exoplayer_video");
//
//                    CacheDataSourceFactory cdataSourceFactory = new CacheDataSourceFactory(mc, 1024 * 1024 * 1500, 1024 * 1024 * 1500);
//
//
//                    // we are creating a variable for extractor factory
//                    // and setting it to default extractor factory.
//                    ExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();
//
//                    // we are creating a media source with above variables
//                    // and passing our event handler as null,
////                    HttpProxyCacheServer proxyServer = new HttpProxyCacheServer.Builder(mc).maxCacheSize(1024 * 1024 * 1024).build();
////
////                    String proxyURL = proxyServer.getProxyUrl(downloadUrl);
//                    MediaSource mediaSource = new ExtractorMediaSource(downloadUrl, cdataSourceFactory, extractorsFactory, null, null);
//
//                    // inside our exoplayer view
//                    // we are setting our player
//                    exoPlayerView.setPlayer(exoPlayer);
//
//                    // we are preparing our exoplayer
//                    // with media source.
//                    exoPlayer.prepare(mediaSource);

                    // we are setting our exoplayer
                    // when it is ready.
//                    exoPlayer.setPlayWhenReady(true);



                }
            });
        }


        public void getph(String phone) {
            phone1=phone;
            image.setVisibility(View.VISIBLE);


        }

        public void setusername(String name) {
            username = name;
            final TextView username = (TextView) view1.findViewById(R.id.namePost);
            username.setText(name);


        }

        public void setLocation(String Location){
            TextView st = (TextView) view1.findViewById(R.id.status);
            location_d = Location;
            int right_b = 5;
            int bottom_b = 5;
//            st.setCompoundDrawablesWithIntrinsicBounds(R.drawable.location_logo, 0, 0, 0);
            st.setText(" "+Location);


        }
        public static Date parseDate(String dateString) throws ParseException {
            // Array of possible date patterns
            String[] patterns = {
                    "dd MMM yyyy HH:mm:ss",
                    "dd-MMM-yyyy h:mm:ss a",
                    "MMM dd, yyyy HH:mm:ss"
                    // Add more patterns as needed
            };

            for (String pattern : patterns) {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat(pattern, Locale.ENGLISH);
                    return dateFormat.parse(dateString);
                } catch (ParseException e) {
                    // Try the next pattern if the current one fails
                }
            }

            // If none of the patterns match, throw an exception
            throw new ParseException("Unparseable date: " + dateString, 0);
        }

        public void setTime(String time){

            final TextView time1 = (TextView) view1.findViewById(R.id.timePost);
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH);
            try {
                Date date = parseDate(time);

                time = getTimeAgo(date);
            } catch (ParseException e) {
                e.printStackTrace();

            }
            time1.setText(time);


        }
        public void setmore(final String key){

            final ImageView more1 = (ImageView) view1.findViewById(R.id.more);
            more1.setVisibility(View.VISIBLE);
            more1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog.Builder ad = new AlertDialog.Builder(mc);
                    ad.setTitle("Confirm").setMessage("Are you sure ?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    mref2 = mref.child(key);
                                    mref2.removeValue();

                                }
                            })
                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {

                                    dialog.dismiss();
                                }
                            });

                    AlertDialog dialog = ad.create();
                    dialog.setOnShowListener( new DialogInterface.OnShowListener() {
                        @Override
                        public void onShow(DialogInterface arg0) {
                            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setBackgroundColor(mc.getResources().getColor(R.color.background_color));
                            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setBackgroundColor(mc.getResources().getColor(R.color.background_color));
                        }
                    });
                    dialog.show();
                }
            });



        }
    }
//    static class downloadvideoa extends AsyncTask<String, Void, File> {
//
//        @Override
//        protected File doInBackground(String... params) {
//            FirebaseStorage storage = FirebaseStorage.getInstance();
//            StorageReference storageReference = storage.getReferenceFromUrl(params[0]);
//
//            final File file = new File(mc.getExternalCacheDir(), "video.mp4");
//
//            storageReference.getStream().addOnSuccessListener(new OnSuccessListener<StreamDownloadTask.TaskSnapshot>() {
//                @Override
//                public void onSuccess(StreamDownloadTask.TaskSnapshot taskSnapshot) {
//                    try (InputStream inputStream = taskSnapshot.getStream();
//                         OutputStream outputStream = new FileOutputStream(file)) {
//                        byte[] buffer = new byte[1024];
//                        int bytesRead;
//                        while ((bytesRead = inputStream.read(buffer)) != -1) {
//                            outputStream.write(buffer, 0, bytesRead);
//                        }
//
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }).addOnFailureListener(new OnFailureListener() {
//                @Override
//                public void onFailure(@NonNull Exception exception) {
//                    Log.e(TAG, "Error downloading video: " + exception.getMessage());
//                }
//            });
//
//            return file;
//
//        }
//    }
//
    public static Bitmap decodeFromFirebaseBase64(String image) throws IOException {
        byte[] decodedByteArray = android.util.Base64.decode(image, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedByteArray, 0, decodedByteArray.length);
    }

    static class downloadvideoa extends AsyncTask<String, Void, File> {
        String share_data = "";
        String filename = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();



        }

        @Override
        protected File doInBackground(String... params) {
            FirebaseStorage storage = FirebaseStorage.getInstance();
            StorageReference storageReference = storage.getReferenceFromUrl(params[0]);
            share_data = params[1];
            filename = params[2];

            final File file = new File(mc.getExternalCacheDir(), filename);

            storageReference.getStream().addOnSuccessListener(new OnSuccessListener<StreamDownloadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(StreamDownloadTask.TaskSnapshot taskSnapshot) {
                    try (InputStream inputStream = taskSnapshot.getStream();
                         OutputStream outputStream = new FileOutputStream(file)) {
                        byte[] buffer = new byte[1024];
                        int bytesRead;
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }

                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Janam Kosam");
                        shareIntent.putExtra(android.content.Intent.EXTRA_TITLE, "Janam Kosam");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);
                        // Generate a content URI for the thumbnail file using FileProvider
                        Uri thumbnailUri = FileProvider.getUriForFile(mc, "com.userapp.janamkosam", file);

                        // Add the thumbnail as an extra to the shareIntent
                        shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        mc.startActivity(Intent.createChooser(shareIntent, "Share Video URL"));
                        progressDialog.dismiss();

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception exception) {
                    Log.e(TAG, "Error downloading video: " + exception.getMessage());
                    progressDialog.dismiss();
                }
            });
            progressDialog.dismiss();
            return file;

        }

//        @Override
//        protected void onPostExecute(final File file) {
//
//            Log.i("thumbnailFile", file.toString());
//            // Start the activity to share the video URL
//            final Handler handler = new Handler();
//
//            progressDialog.setMessage("Launching share options, Please Wait!!");
//            handler.postDelayed(new Runnable() {
//
//
//                @Override
//                public void run() {
//                    // Do something after 5s = 5000ms
//
//                }
//            }, 8000);
//
//
//        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    static String urlShortner(String long_url){
        String shortner_api = "https://url-shortner-zsrxjobxua-uc.a.run.app";
        String jsonData = "{\"long_url\":\""+long_url+"\"}";
        try {
            URL apiUrl = new URL(shortner_api);
            HttpURLConnection connection = (HttpURLConnection) apiUrl.openConnection();

            // Set the request method to POST
            connection.setRequestMethod("POST");

            // Enable input/output streams
            connection.setDoOutput(true);

            // Set the content type to application/json
            connection.setRequestProperty("Content-Type", "application/json");

            // Write the JSON data to the output stream
            try (DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
                byte[] postData = jsonData.getBytes(StandardCharsets.UTF_8);
                wr.write(postData);
            }

            // Get the response code
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "Response Code: " + responseCode);

            // Read the response from the input stream
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                // Return the response
                String short_url = null;
                String videoid = response.toString();
                if (!TextUtils.isEmpty(videoid)) {
                    short_url = "https://janamkosam-zsrxjobxua-uc.a.run.app?videoid=" + videoid;
                }

                return short_url;
            }

        } catch (IOException e) {
            Log.e(TAG, "Error: " + e.getMessage());
            return null;
        }
    }

    static class shortenUrl extends AsyncTask<String, String, String> {
        String long_url = "";
        String url = "https://url-shortner-zsrxjobxua-uc.a.run.app";
        ProgressDialog progressDialog = new ProgressDialog(mc);
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected String doInBackground(String... params) {
            long_url = params[0];
            String jsonData = "{\"long_url\":\""+long_url+"\"}";
            try {
                URL apiUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) apiUrl.openConnection();

                // Set the request method to POST
                connection.setRequestMethod("POST");

                // Enable input/output streams
                connection.setDoOutput(true);

                // Set the content type to application/json
                connection.setRequestProperty("Content-Type", "application/json");

                // Write the JSON data to the output stream
                try (DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
                    byte[] postData = jsonData.getBytes(StandardCharsets.UTF_8);
                    wr.write(postData);
                }

                // Get the response code
                int responseCode = connection.getResponseCode();
                Log.d(TAG, "Response Code: " + responseCode);

                // Read the response from the input stream
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }

                    // Return the response
                    return response.toString();
                }

            } catch (IOException e) {
                Log.e(TAG, "Error: " + e.getMessage());
                return null;
            }




        }

//        @Override
//        protected void onPostExecute(String videoid) {
//
//            video_url =
//
//        }
    }
//    public static class CacheDataSourceFactory implements DataSource.Factory {
//        private final Context context;
//        private final DefaultDataSourceFactory defaultDatasourceFactory;
//        private final long maxFileSize, maxCacheSize;
//
//        public CacheDataSourceFactory(Context context, long maxCacheSize, long maxFileSize) {
//            super();
//            this.context = context;
//            this.maxCacheSize = maxCacheSize;
//            this.maxFileSize = maxFileSize;
//            String userAgent = Util.getUserAgent(context, context.getString(R.string.app_name));
//            DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter();
//            defaultDatasourceFactory = new DefaultDataSourceFactory(this.context,
//                    bandwidthMeter,
//                    new DefaultHttpDataSourceFactory(userAgent, bandwidthMeter));
//        }
//
//        @Override
//        public DataSource createDataSource() {
//            LeastRecentlyUsedCacheEvictor evictor = new LeastRecentlyUsedCacheEvictor(maxCacheSize);
//            SimpleCache simpleCache = new SimpleCache(new File(context.getCacheDir(), "media"), evictor);
//            return new CacheDataSource(simpleCache, defaultDatasourceFactory.createDataSource(),
//                    new FileDataSource(), new CacheDataSink(simpleCache, maxFileSize),
//                    CacheDataSource.FLAG_BLOCK_ON_CACHE | CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR, null);
//        }
//    }

}
