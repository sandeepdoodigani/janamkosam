package com.userapp.janamkosam;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
//import android.support.v4.app.ActivityCompat;
//import android.support.v4.app.Fragment;
//import android.support.v7.widget.LinearLayoutManager;
//import android.support.v7.widget.RecyclerView;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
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
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.IOException;

import static com.userapp.janamkosam.ActiveComplaints.simpleCache;

/**
 * A simple {@link Fragment} subclass.
 */
public class ViewStatus extends Fragment {
View view;
    FirebaseRecyclerAdapter firebaseRecyclerAdapter;
    static DatabaseReference mref;
    RecyclerView mview;
    static Context mc;
    static FirebaseAuth mauth;
    static String s=null;
    static  AlertDialog.Builder b ;
    static LayoutInflater l;
    static String key;
    public ViewStatus() {
        // Required empty public constructor
    }
    @SuppressLint("RestrictedApi")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view=inflater.inflate(R.layout.fragment_view_status, container, false);

        mc=getActivity();
        Activity activity = getActivity();
        if (activity != null) {
            activity.setTitle("Your Complaints");
        }
        mauth= FirebaseAuth.getInstance();
        mref = FirebaseDatabase.getInstance().getReference().child("Users").child(mauth.getCurrentUser().getUid().toString()).
                child("Complaints");
        mref.keepSynced(true);
        mview = (RecyclerView) view.findViewById(R.id.viewStatus);
        mview.setHasFixedSize(true);
        b = new AlertDialog.Builder(getActivity());
        l = getLayoutInflater(null);

        ActionBar actionBar = ((AppCompatActivity) mc).getSupportActionBar();
        if(actionBar!=null) {
            TextView tv = new TextView(mc);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("మీ కంప్లయింట్స్");
            Typeface typeface = Typeface.createFromAsset(mc.getAssets(), "fonts/telugu.otf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        layoutManager.setStackFromEnd(true);
        layoutManager.setReverseLayout(true);
        mview.setLayoutManager(layoutManager);
        return view;
    }
    public void onStart() {
        super.onStart();
        ActivityCompat.requestPermissions(getActivity(), new String[]{android.Manifest.permission.CALL_PHONE}, 1);

        firebaseRecyclerAdapter = new FirebaseRecyclerAdapter<getPostS, viewholder1>(

                getPostS.class, R.layout.update_list, viewholder1.class, mref
        ) {
            @Override
            protected void populateViewHolder(viewholder1 viewHolder, getPostS model, int position) {
                key=firebaseRecyclerAdapter.getRef(position).getKey();
                viewHolder.setpost1(model.getPost1());
                viewHolder.setusername(model.getName());
                viewHolder.setTime(model.getTime());
                viewHolder.setLocation(model.getLocation());
                viewHolder.setKey(key);
                if (model.getimageUrl() != null) {
                    try {
                        viewHolder.setimage(getActivity(), model.getimageUrl());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                if (model.getvideoUrl() != null) {
                    try {
                        viewHolder.setVideo(getActivity(),model.getvideoUrl().toString());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (model.getPhone() != null) {
                    viewHolder.getph(model.getPhone());
                }
                if (model.getUid() != null) {
                    Log.i("itbro", mauth.getCurrentUser().getUid().toString());
                    if (model.getUid().equals(mauth.getCurrentUser().getUid().toString())) {
                        viewHolder.setmore(key);
                    }
                }
                if (model.getUid() != null) {
                    Log.i("itbro", mauth.getCurrentUser().getUid().toString());
                    if (model.getUid().equals(mauth.getCurrentUser().getUid().toString())) {
                        viewHolder.setmore(key);
                    }
                }
            }
        };
        mview.setAdapter(firebaseRecyclerAdapter);
    }
    public static class viewholder1 extends RecyclerView.ViewHolder  {
        View view1;
        int po;
        ImageView image;
        String key1;
        String post;
        String phone1;
        TextView share;
        FirebaseRecyclerAdapter firebaseRecyclerAdapter1;
        public viewholder1(View itemView) {
            super(itemView);
            view1 = itemView;
            final ImageView more1 = (ImageView) view1.findViewById(R.id.more);
            share=(TextView) view1.findViewById(R.id.updatestatus);
            share.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    View p = l.inflate(R.layout.update_status, null);
                    b.setView(p);
                    final EditText update = (EditText) p.findViewById(R.id.updateS);
                    Button yes=(Button) p.findViewById(R.id.updateb);
                    final AlertDialog a=b.create();
                    yes.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            s=update.getText().toString();
                            updateStatus(s);
                        }

                    });
                    a.show();

                }

            });


        }
        ;

