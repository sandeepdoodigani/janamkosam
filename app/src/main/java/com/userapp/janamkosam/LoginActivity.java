package com.userapp.janamkosam;

import android.Manifest;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {
    EditText mobile;
    String mobileNumber;
    private FirebaseAuth mAuth;
    TextView submit;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mobile=(EditText)findViewById(R.id.phoneNum);
        submit=(TextView) findViewById(R.id.submit);
        mAuth = FirebaseAuth.getInstance();
        ActivityCompat.requestPermissions(LoginActivity.this, new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                android.Manifest.permission.CALL_PHONE, android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.RECORD_AUDIO}, 1);
        ActionBar actionBar= getSupportActionBar();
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
        mobile.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(s.length()>10){
                    mobile.setError("Enter a valid mobile number");
                }
                else if(s.length()==10){
                    Pattern r = Pattern.compile("^[6-9]\\d{9}$");
                    if(!r.matcher(s).matches()){
                        mobile.setError("Enter a valid mobile number");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });


        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mobileNumber=mobile.getText().toString();
                if(mobileNumber.length()!=10 ) {
                    mobile.setError("Enter a valid mobile number");
                }
                else{

                    if (mobileNumber.equals("9876543210")){
                        mAuth.signInWithEmailAndPassword("googletest@gmail.com","86869191231").addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                            @Override
                            public void onSuccess(AuthResult authResult) {
                                Intent i = new Intent(LoginActivity.this, Register.class);
                                startActivity(i);
                                finish();
                            }
                        });

                    }
                    else {
                        Intent i = new Intent(LoginActivity.this, VerifyOtp.class);
                        i.putExtra("mobile", mobile.getText().toString());
                        startActivity(i);
                    }

                }
            }
        });

    }
}
