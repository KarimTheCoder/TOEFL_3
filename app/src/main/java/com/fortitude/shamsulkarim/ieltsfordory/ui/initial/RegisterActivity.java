package com.fortitude.shamsulkarim.ieltsfordory.ui.initial;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener{



    EditText registerEmail, registerPassword, registerName;
    TextView haveAnAccount;
    String name;
    Button signUp;
    ProgressDialog progressDialog;
    FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_register);

        firebaseAuth = FirebaseAuth.getInstance();
        progressDialog  = new ProgressDialog(this);

        if(firebaseAuth.getCurrentUser() != null){

            startActivity(new Intent(this, MainActivity.class));
        }




        registerName = (EditText)findViewById(R.id.register_name);
        registerEmail = (EditText)findViewById(R.id.register_email);
        registerPassword = (EditText)findViewById(R.id.register_password);
        haveAnAccount = (TextView)findViewById(R.id.haveAnAccount);
        signUp = (Button)findViewById(R.id.signup);

        signUp.setOnClickListener(this);
        haveAnAccount.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {


        if(view == signUp){
            signUp();

        }

        if(view == haveAnAccount){

            startActivity(new Intent(this, SignInActivity.class));

        }

    }


    private void signUp(){

        name = this.registerName.getText().toString().trim();
        String email= this.registerEmail.getText().toString().trim();
        String password = this.registerPassword.getText().toString().trim();

        if(TextUtils.isEmpty(name)){

            Toast.makeText(this, "Enter name please",Toast.LENGTH_SHORT).show();
            return;
        }

        if(TextUtils.isEmpty(email)){

            Toast.makeText(this, "Enter email please",Toast.LENGTH_SHORT).show();
            return;
        }

        if(TextUtils.isEmpty(password)){

            Toast.makeText(this, "Enter password please",Toast.LENGTH_SHORT).show();
            return;
        }


        //sp.edit().putString("userName",name).apply();
        progressDialog.setMessage("You are signing up...");
        progressDialog.show();


        firebaseAuth.createUserWithEmailAndPassword(email,password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressDialog.dismiss();
                        if (task.isSuccessful()){


                            Toast.makeText(RegisterActivity.this,"Registered successfully", Toast.LENGTH_SHORT).show();
                            finish();
                            startActivity(new Intent(RegisterActivity.this, MainActivity.class));

                        }else{

                            Toast.makeText(RegisterActivity.this,"Registration failed", Toast.LENGTH_SHORT).show();


                        }
                    }
                });



    }
}
