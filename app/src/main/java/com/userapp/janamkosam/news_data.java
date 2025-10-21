package com.userapp.janamkosam;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.text.HtmlCompat;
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

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Layout;
import android.text.Spanned;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfWriter;
import com.like.LikeButton;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;

import static com.userapp.janamkosam.ActiveComplaints.simpleCache;
import static com.userapp.janamkosam.NewsAdapter.getResizedBitmap;

public class news_data extends AppCompatActivity {
    String news_id;
    DatabaseReference mref_news;
    ImageView imageView;
    PlayerView videoView;
    TextView desc, title, time;
    MediaController mediaController;
    ProgressDialog pd;
    String image_url;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news_data);
        imageView = findViewById(R.id.image);
        videoView = findViewById(R.id.videoplayer);
        desc = findViewById(R.id.desc);
        time = findViewById(R.id.time);
        title = findViewById(R.id.title);




        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            news_id = extras.getString("news_id");

        }

        ActionBar actionBar = getSupportActionBar();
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

        // showing the back button in action bar
        actionBar.setDisplayHomeAsUpEnabled(true);
        ProgressDialog progressDialog_d = new ProgressDialog(news_data.this);
        progressDialog_d.setMessage("Loading Data .... ");
        progressDialog_d.show();
        // All news items now come from janamkosam_feed
        mref_news = FirebaseDatabase.getInstance().getReference().child("janamkosam_feed").child(news_id);


        mref_news.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                title.setText(dataSnapshot.child("title").getValue().toString().trim());

                Spanned spanned = HtmlCompat.fromHtml(dataSnapshot.child("description").getValue().toString(), HtmlCompat.FROM_HTML_MODE_LEGACY);
                desc.setText(spanned);
                time.setText(dataSnapshot.child("time").getValue().toString());
                if (dataSnapshot.child("imageurl").getValue() != null) {
                    image_url = dataSnapshot.child("imageurl").getValue().toString();
                }
                else {
                    image_url = "";
                }
                if (image_url.contains(".mp4")) {
                    imageView.setVisibility(View.GONE);
                    videoView.setVisibility(View.VISIBLE);
                    StorageReference storageRef = FirebaseStorage.getInstance().getReference();
                    StorageReference dateRef = storageRef.child(image_url);
                    dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri downloadUrl) {
                            Log.i("downloadUrl ::", downloadUrl.toString());
                            String video_url = downloadUrl.toString();

//                                Uri finalvideouri_1 = Uri.fromFile(new File(final_path1));

                            videoView.setVisibility(View.VISIBLE);
                            ExoPlayer player = new ExoPlayer.Builder(getApplicationContext()).build();
                            videoView.setPlayer(player);

                            ImageView btQuality= videoView.findViewById(R.id.bt_quality);
                            ImageView exo_pause= videoView.findViewById(R.id.exo_pause);
                            ImageView exo_play= videoView.findViewById(R.id.exo_play);
                            FrameLayout exo_playpause= videoView.findViewById(R.id.play_pause_layout);

                            btQuality.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {

                                    PopupMenu popup= new PopupMenu(getApplicationContext(),view);

                                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                                        @Override
                                        public boolean onMenuItemClick(MenuItem menuItem) {

                                            Toast.makeText(getApplicationContext(),"Clicked",Toast.LENGTH_LONG).show();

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
                            File cacheDirectory = new File(getApplicationContext().getCacheDir(), "exoplayer_cache");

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
                            videoView.requestFocus();
                            progressDialog_d.dismiss();
                        }
                    });
                }
                else {
                    imageView.setClipToOutline(true);
                    imageView.setVisibility(View.VISIBLE);
                    videoView.setVisibility(View.GONE);
                    if (!image_url.isEmpty()) {
                        Picasso.with(getApplicationContext())
                                .load(image_url)
                                .into(imageView);
                    }
                    progressDialog_d.dismiss();
                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }
    void share_data(){
        pd = new ProgressDialog(news_data.this);
        pd.setMessage("Sharing....");
        pd.show();
        String desc1 =desc.getText().toString();
        int length = countLines(desc1, 6);

        String title_ =  title.getText().toString();
        String time1 = time.getText().toString();
        String image_url1 = image_url;
        layoutToImage(title_,desc1,time1,image_url1,news_id, length,imageView);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.share_data, menu);
        return true;
    }

    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                this.finish();
                return true;
            case R.id.share_d:
                share_data();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public  int countLines(String str, int no_lines) {
        String[] lines = str.split("\r\n|\r|\n");
        int totalLength = 0;

        // Loop through the first 4 lines and calculate their total length
        if (lines.length  > no_lines) {
            for (int i = 0; i < Math.min(lines.length, 5); i++) {
                totalLength += lines[i].length();
            }
        }
        else{
            totalLength = 500;
        }


        return totalLength;
    }
    private  Bitmap addWaterMark(Bitmap src, Context context) {
        int w = src.getWidth();
        int h = src.getHeight();
        Bitmap result = Bitmap.createBitmap(w, h, src.getConfig());
        Canvas canvas = new Canvas(result);
        canvas.drawBitmap(src, 0, 0, null);
        int margin = 20;
//        Bitmap waterMark = BitmapFactory.decodeResource(context.getResources(), R.drawable.logo_wbg_edge);
//        int width_logo = (int)(w*0.15);
//        int height_logo = (int)(h*0.15);
//        waterMark = getResizedBitmap(waterMark, width_logo, height_logo);
        Paint paint = new Paint();
        paint.setColor(getResources().getColor(R.color.button_selectorcolor));
        paint.setTextSize(35);
        paint.setAntiAlias(true);

        canvas.drawText("జనంకోసం  జనంకోసం  జనంకోసం  జనంకోసం", w-600, h-margin, paint);

        return result;
    }
    public void layoutToImage( String title,String desc,String time1, String Image_url, String news_id , int desc_len_thresh, ImageView image_v) {

        LayoutInflater inflater = (LayoutInflater)   getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View itemView = inflater.inflate(R.layout.news_feed_card, null);
        TextView titleTextView = itemView.findViewById(R.id.newsTitle);
        titleTextView.setText(title);




        TextView descriptionTextView = itemView.findViewById(R.id.newsDescription);
        TextView time_news = itemView.findViewById(R.id.time_news);
        ImageView image = itemView.findViewById(R.id.newsImage);
        ImageView shareItem = itemView.findViewById(R.id.shareItem);
        LinearLayout tagline = itemView.findViewById(R.id.tagline);
        LikeButton like = itemView.findViewById(R.id.like);
        shareItem.setVisibility(View.GONE);
        like.setVisibility(View.GONE);
        tagline.setVisibility(View.VISIBLE);


        PlayerView playerView = itemView.findViewById(R.id.video_view);

        int maxLength = Math.min(title.length(), 10);
        String filename = title.substring(0, maxLength) + ".pdf";



        if (desc.length() <= desc_len_thresh) {
            descriptionTextView.setText(desc);

        }
        else{
            String sub = desc.substring(0, desc_len_thresh);
            descriptionTextView.setText(sub);
        }

        time_news.setText(time1);

        if (Image_url.contains(".mp4")) {
            image.setVisibility(View.GONE);
            playerView.setVisibility(View.VISIBLE);

        }

        else {
            playerView.setVisibility(View.GONE);
            image.setVisibility(View.VISIBLE);
            image.setClipToOutline(true);
            Bitmap bitmap1 = ((BitmapDrawable)image_v.getDrawable()).getBitmap();
            bitmap1 = addWaterMark(bitmap1, getApplicationContext());
            image.setImageBitmap(bitmap1);
        }


        itemView.setDrawingCacheEnabled(true);

        // this is the important code :)
        // Without it the view will have a dimension of 0,0 and the bitmap will be null
        itemView.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        itemView.layout(0, 0, itemView.getMeasuredWidth(), itemView.getMeasuredHeight());
        Bitmap bm = Bitmap.createBitmap(itemView.getMeasuredWidth(),
                itemView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bm);
        itemView.draw(canvas);

        Log.i("itemView ::", bm.toString());
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/jpeg");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        bm.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        File f = new File(getApplicationContext().getExternalCacheDir() + File.separator + "image.jpg");

        try {
            f.createNewFile();
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(bytes.toByteArray());
            if (news_id.isEmpty()) {
                String uid = UUID.randomUUID().toString();
                FirebaseAuth mauth = FirebaseAuth.getInstance();
                uid = "feed_" + uid;
                DatabaseReference mref2 = FirebaseDatabase.getInstance().getReference().child("janamkosam_feed").child(uid);
                mref2.child("title").setValue(title);
                mref2.child("time").setValue(time1);
                mref2.child("imageurl").setValue(Image_url);
                mref2.child("uid").setValue(mauth.getCurrentUser().getUid().toString());
                String finalUid = uid;

                mref2.child("description").setValue(desc).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        String share_link = "https://janamkosam.com/userapp?q=" + finalUid;
                        try {
                            if (!Image_url.contains(".mp4")) {

                                if (desc.length() <= desc_len_thresh) {
                                    sendImage(share_link, f);
                                } else {
                                    String sub = desc.substring(desc_len_thresh + 1, desc.length());
                                    sendPdf(share_link, filename, sub, time1);
                                }
                            } else {
                                pd.dismiss();
                                StorageReference storageRef = FirebaseStorage.getInstance().getReference();
                                StorageReference dateRef = storageRef.child(Image_url);
                                dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                    @Override
                                    public void onSuccess(Uri downloadUrl) {
                                        Log.i("downloadUrl ::", downloadUrl.toString());
                                        String video_url = downloadUrl.toString();
                                        NewsAdapter.downloadvideoa d = new NewsAdapter.downloadvideoa();
                                        String share_data = title + "\n\n" + desc + "\n" + time1 + "\n\n" + share_link;

                                        d.execute(video_url, share_data, "video.mp4");
                                    }
                                });


                            }
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                    }
                });

            } else {
                String share_link = "https://janamkosam.com/userapp?q=" + news_id;
                if (!Image_url.contains(".mp4")) {
                    if (desc.length() <= desc_len_thresh) {
                        sendImage(share_link, f);
                    } else {

                        String sub = desc.substring(desc_len_thresh + 1, desc.length());
                        sendPdf(share_link, filename, sub, time1);
                    }
                } else {
                    pd.dismiss();
                    StorageReference storageRef = FirebaseStorage.getInstance().getReference();
                    StorageReference dateRef = storageRef.child(Image_url);
                    dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri downloadUrl) {
                            Log.i("downloadUrl ::", downloadUrl.toString());
                            String video_url = downloadUrl.toString();
                            NewsAdapter.downloadvideoa d = new NewsAdapter.downloadvideoa();
                            String share_data = title + "\n\n" + desc + "\n" + time1 + "\n\n" + share_link;

                            d.execute(video_url, share_data, "video.mp4");
                        }
                    });


                }
            }
        } catch (IOException e) {
            e.printStackTrace();

        }


    }


    public void sendImage(String share_data, File f) throws FileNotFoundException {
        try {

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Janam Kosam");
            shareIntent.putExtra(android.content.Intent.EXTRA_TITLE, "Janam Kosam");
            // Generate a content URI for the thumbnail file using FileProvider
            Uri thumbnailUri = FileProvider.getUriForFile(getApplicationContext(), "com.userapp.janamkosam", f);
            shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);
            // Add the thumbnail as an extra to the shareIntent
            shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(Intent.createChooser(shareIntent, "Share Image"));
            pd.dismiss();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Document add_pages(Document document, String[] batches, String time_news) throws IOException, DocumentException {

        for (int i = 0; i < batches.length; i++) {
            String each_page_str = batches[i];
//            Log.i("batches ::", each_page_str);
            LayoutInflater inflater = (LayoutInflater)   getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View itemView = inflater.inflate(R.layout.pdf_text_layout, null);
            TextView descriptionTextView = itemView.findViewById(R.id.newsDescription);
            TextView time = itemView.findViewById(R.id.time_news);
            descriptionTextView.setText(each_page_str);
            time.setText(time_news);
            itemView.setDrawingCacheEnabled(true);

            // this is the important code :)
            // Without it the view will have a dimension of 0,0 and the bitmap will be null
            itemView.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            itemView.layout(0, 0, itemView.getMeasuredWidth(), itemView.getMeasuredHeight());
            Bitmap bm = Bitmap.createBitmap(itemView.getMeasuredWidth(),
                    itemView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bm);
            itemView.draw(canvas);
            ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.PNG, 100, stream3);
            Image img1 = Image.getInstance(stream3.toByteArray());
            float scaler1 = ((document.getPageSize().getWidth() - document.leftMargin()
                    - document.rightMargin() - 0) / img1.getWidth()) * 100;
            img1.scalePercent(scaler1);
            img1.setAlignment(Image.ALIGN_CENTER | Image.ALIGN_TOP);

            document.add(img1);
        }
        return document;
    }
    private String[] splitStringIntoBatches(String input, int batchSize) {

        LayoutInflater inflater = (LayoutInflater)  getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View itemView = inflater.inflate(R.layout.pdf_text_layout, null);
        TextView textView = itemView.findViewById(R.id.newsDescription);

        itemView.setDrawingCacheEnabled(true);

        // this is the important code :)
        // Without it the view will have a dimension of 0,0 and the bitmap will be null
        itemView.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        itemView.layout(0, 0, itemView.getMeasuredWidth(), itemView.getMeasuredHeight());

        // Get the text from the TextView
        textView.setText(input);

        Layout layout = textView.getLayout();

        // Get the number of lines in the TextView
        int lineCount = layout.getLineCount();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lineCount; i++) {
            int start = layout.getLineStart(i);
            int end = layout.getLineEnd(i);

            // Extract the text for the current line
            String line = textView.getText().toString().substring(start, end);

            // Do something with each line, for example, print it to the log
            // or append it to a StringBuilder
            result.append(line).append("!");
        }
        String fullText = result.toString();
        String[] lines = fullText.split("!");

        int numberOfBatches = (int) Math.ceil((double) lines.length / batchSize);
        String[] batches = new String[numberOfBatches];

        for (int i = 0; i < numberOfBatches; i++) {
            int start = i * batchSize;
            int end = Math.min((i + 1) * batchSize, lines.length);
            batches[i] = String.join("\n", Arrays.copyOfRange(lines, start, end));
        }

        return batches;
    }
    public void sendPdf(String share_data, String filename, String desc, String time_news) throws FileNotFoundException {
        try {

            Document document = new Document();
            File cacheDirectory = new File(getApplicationContext().getExternalCacheDir(), "/"+filename+".pdf");


            PdfWriter.getInstance(document, new FileOutputStream(cacheDirectory)); //  Change pdf's name.
            document.open();
            Image img = Image.getInstance(getApplicationContext().getExternalCacheDir()  + File.separator + "image.jpg");
            float widthRatio = document.getPageSize().getWidth() / img.getWidth();
            float heightRatio = document.getPageSize().getHeight() / img.getHeight();
            float scaler = Math.min(widthRatio, heightRatio) * 100;
            img.scalePercent(scaler);
            img.setAlignment(Image.ALIGN_CENTER | Image.ALIGN_TOP);

            document.add(img);
            String[] batches = splitStringIntoBatches(desc,20);
//
            document = add_pages(document, batches, time_news);

            // Specify font and size
//            BaseFont baseFont = BaseFont.createFont(BaseFont., BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
//            Font font = new Font(baseFont, 15);
//
//            // Split the input text into chunks or use any logic you need
//            String[] textChunks = desc.split("\n");
//
//            for (String chunk : textChunks) {
//                // Calculate the width of the text in points
//                float textWidth = font.getCalculatedBaseFont(true).getWidthPoint(chunk, font.getSize());
//
//                // Check if adding the current text would exceed the page width
//                if (textWidth > document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin()) {
//                    document.newPage(); // Start a new page if necessary
//                }
//
//                document.add(new Paragraph(chunk, font));
//            }
            document.close();

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Janam Kosam");
            shareIntent.putExtra(android.content.Intent.EXTRA_TITLE, "Janam Kosam");
            // Generate a content URI for the thumbnail file using FileProvider
            Uri thumbnailUri = FileProvider.getUriForFile(getApplicationContext(), "com.userapp.janamkosam", cacheDirectory);
            shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);
            // Add the thumbnail as an extra to the shareIntent
            shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//            pd.dismiss();
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(Intent.createChooser(shareIntent, "Share"));
            pd.dismiss();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
