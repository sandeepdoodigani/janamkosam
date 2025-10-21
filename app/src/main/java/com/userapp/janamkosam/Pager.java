package com.userapp.janamkosam;

//import android.support.v4.app.Fragment;
//import android.support.v4.app.FragmentManager;
//import android.support.v4.app.FragmentStatePagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;


/**
 * Created by Abhishek on 01-09-2016.
 */
public class Pager extends FragmentStatePagerAdapter {
   FragmentManager mf;
    int mtabcount;

    public Pager(FragmentManager fm, int tabcount) {

        super(fm);
        mtabcount=tabcount;
    }

    @Override
    public Fragment getItem(int position) {
        switch (position){
            case 0: return new ActiveComplaints();
            case 1: return new ViewStatus();

            default:return null;
        }

    }

    @Override
    public int getCount() {
        return mtabcount;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        switch (position){
            case 0:

                return "Active Posts";
            case 1:

                return "View Your Posts";


            default:return null;
        }


    }
}
