package com.fortitude.shamsulkarim.ieltsfordory;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.CardView;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import com.github.clans.fab.FloatingActionButton;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.doubleclick.PublisherAdRequest;
import com.google.android.gms.ads.doubleclick.PublisherInterstitialAd;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


import java.util.ArrayList;
import java.util.List;

import mehdi.sakout.fancybuttons.FancyButton;

public class TrainFinishedActivity extends AppCompatActivity implements View.OnClickListener {

    TextView  wordNum, correctNum, wrongNum, wordText, definition, spanish, example, words,correct,wrong, welldone, noWrongAnswer, mostMistakenWord;
    int sharedLearned,fiveWordSize;
    Toolbar toolbar;
    ImageView trophy;
    FancyButton trainAgain;
    FloatingActionButton home;
    CardView rateCard;
    int mistakes, repeat;
    String level, toastMsg;
    Boolean soundState = true;
    int languageId = 0;
    int cb;

    SharedPreferences sp;
    private PublisherInterstitialAd mPublisherInterstitialAd;

    // firebase
    DatabaseReference ref;
    FirebaseDatabase firebaseDatabase;
    FirebaseUser user;
    StringBuilder beginnerFavNumBuilder, intermediateFavNumBuilder, advanceFavNumBuilder;
    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    BeginnerWordDatabase beginnerDatabase;
    IntermediatewordDatabase intermediateDatabase;
    AdvancedWordDatabase advanceDatabase;
    private boolean connected;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_train_finished);



        int screenSize = getResources().getConfiguration().screenLayout &
                Configuration.SCREENLAYOUT_SIZE_MASK;

        switch(screenSize) {
            case Configuration.SCREENLAYOUT_SIZE_LARGE:
                toastMsg = "Large";
                break;
            case Configuration.SCREENLAYOUT_SIZE_NORMAL:
                toastMsg = "Normal";
                break;
            case Configuration.SCREENLAYOUT_SIZE_SMALL:
                toastMsg = "Small screen";
                break;
            case Configuration.SCREENLAYOUT_SIZE_XLARGE:
                toastMsg = "Xlarge";
                break;
            default:
                toastMsg = "Screen size is neither large, normal or small";
        }


        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        toolbar = findViewById(R.id.train_finished_toolbar);
        level = sp.getString("level", "beginner");
        languageId = sp.getInt("language",0);
        sharedLearned = sp.getInt(level,0);
        fiveWordSize = sp.getInt("fiveWordSize",0);
        mistakes = sp.getInt("NTmistakes",0);
        repeat = sp.getInt("repeatationPerSession",5);
        soundState = sp.getBoolean("soundState",true);


        cb = sp.getInt("cb", 0);

        // ad remove

