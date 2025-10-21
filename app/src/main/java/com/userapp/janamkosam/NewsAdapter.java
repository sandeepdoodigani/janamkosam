package com.userapp.janamkosam;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.ContactsContract;
import android.text.Html;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.core.text.HtmlCompat;
import androidx.media3.common.MediaItem;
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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StreamDownloadTask;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.like.LikeButton;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static androidx.constraintlayout.widget.Constraints.TAG;
import static com.userapp.janamkosam.ActiveComplaints.simpleCache;
import static com.userapp.janamkosam.NewsFeed.getTimeAgo;



public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {
    private List<NewsItem> newsList;
    static Context mc;
    ProgressDialog pd ;

    public NewsAdapter(List<NewsItem> newsList, Context mc) {
        this.newsList = newsList;
        this.mc = mc;
    }

    @Override
    public NewsViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.news_feed_card, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(NewsViewHolder holder, int position) {
        NewsItem newsItem = newsList.get(position);
        holder.bind(newsItem);
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    public class NewsViewHolder extends RecyclerView.ViewHolder {
        private TextView titleTextView;
        private TextView descriptionTextView;
        private TextView time_news;
        private ImageView image;
        private ImageView shareItem;
        private  PlayerView playerView;
        View each_item;


        public NewsViewHolder(View itemView) {
            super(itemView);
            each_item = itemView;
            titleTextView = itemView.findViewById(R.id.newsTitle);
            descriptionTextView = itemView.findViewById(R.id.newsDescription);
            time_news = itemView.findViewById(R.id.time_news);
            image = itemView.findViewById(R.id.newsImage);
            shareItem = itemView.findViewById(R.id.shareItem);
            playerView = itemView.findViewById(R.id.video_view);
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
                totalLength = str.length();
            }

            return totalLength;
        }
        private String getCollapsedText(String fullText) {
            // You can customize this method to show a specific number of lines in the collapsed state
            String[] lines = fullText.split("\n");
            StringBuilder collapsedText = new StringBuilder();
            for (int i = 0; i < Math.min(4, lines.length); i++) {
                collapsedText.append(lines[i]).append("\n");
            }
            return collapsedText.toString().trim();
        }
        public void bind(NewsItem newsItem)  {

            shareItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pd = new ProgressDialog(mc);
                    pd.setMessage("Sharing....");
                    pd.show();
                    String desc = newsItem.getDescription();
                    int length = 500;

                    String title_ =  newsItem.getTitle().substring(0, Math.min(newsItem.getTitle().length(), 30));
                    layoutToImage(newsItem, length,image);
                }
            });
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    String news_id = newsItem.getKey();
                    if (news_id.isEmpty()){
                        String uid = UUID.randomUUID().toString();
                        FirebaseAuth mauth = FirebaseAuth.getInstance();
                        uid = "feed_"+uid;
                        DatabaseReference mref2 = FirebaseDatabase.getInstance().getReference().child("janamkosam_feed").child(uid);
                        mref2.child("title").setValue(newsItem.getTitle());
                        mref2.child("time").setValue(newsItem.getTime());
                        mref2.child("imageurl").setValue(newsItem.getImageurl());
                        mref2.child("uid").setValue(mauth.getCurrentUser().getUid().toString());
                        String finalUid = uid;
                        mref2.child("description").setValue(newsItem.getDescription().replace("nbsp;", "").replace("&amp;", "")).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                Intent i = new Intent(mc, news_data.class);
                                i.putExtra("news_id",finalUid);
                                mc.startActivity(i);
                            }
                        });

                    }
                    else {
                        Intent i = new Intent(mc, news_data.class);
                        i.putExtra("news_id",news_id);
                        mc.startActivity(i);
                    }

                }
            });
            titleTextView.setText(newsItem.getTitle());


            String desc = newsItem.getDescription();


            String resultString = desc.replace("nbsp;", "");
            resultString = resultString.replace("&amp;", "");
            Spanned spanned = HtmlCompat.fromHtml(resultString, HtmlCompat.FROM_HTML_MODE_LEGACY);
            int length = countLines(resultString, 5);


            if (resultString.length() > 350) {
                String sub = resultString.substring(0, 350);

                descriptionTextView.setText(Html.fromHtml(sub + "<font color='#9F59FA'> Read More...</font>"));


            } else {
                descriptionTextView.setText(spanned);

            }

            String dateString = newsItem.getTime();
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);
                Date date = inputFormat.parse(dateString);
                dateString = getTimeAgo(date);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            time_news.setText(dateString);

            String Image_url = newsItem.getImageurl();

            if (Image_url!=null && Image_url.contains(".mp4")) {
                image.setVisibility(View.GONE);
                playerView.setVisibility(View.VISIBLE);
                StorageReference storageRef = FirebaseStorage.getInstance().getReference();
                StorageReference dateRef = storageRef.child(Image_url);
                dateRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri downloadUrl) {
                        Log.i("downloadUrl ::", downloadUrl.toString());


                        ExoPlayer player = new ExoPlayer.Builder(mc).build();
                        playerView.setPlayer(player);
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
                    }
                });
            }
            else {
                playerView.setVisibility(View.GONE);
                image.setVisibility(View.VISIBLE);
                image.setClipToOutline(true);
                if (!TextUtils.isEmpty(Image_url)) {
                    Picasso.with(mc)
                            .load(Image_url)
                            .into(image);
                }
            }
        }
    }
    public static Bitmap getResizedBitmap(Bitmap image, int bitmapWidth, int bitmapHeight) {
        return Bitmap.createScaledBitmap(image, bitmapWidth, bitmapHeight, true);
    }
    private static String[] splitStringIntoBatches(String input, int batchSize) {

        LayoutInflater inflater = (LayoutInflater)   mc.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
    private static Bitmap addWaterMark(Bitmap src, Context context) {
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
        paint.setColor(mc.getResources().getColor(R.color.button_selectorcolor));
        paint.setTextSize(35);
        paint.setAntiAlias(true);

        canvas.drawText("జనంకోసం  జనంకోసం  జనంకోసం  జనంకోసం", 20, h-margin, paint);

        return result;
    }
        public void layoutToImage( NewsItem newsItem, int desc_len_thresh, ImageView image_v) {

        LayoutInflater inflater = (LayoutInflater)   mc.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View itemView = inflater.inflate(R.layout.news_feed_card, null);

        String title = newsItem.getTitle();
        int maxLength = Math.min(title.length(), 10);
        String filename = title.substring(0, maxLength) + ".pdf";


        TextView titleTextView = itemView.findViewById(R.id.newsTitle);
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
            titleTextView.setText(newsItem.getTitle());

            String desc = newsItem.getDescription().replace("nbsp;", "").replace("&amp;", "");


            if (desc.length() <= desc_len_thresh) {
                descriptionTextView.setText(desc);

            }
            else{
                String sub = desc.substring(0, desc_len_thresh);
                descriptionTextView.setText(sub);
            }

            time_news.setText(newsItem.getTime().replace("+0530",""));

            String Image_url = newsItem.getImageurl();

            if  (Image_url.contains(".mp4")) {
                    image.setVisibility(View.GONE);
                    playerView.setVisibility(View.VISIBLE);
                }

            else {
                playerView.setVisibility(View.GONE);
                image.setVisibility(View.VISIBLE);
                image.setClipToOutline(true);
                Bitmap bitmap1 = ((BitmapDrawable)image_v.getDrawable()).getBitmap();
                bitmap1 = addWaterMark(bitmap1, mc);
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
            String news_id = newsItem.getKey();
            File f = new File(mc.getExternalCacheDir() + File.separator + "image.jpg");

            try {
                f.createNewFile();
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bytes.toByteArray());
                if (news_id.isEmpty()) {
                    String uid = UUID.randomUUID().toString();
                    FirebaseAuth mauth = FirebaseAuth.getInstance();
                    uid = "feed_" + uid;
                    DatabaseReference mref2 = FirebaseDatabase.getInstance().getReference().child("janamkosam_feed").child(uid);
                    mref2.child("title").setValue(newsItem.getTitle());
                    mref2.child("time").setValue(newsItem.getTime());
                    mref2.child("imageurl").setValue(newsItem.getImageurl());
                    mref2.child("uid").setValue(mauth.getCurrentUser().getUid().toString());
                    String finalUid = uid;

                    mref2.child("description").setValue(newsItem.getDescription()).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            String share_link = "https://janamkosam.com/userapp?q=" + finalUid;
                            try {
                                if (!Image_url.contains(".mp4")) {

                                    if (desc.length() <= desc_len_thresh) {
                                        sendImage(share_link, f);
                                    } else {
                                        String sub = desc.substring(desc_len_thresh + 1, desc.length());
                                        sendPdf(share_link, filename, sub, newsItem.getTime());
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
                                            downloadvideoa d = new downloadvideoa();
                                            String share_data = newsItem.getTitle() + "\n\n" + newsItem.getDescription() + "\n" + newsItem.getTime() + "\n\n" + share_link;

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
                            sendPdf(share_link, filename, sub, newsItem.getTime());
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
                                downloadvideoa d = new downloadvideoa();
                                String share_data = newsItem.getTitle() + "\n\n" + newsItem.getDescription() + "\n" + newsItem.getTime() + "\n\n" + share_link;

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
            Uri thumbnailUri = FileProvider.getUriForFile(mc, "com.userapp.janamkosam", f);
            shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);
            // Add the thumbnail as an extra to the shareIntent
            shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            mc.startActivity(Intent.createChooser(shareIntent, "Share Image"));
            pd.dismiss();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Document add_pages(Document document, String[] batches, String time_news) throws IOException, DocumentException {

        for (int i = 0; i < batches.length; i++) {
            String each_page_str = batches[i];
//            Log.i("batches ::", each_page_str);
            LayoutInflater inflater = (LayoutInflater)   mc.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
    public void sendPdf(String share_data, String filename, String desc, String time_news) throws FileNotFoundException {
        try {

            Document document = new Document();
            File cacheDirectory = new File(mc.getExternalCacheDir(), "/"+filename+".pdf");


            PdfWriter.getInstance(document, new FileOutputStream(cacheDirectory)); //  Change pdf's name.
            document.open();
            Image img = Image.getInstance(mc.getExternalCacheDir()  + File.separator + "image.jpg");
//            float scaler = ((document.getPageSize().getWidth()) / img.getWidth()) * 100;
////            Bitmap resized = Bitmap.createScaledBitmap(yourBitmap, newWidth, newHeight, true);
//
//            img.scalePercent(scaler);
            float widthRatio = document.getPageSize().getWidth() / img.getWidth();
            float heightRatio = document.getPageSize().getHeight() / img.getHeight();
            float scaler = Math.min(widthRatio, heightRatio) * 100;
            img.scalePercent(scaler);
            img.setAlignment(Image.ALIGN_CENTER | Image.ALIGN_MIDDLE);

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
            Uri thumbnailUri = FileProvider.getUriForFile(mc, "com.userapp.janamkosam", cacheDirectory);
            shareIntent.putExtra(Intent.EXTRA_TEXT, share_data);
            // Add the thumbnail as an extra to the shareIntent
            shareIntent.putExtra(Intent.EXTRA_STREAM, thumbnailUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//            pd.dismiss();
            mc.startActivity(Intent.createChooser(shareIntent, "Share"));
            pd.dismiss();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class downloadvideoa extends AsyncTask<String, Void, File> {
        String share_data = "";
        String filename = "";
        ProgressDialog progressDialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(mc);
            progressDialog.setMessage("Sharing...");
            progressDialog.show();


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

    }
}
