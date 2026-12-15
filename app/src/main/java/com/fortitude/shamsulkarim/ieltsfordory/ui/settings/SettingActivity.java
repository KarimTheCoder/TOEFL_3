package com.fortitude.shamsulkarim.ieltsfordory.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.fortitude.shamsulkarim.ieltsfordory.adapters.LanguageAdapter;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utils.ConnectivityHelper;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.kyleduo.switchbutton.SwitchButton;
import com.yarolegovich.lovelydialog.LovelyStandardDialog;

import java.util.ArrayList;
import java.util.List;

import mehdi.sakout.fancybuttons.FancyButton;

public class SettingActivity extends AppCompatActivity implements View.OnClickListener {


    private BeginnerWordDatabase beginnerDatabase;
    private IntermediatewordDatabase intermediateDatabase;
    private AdvancedWordDatabase advanceDatabase;
    private static String ADVANCE_FAVORITE,ADVANCE_LEARNED, BEGINNER_FAVORITE, BEGINNER_LEARNED,INTERMEDIATE_FAVORITE,INTERMEDIATE_LEARNED, USER_NAME;
    private List<Integer> savedBeginnerFav, savedAdvanceFav,savedIntermediateFav;

    private Toolbar  toolbar;
    private FancyButton save;
    private Spinner wps, rps,imageQualitySpinner;
    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private int wordsPerSession,repeatationPerSession;
    private SharedPreferences sp;
    private SwitchButton soundSwitch;
    private boolean switchState = true;
    private ProgressBar progressBar;
    private CardView privacyPolicyCard;
    private CardView deleteAccountCard;

    // google sign in
    private static final String TAG = "GoogleActivity";
    private static final int RC_SIGN_IN = 9001;

    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private FancyButton signIn;

    private TextView userName, userDetail;
    // firebase database
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference ref;
    private int isPrevUser = 0;
    private boolean connected;