//        mPublisherInterstitialAd = new PublisherInterstitialAd(this);
//        mPublisherInterstitialAd.setAdUnitId("ca-app-pub-7815894766256601/7234792738");
//        mPublisherInterstitialAd.loadAd(new PublisherAdRequest.Builder().build());
//
//
//
//
//                mPublisherInterstitialAd.setAdListener(new AdListener() {
//            @Override
//            public void onAdLoaded() {
//                // Code to be executed when an ad finishes loading.
//                if( cb != 1){
//
//                    mPublisherInterstitialAd.show();
//                }
//
//            }
//
//            @Override
//            public void onAdFailedToLoad(int errorCode) {
//                // Code to be executed when an ad request fails.
//            }
//
//            @Override
//            public void onAdOpened() {
//                // Code to be executed when the ad is displayed.
//            }
//
//            @Override
//            public void onAdLeftApplication() {
//                // Code to be executed when the user has left the app.
//            }
//
//            @Override
//            public void onAdClosed() {
//                // Code to be executed when when the interstitial ad is closed.
//            }
//        });
        // firebase

        firebaseDatabase = FirebaseDatabase.getInstance();
        ref = firebaseDatabase.getReference();
        user = firebaseAuth.getCurrentUser();
        beginnerFavNumBuilder = new StringBuilder();
        intermediateFavNumBuilder = new StringBuilder();
        advanceFavNumBuilder  = new StringBuilder();

        beginnerDatabase = new BeginnerWordDatabase(this);
        advanceDatabase = new AdvancedWordDatabase(this);
        intermediateDatabase = new IntermediatewordDatabase(this);

        if(soundState){
            MediaPlayer mPlayer2;
            mPlayer2 = MediaPlayer.create(this, R.raw.train_finished);
            mPlayer2.start();
        }

        //Toast.makeText(this,"SharedLearned "+sharedLearned+" level "+level+" fivewordsize "+fiveWordSize,Toast.LENGTH_SHORT).show();


        gettingLearnedCount();
        initialization();
        getMostMistakenWord();
        setter();
        stylize();



    }


    private void gettingLearnedCount(){

        if(sharedLearned >= fiveWordSize){
            sharedLearned +=fiveWordSize;
        }
        if(sharedLearned <= 0) {
            sharedLearned = fiveWordSize;
        }

        if(level.equalsIgnoreCase("beginner")){

            int beginnerLen = getResources().getStringArray(R.array.beginner_words).length;

            if( sharedLearned > beginnerLen){

                sharedLearned = beginnerLen;
            }


        }

        if(level.equalsIgnoreCase("intermediate")){

            int intermediateLen = getResources().getStringArray(R.array.intermediate_words).length;

            if( sharedLearned > intermediateLen){

                sharedLearned = intermediateLen;
            }

        }


        if(level.equalsIgnoreCase("advance")){

            int advanceLen = getResources().getStringArray(R.array.advanced_words).length;

            if( sharedLearned > advanceLen){

                sharedLearned = advanceLen;
            }
        }


        sp.edit().putInt(level,sharedLearned).apply();

    }


    private void setter(){

        wordNum.setText(""+fiveWordSize);
        wrongNum.setText(""+mistakes);
        correctNum.setText(""+(fiveWordSize*repeat));


    }

    private void initialization(){


        try{
            // Checking Network Connection
            ConnectivityManager connectivityManager = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            if(connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                    connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                //we are connected to a network
                connected = true;
            }
            else{
                connected = false;
            }

        }catch (NullPointerException e){



        }


        wordNum = (TextView)findViewById(R.id.tf_word_num);
        correctNum = (TextView)findViewById(R.id.tf_correct_num);
        wrongNum = (TextView)findViewById(R.id.tf_wrong_num);

        mostMistakenWord = (TextView)findViewById(R.id.tf_most);
        wordText = (TextView)findViewById(R.id.tf_word);
        definition = (TextView)findViewById(R.id.tf_definition);
        spanish = (TextView)findViewById(R.id.tf_spanish);
        example = (TextView)findViewById(R.id.tf_example);

        words = (TextView)findViewById(R.id.tf_words);
        correct = (TextView)findViewById(R.id.tf_correct);
        wrong  = (TextView)findViewById(R.id.tf_wrong);

        trophy = (ImageView) findViewById(R.id.tf_trophy);
        welldone = (TextView)findViewById(R.id.tf_well_done);
        noWrongAnswer = (TextView)findViewById(R.id.tf_no_wrong_answer);

        home = (FloatingActionButton)findViewById(R.id.tf_home);
        trainAgain = (FancyButton)findViewById(R.id.tf_train_again);

        rateCard = findViewById(R.id.rate_card);


        rateCard.setOnClickListener(this);
        home.setOnClickListener(this);
        trainAgain.setOnClickListener(this);

        trophy.setVisibility(View.INVISIBLE);
        welldone.setVisibility(View.INVISIBLE);
        noWrongAnswer.setVisibility(View.INVISIBLE);

    }

    private void stylize(){

        wordNum.setTextColor(getResources().getColor(R.color.colorPrimary));
        correctNum.setTextColor(getResources().getColor(R.color.colorPrimary));
        wrongNum.setTextColor(getResources().getColor(R.color.colorPrimary));

        words.setTextColor(getResources().getColor(R.color.colorPrimary));
        correct.setTextColor(getResources().getColor(R.color.colorPrimary));
        wrong.setTextColor(getResources().getColor(R.color.colorPrimary));
        wordText.setTextColor(getResources().getColor(R.color.colorPrimary));
        spanish.setTextColor(getResources().getColor(R.color.colorPrimary));

        home.setColorPressed(getResources().getColor(R.color.colorPrimary));
        home.setColorNormal(getResources().getColor(R.color.grey100));
        trainAgain.setFocusBackgroundColor(getResources().getColor(R.color.colorPrimaryDark));
        trainAgain.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
        trainAgain.setTextColor(getResources().getColor(R.color.grey100));

    }


    private void getMostMistakenWord(){
        List<String> deserialized = new ArrayList<>();

        String word = sp.getString("MostMistakenWord","no");
        StringBuilder sb = new StringBuilder(word);


        if(word.equalsIgnoreCase("no")){

          trophy.setVisibility(View.VISIBLE);
            welldone.setVisibility(View.VISIBLE);
            noWrongAnswer.setVisibility(View.VISIBLE);

            if(level.equalsIgnoreCase("beginner")){

                trophy.setImageResource(R.drawable.new_trophy);
            }

            if(level.equalsIgnoreCase("intermediate")){

                trophy.setImageResource(R.drawable.new_trophy);

            }


            if(level.equalsIgnoreCase("advance")){

                trophy.setImageResource(R.drawable.new_trophy);
            }




        }else{
            deserialized = builderToNums(sb);
            this.mostMistakenWord.setText("The most mistaken word");
            this.wordText.setText(deserialized.get(0));
            this.definition.setText(deserialized.get(1));
            if(languageId >0){
                this.spanish.setText(deserialized.get(2));
                this.example.setText(deserialized.get(3));
            }else {
                this.example.setText(deserialized.get(3));

            }









        }


    }

    private static List<String> builderToNums(StringBuilder numBuilder){
        List<String> backToNums = new ArrayList<>();
        int plusCount = 0;
        int plusI = 0;

        for(int i = 0; i < numBuilder.length(); i++){

            if(numBuilder.charAt(i) == '+'){

                plusCount++;
            }
        }

        int plusPosition[] = new int[plusCount];

        for(int j = 0; j < numBuilder.length(); j++){

            if(numBuilder.charAt(j) == '+'){
                plusPosition[plusI] = j;

                plusI++;

            }

        }

        for( int k = 0; k < plusPosition.length-1; k++){


            if(numBuilder.charAt(plusPosition[k]) == '+'){

                String strNum = numBuilder.substring(plusPosition[k]+1, plusPosition[k+1]);
                backToNums.add((strNum));
            }
        }


        if( numBuilder.length() > 0 && numBuilder != null){

            String lastNum = numBuilder.substring(plusPosition[plusCount-1]+1, numBuilder.length());
            backToNums.add(lastNum);

        }

        return backToNums;
    }


    @Override
    public void onClick(View v) {


        if( v == home){

            this.startActivity(new Intent(this, MainActivity.class));
            finish();


        }
        if ( v == trainAgain){

            this.startActivity(new Intent(this, NewTrain.class));
            finish();
        }


        if( v == rateCard){

            Uri appUrl = Uri.parse("https://play.google.com/store/apps/details?id=com.fortitude.shamsulkarim.toefl");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);

        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        try{
            if(firebaseAuth.getCurrentUser() != null && connected){
                updateFirebase();
            }

        }catch (NullPointerException e){

        }


    }

    private void updateFirebase(){
        addFavNumber();
        SharedPreferences sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        String advanceLearnedNum = String.valueOf(sp.getInt("advance",0));
        String beginnerLearnedNum = String.valueOf(sp.getInt("beginner",0));
        String intermediateLearnedNum = String.valueOf(sp.getInt("intermediate",0));

        String advanceFavNumString = String.valueOf(advanceFavNumBuilder);
        String intermediateNumString = String.valueOf(intermediateFavNumBuilder);
        String beginnerNumString  = String.valueOf(beginnerFavNumBuilder);




        if( currentUser != null && connected){
            FavLearnedState favLearnedState = new FavLearnedState(sp.getString("userName",currentUser.getDisplayName()),beginnerLearnedNum,intermediateLearnedNum,advanceLearnedNum,beginnerNumString,intermediateNumString,advanceFavNumString);
            ref.child(user.getUid()).setValue(favLearnedState);
        }

    }

    private void addFavNumber(){

        Cursor beginner = beginnerDatabase.getData();
        Cursor intermediate = intermediateDatabase.getData();
        Cursor advance = advanceDatabase.getData();
        beginnerFavNumBuilder = new StringBuilder();
        intermediateFavNumBuilder = new StringBuilder();
        advanceFavNumBuilder = new StringBuilder();


        while (beginner.moveToNext()){

            if(beginner.getString(2).equalsIgnoreCase("true")){
                beginnerFavNumBuilder.append("+"+beginner.getString(1));
            }
        }

        while (intermediate.moveToNext()){

            if(intermediate.getString(2).equalsIgnoreCase("true")){
                intermediateFavNumBuilder.append("+"+intermediate.getString(1));
            }
        }

        while (advance.moveToNext()){

            if(advance.getString(2).equalsIgnoreCase("true")){
                advanceFavNumBuilder.append("+"+advance.getString(1));
            }
        }


    }
}
