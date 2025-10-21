package com.userapp.janamkosam;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;


/**
 * A simple {@link Fragment} subclass.
 */
public class about_us extends Fragment {

    public about_us() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        Context mc = getActivity();
        ActionBar actionBar = ((AppCompatActivity) mc).getSupportActionBar();
        if(actionBar!=null) {
            TextView tv = new TextView(mc);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT, // Width of TextView
                    ActionBar.LayoutParams.WRAP_CONTENT); // Height of TextView

            tv.setLayoutParams(lp);
            tv.setText("About Us");
            Typeface typeface = Typeface.createFromAsset(mc.getAssets(), "fonts/title3.ttf");
            tv.setTypeface(typeface);
//                tv.setGravity(Gravity.CENTER);
            tv.setTextColor(getResources().getColor(R.color.titleColor));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);

            actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
            actionBar.setCustomView(tv);

            actionBar.setElevation(0);
        }
        return inflater.inflate(R.layout.fragment_about_us, container, false);
    }
}