    private ActivityResultLauncher<Intent> activityResultLauncher;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_setting);

        recyclerView = findViewById(R.id.choose_language_setting);
        adapter = new LanguageAdapter();
        layoutManager = new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);
        privacyPolicyCard = findViewById(R.id.privacy_policy_card);
        privacyPolicyCard.setOnClickListener(this);
        deleteAccountCard = findViewById(R.id.delete_account_card);
        deleteAccountCard.setOnClickListener(this);



        progressBar =  findViewById(R.id.progressbar);
        progressBar.setVisibility(View.INVISIBLE);

        initialization();
        setSpinner();

        soundSwitch = (SwitchButton) findViewById(R.id.sound_switch);
        soundSwitch.setOnClickListener(this);

        switchState = sp.getBoolean("soundState", true);

        soundSwitch.setChecked(switchState);

        imageQualitySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int i, long id) {


                if(i == 0){



                    sp.edit().putInt("imageQuality",0).apply();


                }if( i == 1){




                    sp.edit().putInt("imageQuality",1).apply();
                }
                if(i == 2) {


                    sp.edit().putInt("imageQuality",2).apply();
                }



            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });



        wps.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {




                if(i == 0){


                    wordsPerSession = 5;
                    sp.edit().putInt("wordsPerSession",wordsPerSession).apply();


                }if( i == 1){


                    wordsPerSession = 4;

                    sp.edit().putInt("wordsPerSession",wordsPerSession).apply();
                }
                if(i == 2) {


                    wordsPerSession = 3;
                    sp.edit().putInt("wordsPerSession",wordsPerSession).apply();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        rps.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {




                if(i == 0){


                    repeatationPerSession = 5;
                    sp.edit().putInt("repeatationPerSession",repeatationPerSession).apply();


                }if( i == 1){


                    repeatationPerSession = 4;
                    sp.edit().putInt("repeatationPerSession",repeatationPerSession).apply();
                }if( i == 2){


                    repeatationPerSession = 3;
                    sp.edit().putInt("repeatationPerSession",repeatationPerSession).apply();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if(mAuth.getCurrentUser() != null && connected){

            ref.child(mAuth.getCurrentUser().getUid()).addChildEventListener(new ChildEventListener() {


                @Override
                public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                }

                @Override
                public void onChildChanged(DataSnapshot dataSnapshot, String s) {

//                if(dataSnapshot.exists()) {
                    String data = dataSnapshot.getValue(String.class);
                    String key  = dataSnapshot.getKey();

                   // Toast.makeText(getApplicationContext(),key+" "+ data, Toast.LENGTH_SHORT).show();

                    // if key equals to favorite
                    if( key.equalsIgnoreCase("advanceFavCount") || key.equalsIgnoreCase("intermediateFavCount") || key.equalsIgnoreCase("beginnerFavCount")){

                        syncDatabasesIfFavDataChanged(data, key);

                    }


                    //if key equals to learned

                    if(key.equalsIgnoreCase("advanceLearnedCount") || key.equalsIgnoreCase("intermediateLearnedCount") || key.equalsIgnoreCase("beginnerLearnedCount")){

                        syncSPIfLearnedDataChanged(data, key);
                    }




                }

                @Override
                public void onChildRemoved(DataSnapshot dataSnapshot) {


                }

                @Override
                public void onChildMoved(DataSnapshot dataSnapshot, String s) {



                }

                @Override
                public void onCancelled(DatabaseError databaseError) {


                }
            });
        }


        activityResultLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        new ActivityResultCallback<ActivityResult>() {
                            @Override
                            public void onActivityResult(ActivityResult result) {
                                authenticateGoogleSignIn(result.getData());
                            }
                        }
                );


    }


    private void initialization(){

        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        toolbar = (Toolbar)findViewById(R.id.ns_toolbar);
        save = (FancyButton)findViewById(R.id.ns_save);
        wps = (Spinner)findViewById(R.id.wps_spinner);
        rps = (Spinner)findViewById(R.id.rps_spinner);
        imageQualitySpinner = (Spinner)findViewById(R.id.image_quality_spinner);
        toolbar.setTitle("Settings");
        ///---------------


        // Checking Network Connection

        try{

            connected = ConnectivityHelper.isConnectedToNetwork(this);
        }catch (NullPointerException n){
            Toast.makeText(this,"Connection failure", Toast.LENGTH_SHORT).show();

        }


        signIn = (FancyButton)findViewById(R.id.ns_sign_in);
        userName = (TextView)findViewById(R.id.ns_username);
        userDetail = (TextView)findViewById(R.id.user_detail);

        //Firebase and Google Sign-In
        // [START config_signin]
        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        // [END config_signin]
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        mAuth = FirebaseAuth.getInstance();
        firebaseDatabase = FirebaseDatabase.getInstance();
        ref = firebaseDatabase.getReference();

        //database
        beginnerDatabase = new BeginnerWordDatabase(this);
        advanceDatabase = new AdvancedWordDatabase(this);
        intermediateDatabase = new IntermediatewordDatabase(this);


        save.setOnClickListener(this);
        signIn.setOnClickListener(this);


    }

//    @Override
    public void onClick(View v) {
//
        if(v == soundSwitch){

            if(switchState){
                switchState = false;
                sp.edit().putBoolean("soundState",false).apply();
            }else {
                switchState = true;
                sp.edit().putBoolean("soundState",true).apply();
            }

        }

        if( v == signIn){

            if( mAuth.getCurrentUser() == null){

                signIn();
            }else {
                signOut();
            }

        }


        if( v == save){

            finish();
            startActivity(new Intent(this, MainActivity.class));
        }

        if( v == privacyPolicyCard){

            Uri appUrl = Uri.parse("https://banglish1.wixsite.com/fortitude");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);

        }

        if (v == deleteAccountCard) {
            confirmDeleteAccount();
        }
    }

    private void confirmDeleteAccount() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Sign in first, then you can delete the account", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete account")
                .setMessage("This deletes your sign-in account and the progress stored with it. Words saved on this device stay on the device. This cannot be undone.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .show();
    }

    private void deleteAccount() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Sign in first, then you can delete the account", Toast.LENGTH_LONG).show();
            return;
        }

        progressCompleted(false);
        String uid = user.getUid();
        OnCompleteListener<Void> deleteUser = task -> {
            progressCompleted(true);
            if (!task.isSuccessful()) {
                if (task.getException() instanceof FirebaseAuthRecentLoginRequiredException) {
                    Toast.makeText(this, "Sign in again, then delete the account", Toast.LENGTH_LONG).show();
                    signIn();
                } else {
                    Toast.makeText(this, "Could not delete the account", Toast.LENGTH_LONG).show();
                }
                return;
            }
            signOut();
            Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
        };

        if (ref != null) {
            ref.child(uid).removeValue().addOnCompleteListener(removeTask ->
                    user.delete().addOnCompleteListener(deleteUser));
        } else {
            user.delete().addOnCompleteListener(deleteUser);
        }
    }

    private void signIn() {

        if(connected){

            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            Toast.makeText(this,"Signing in initiated",Toast.LENGTH_SHORT).show();

            activityResultLauncher.launch(signInIntent);

            //startActivityForResult(signInIntent, RC_SIGN_IN);
        }else {

            Toast.makeText(this,"Please connect to the internet",Toast.LENGTH_SHORT).show();
        }

    }
    private void signOut() {
        // Firebase sign out
        mAuth.signOut();

        // Google sign out
        mGoogleSignInClient.signOut().addOnCompleteListener(this,
                new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        updateUI(null);
                    }
                });
    }

    private void updateUI(FirebaseUser user) {


        if( user != null){

            userName.setText(user.getDisplayName());
            sp.edit().putString("userName",user.getDisplayName()).apply();
            userDetail.setText(user.getEmail());
            signIn.setText("Sign out");



        }else {
            userName.setText("");
            userDetail.setText("Sign in to save your progress");
            signIn.setText("Sing in");
        }
        //  hideProgressDialog();
//        if (user != null) {
//            mStatusTextView.setText(getString(R.string.google_status_fmt, user.getEmail()));
//            mDetailTextView.setText(getString(R.string.firebase_status_fmt, user.getUid()));
//
//            findViewById(R.id.sign_in_button).setVisibility(View.GONE);
//            findViewById(R.id.sign_out_and_disconnect).setVisibility(View.VISIBLE);
//        } else {
//            mStatusTextView.setText(R.string.signed_out);
//            mDetailTextView.setText(null);
//
//            findViewById(R.id.sign_in_button).setVisibility(View.VISIBLE);
//            findViewById(R.id.sign_out_and_disconnect).setVisibility(View.GONE);
//        }
    }


    private void setSpinner(){

        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);


        if(!sp.contains("imageQuality")){
            sp.edit().putInt("imageQuality",1).apply();
        }

        int imageQualityInt = sp.getInt("imageQuality",1);

        imageQualitySpinner.setSelection(imageQualityInt);



        if(!sp.contains("wordsPerSession")){

            sp.edit().putInt("wordsPerSession",5).apply();
            wordsPerSession = 5;
        }else {

            wordsPerSession = sp.getInt("wordsPerSession",5);

        }
        if(!sp.contains("repeatationPerSession")){

            sp.edit().putInt("repeatationPerSession",5).apply();
            repeatationPerSession = 5;
        }else {

            repeatationPerSession = sp.getInt("repeatationPerSession",5);

        }



        if(repeatationPerSession == 5){


            rps.setSelection(0);
        }
        else if(repeatationPerSession == 4){


            rps.setSelection(1);
        }else {

            rps.setSelection(2);

        }

        if(wordsPerSession == 5){


            wps.setSelection(0);
        }
        else if(wordsPerSession == 4){


            wps.setSelection(1);
        }else {

            wps.setSelection(2);

        }

        int i = sp.getInt("language",0);

        if( i == 0){
//
//            spanishFlag.setImageResource(R.drawable.spanish_flag);
//            englishFlag.setImageResource(R.drawable.english_flag_selected);
//
//            spanishText.setTypeface(null, Typeface.NORMAL);
//            englishText.setTypeface(null, Typeface.BOLD);

        }

        if( i == 1){

//            spanishFlag.setImageResource(R.drawable.spanish_flag_selected);
//            englishFlag.setImageResource(R.drawable.english_flag);
//
//
//            spanishText.setTypeface(null, Typeface.BOLD);
//            englishText.setTypeface(null, Typeface.NORMAL);

        }



    }

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        if (mAuth.getCurrentUser() !=null){
            FirebaseUser currentUser = mAuth.getCurrentUser();
            updateUI(currentUser);
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //Toast.makeText(getApplicationContext(), "On activity result",Toast.LENGTH_SHORT).show();

        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);