        public void setpost1(String post1) {
            post=post1;
            TextView name = (TextView) view1.findViewById(R.id.upost);

            name.setText(post1);
        }

        public void setimage(Context mc, String Image) throws IOException {
            ImageView image = (ImageView) view1.findViewById(R.id.uimagePost);
            image.setVisibility(View.VISIBLE);
            Picasso.with(mc)
                    .load(Image)
                    .into(image);


        }

        public void setVideo(final Context mc, String videoUrl) throws IOException {


            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            StorageReference dateRef = storageRef.child(videoUrl);
            dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>()
            {
                @Override
                public void onSuccess(Uri downloadUrl)
                {
                    PlayerView playerView = (PlayerView) view1.findViewById(R.id.idExoPlayerVIew_user);
                    playerView.setVisibility(View.VISIBLE);

                    ExoPlayer player = new ExoPlayer.Builder(mc).build();
                    playerView.setPlayer(player);

                    ImageView btQuality= playerView.findViewById(R.id.bt_quality);
                    ImageView exo_pause= playerView.findViewById(R.id.exo_pause);
                    ImageView exo_play= playerView.findViewById(R.id.exo_play);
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


                    DefaultHttpDataSource.Factory dataSourceFactory = new DefaultHttpDataSource.Factory();




                    MediaItem mediaItem = MediaItem.fromUri(downloadUrl);
                    ProgressiveMediaSource mediaSource =
                            new ProgressiveMediaSource.Factory(dataSourceFactory)
                                    .createMediaSource(mediaItem);
                    // Set the media item to be played.
                    player.setMediaSource(mediaSource);
                    // Prepare the player.
                    player.prepare();
                    playerView.requestFocus();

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
//                    // we are creating a variable for extractor factory
//                    // and setting it to default extractor factory.
//                    ExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();
//
//                    // we are creating a media source with above variables
//                    // and passing our event handler as null,
//                    MediaSource mediaSource = new ExtractorMediaSource(downloadUrl, dataSourceFactory, extractorsFactory, null, null);
//
//                    // inside our exoplayer view
//                    // we are setting our player
//                    exoPlayerView.setPlayer(exoPlayer);
//
//                    // we are preparing our exoplayer
//                    // with media source.
//                    exoPlayer.prepare(mediaSource);
                    //do something with downloadurl
                }
            });



        }

        public void getph(String phone) {
            phone1=phone;



        }

        public void setusername(String name) {
            final TextView username = (TextView) view1.findViewById(R.id.UnamePost);
            username.setText(name);


        }
        public void setLocation(String Location){
            TextView st = (TextView) view1.findViewById(R.id.ustatus);
            st.setText("Location: " +Location);


        }
        public void setKey(final String key){
            key1=key;

        }
        public void updateStatus(String status){

        DatabaseReference databaseReference= FirebaseDatabase.getInstance().getReference().child("Users").child(mauth.getCurrentUser().getUid().toString()).
                child("Complaints").child(key1);
            DatabaseReference databaseReference1= FirebaseDatabase.getInstance().getReference().child("Pending").child(key1);

            databaseReference.child("post1").setValue(status);


        }
        public void setTime(String time){

            final TextView time1 = (TextView) view1.findViewById(R.id.utimePost);
            time1.setText(time);


        }
        public void setmore(final String key){

            final ImageView more1 = (ImageView) view1.findViewById(R.id.umore);
            more1.setVisibility(View.VISIBLE);
            more1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog.Builder ad = new AlertDialog.Builder(mc);
                    ad.setTitle("Confirm").setMessage("Are you sure ?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    DatabaseReference mref2;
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

    public static Bitmap decodeFromFirebaseBase64(String image) throws IOException {
        byte[] decodedByteArray = android.util.Base64.decode(image, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedByteArray, 0, decodedByteArray.length);
    }








}