//        if (requestCode == RC_SIGN_IN) {
//            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
//            try {
//                // Google Sign In was successful, authenticate with Firebase
//                GoogleSignInAccount account = task.getResult(ApiException.class);
//                firebaseAuthWithGoogle(account);
//                //progressDialog.show();
//                progressCompleted(false);
//               // Toast.makeText(getApplicationContext(), "On activity result success",Toast.LENGTH_SHORT).show();
//            } catch (ApiException e) {
//                // Google Sign In failed, update UI appropriately
//                Log.w(TAG, "Google sign in failed", e);
//              //  Toast.makeText(getApplicationContext(), "On activity result failed",Toast.LENGTH_SHORT).show();
//                // [START_EXCLUDE]
//                updateUI(null);
//                // [END_EXCLUDE]
//            }
//        }
    }

    private void askToSync(){

        if(!SettingActivity.this.isFinishing()){
            new LovelyStandardDialog(this)
                    .setIcon(R.drawable.data_found)
                    .setTitle("Found saved progress!")
                    .setMessage("Do you want to sync the progress?")
                    .setPositiveButton(android.R.string.ok, v -> syncSQL())
                    .setNegativeButton(android.R.string.no, v -> progressCompleted(true))
                    .show();
        }


    }


    public void getFirebase(){

        //Toast.makeText(NewSettingActivity.this,"get firebase",Toast.LENGTH_LONG).show();

        try{
            ref.child(mAuth.getCurrentUser().getUid()).addChildEventListener(new ChildEventListener() {

                int i = 0;
                String[] strData = new String[7];
                Boolean askOnce = false;

                @Override
                public void onChildAdded(DataSnapshot dataSnapshot, String s) {



                    if(dataSnapshot.exists() &&  i == 6){

                        //progressDialog.cancel();
                        progressCompleted(false);
                        askOnce = true;
                        askToSync();

                    }else {
                        //Toast.makeText(getApplicationContext(),"new user",Toast.LENGTH_LONG).show();
                    }


                    // getting data

                    String state = dataSnapshot.getValue(String.class);

                    strData[i] = state;


                    if(strData[6] != null){

                        for(int j = 0; j < strData.length; j++){

                            if(j == 0){

                                ADVANCE_FAVORITE = strData[0];

                            }
                            if(j == 1){

                                ADVANCE_LEARNED = strData[1];

                            }
                            if(j == 2){

                                BEGINNER_FAVORITE = strData[2];


                            }
                            if(j == 3){

                                BEGINNER_LEARNED = strData[3];

                            }
                            if(j == 4){

                                INTERMEDIATE_FAVORITE = strData[4];

                            }
                            if(j == 5){

                                INTERMEDIATE_LEARNED = strData[5];


                            }
                            if( j == 6){

                                sp.edit().putString("userName",strData[6]).apply();

                                USER_NAME = strData[6];

                            }

                        }

                    }
                    i++;







                }

                @Override
                public void onChildChanged(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onChildRemoved(DataSnapshot dataSnapshot) {

                }

                @Override
                public void onChildMoved(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }catch (NullPointerException n){

            Toast.makeText(this,"Reference exception",Toast.LENGTH_SHORT).show();

        }



    }

    private List<Integer> builderToNums(StringBuilder numBuilder){

        List<Integer> backToNums = new ArrayList<>();
        int plusCount = 0;
        int plusI = 0;

        for(int i = 0; i < numBuilder.length(); i++){

            if(numBuilder.charAt(i) == '+'){

                plusCount++;
            }
        }

        int[] plusPosition = new int[plusCount];

        for(int j = 0; j < numBuilder.length(); j++){

            if(numBuilder.charAt(j) == '+'){
                plusPosition[plusI] = j;

                plusI++;

            }

        }

        for( int k = 0; k < plusPosition.length-1; k++){


            if(numBuilder.charAt(plusPosition[k]) == '+'){

                String strNum = numBuilder.substring(plusPosition[k]+1, plusPosition[k+1]);
                backToNums.add(Integer.parseInt(strNum));
            }
        }


        if( numBuilder.length() > 0 && numBuilder != null){

            String lastNum = numBuilder.substring(plusPosition[plusCount-1]+1, numBuilder.length());
            backToNums.add(Integer.parseInt(lastNum));

        }

        return backToNums;
    }

    private void addingBuilderToNums(){

        savedAdvanceFav = new ArrayList<>();
        savedIntermediateFav = new ArrayList<>();
        savedBeginnerFav = new ArrayList<>();

        savedBeginnerFav =  builderToNums(new StringBuilder(BEGINNER_FAVORITE));
        savedIntermediateFav = builderToNums(new StringBuilder(INTERMEDIATE_FAVORITE));
        savedAdvanceFav  = builderToNums(new StringBuilder(ADVANCE_FAVORITE));

        sp.edit().putInt("intermediate", Integer.parseInt(INTERMEDIATE_LEARNED)).apply();
        sp.edit().putInt("beginner", Integer.parseInt(BEGINNER_LEARNED)).apply();
        sp.edit().putInt("advance", Integer.parseInt(ADVANCE_LEARNED)).apply();

    }

    private void syncSQL(){
        addingBuilderToNums();

        Handler handler = new Handler();

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {



                if(savedBeginnerFav.size() > 0){

                    for(int i = 0; i < savedBeginnerFav.size(); i++){

                        int begi = savedBeginnerFav.get(i)+1;

                        beginnerDatabase.updateFav(""+begi,"True");

                    }


                }

                if(savedIntermediateFav.size() > 0){

                    for(int j = 0; j < savedIntermediateFav.size(); j++){

                        int inte = savedIntermediateFav.get(j)+1;

                        intermediateDatabase.updateFav(""+inte,"True");


                    }

                }

                if(savedAdvanceFav.size() > 0){

                    for(int k = 0; k < savedAdvanceFav.size(); k++){

                        int adva = savedAdvanceFav.get(k)+1;
                        advanceDatabase.updateFav(""+adva,"True");



                    }

                }


                progressCompleted(true);

//                Toast.makeText(getApplicationContext(), "syncing sql...", Toast.LENGTH_SHORT).show();
            }
        }, 0L);






    }

    private void syncDatabasesIfFavDataChanged(String newData, String key){

        List<Integer> newDataList;





        // ADVANC FAVORITE COUNT

        if(key.equalsIgnoreCase("advanceFavCount")){

            int advanceSize = sp.getInt("advance",getResources().getStringArray(R.array.advanced_words).length);
            // cleaning database

            for(int i = 0; i < advanceSize; i++){
                advanceDatabase.updateFav(""+(i+1),"False");
            }

            // adding new data

            newDataList = builderToNums(new StringBuilder(newData));
            if(newDataList.size() > 0){

                for(int k = 0; k < newDataList.size(); k++){

                    int adva = newDataList.get(k)+1;
                    advanceDatabase.updateFav(""+adva,"True");



                }

            }

            //Toast.makeText(getApplicationContext(),"advance favorite synced", Toast.LENGTH_SHORT).show();
        }

        // INTERMEDIATE FAVORITE COUNT

        if(key.equalsIgnoreCase("intermediateFavCount")){

            int intermediateSize = sp.getInt("intermediate",getResources().getStringArray(R.array.intermediate_words).length);
            // cleaning database

            for(int i = 0; i < intermediateSize; i++){
                intermediateDatabase.updateFav(""+(i+1),"False");
            }

            // adding new data

            newDataList = builderToNums(new StringBuilder(newData));
            if(newDataList.size() > 0){

                for(int k = 0; k < newDataList.size(); k++){

                    int adva = newDataList.get(k)+1;
                    intermediateDatabase.updateFav(""+adva,"True");



                }

            }
            //Toast.makeText(getApplicationContext(),"intermediate favorite synced", Toast.LENGTH_SHORT).show();

        }


        // BEGINNER FAVORITE COUNT

        if(key.equalsIgnoreCase("beginnerFavCount")){

            int beginnerSize = sp.getInt("beginner",getResources().getStringArray(R.array.beginner_words).length);
            // cleaning database

            for(int i = 0; i < beginnerSize; i++){
                beginnerDatabase.updateFav(""+(i+1),"False");
            }

            // adding new data

            newDataList = builderToNums(new StringBuilder(newData));
            if(newDataList.size() > 0){

                for(int k = 0; k < newDataList.size(); k++){

                    int adva = newDataList.get(k)+1;
                    beginnerDatabase.updateFav(""+adva,"True");



                }

            }
            //Toast.makeText(getApplicationContext(),"beginner favorite synced", Toast.LENGTH_SHORT).show();

        }





    }

    private void syncSPIfLearnedDataChanged(String data, String key){


        if(key.equalsIgnoreCase("advanceLearndCount")){

            int localAdvanceLearned = sp.getInt("advance",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("advance",firebaseSaved).apply();
               // Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

        if(key.equalsIgnoreCase("intermediateLearnedCount")){

            int localAdvanceLearned = sp.getInt("intermediate",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("intermediate",firebaseSaved).apply();
                //Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

        if(key.equalsIgnoreCase("beginnerLearnedCount")){

            int localAdvanceLearned = sp.getInt("beginner",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("beginner",firebaseSaved).apply();
               // Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

    }

    // Google Sign in methods

    private void authenticateGoogleSignIn(Intent data) {
        if (data == null) {
            updateUI(null);
            return;
        }

        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account.getIdToken() == null) {
                Log.w(TAG, "Google sign in returned no ID token");
                Toast.makeText(this, "Google did not return a sign-in token", Toast.LENGTH_LONG).show();
                updateUI(null);
                return;
            }
            progressCompleted(false);
            firebaseAuthWithGoogle(account);
        } catch (ApiException e) {
            Log.w(TAG, "Google sign in failed. status=" + e.getStatusCode(), e);
            if (e.getStatusCode() != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                Toast.makeText(this, signInErrorMessage(e.getStatusCode()), Toast.LENGTH_LONG).show();
            }
            updateUI(null);
        }
    }

    private String signInErrorMessage(int statusCode) {
        if (statusCode == CommonStatusCodes.DEVELOPER_ERROR) {
            return "Sign-in was rejected for this app build. Add this signing certificate's SHA-1 in Firebase, then reinstall.";
        }
        if (statusCode == CommonStatusCodes.NETWORK_ERROR) {
            return "Sign-in failed because the network is unavailable.";
        }
        return "Google sign-in failed (" + statusCode + ")";
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        Log.d(TAG, "firebaseAuthWithGoogle:" + acct.getId());
        // [START_EXCLUDE silent]
        //showProgressDialog();
        // [END_EXCLUDE]


        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            Log.d(TAG, "signInWithCredential:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                            Toast.makeText(getApplicationContext(), "Successfully signed in",Toast.LENGTH_SHORT).show();
                            getFirebase();
                            //progressDialog.cancel();
                            progressCompleted(true);
                            // askToSync();

                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "Failed to sign in", task.getException());
                            Toast.makeText(SettingActivity.this, "Failed to sign in",
                                    Toast.LENGTH_SHORT).show();
                            updateUI(null);
                            //progressDialog.cancel();
                            progressCompleted(true);

                        }


                        // [START_EXCLUDE]
                        // hideProgressDialog();
                        // [END_EXCLUDE]
                    }
                });
    }

    public void progressCompleted(boolean isCompleted) {

        if(isCompleted){


            progressBar.setVisibility(View.INVISIBLE);
        }else {

            progressBar.setVisibility(View.VISIBLE);
        }

    }


}
