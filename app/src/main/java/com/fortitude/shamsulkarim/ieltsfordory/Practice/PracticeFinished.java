package com.fortitude.shamsulkarim.ieltsfordory.Practice;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.media.MediaPlayer;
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
import android.widget.Toast;

import com.fortitude.shamsulkarim.ieltsfordory.MainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.github.clans.fab.FloatingActionButton;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.doubleclick.PublisherAdRequest;
import com.google.android.gms.ads.doubleclick.PublisherInterstitialAd;

import java.util.ArrayList;
import java.util.List;

import mehdi.sakout.fancybuttons.FancyButton;

public class PracticeFinished extends AppCompatActivity implements View.OnClickListener{


    TextView wordsCount, mistakesCount, mostMistake, word, definition, spanish, example, correct,welldone,noWrongAnswer;
    FancyButton practiceAgain;
    FloatingActionButton home;
    int totalFavCount = 0;
    int mistakes = 0;
    int repeat;
    Toolbar toolbar;
    CardView rateCard;
    SharedPreferences sp;
    ImageView trophy;
    int languageId;
    int cb = 0;
    private PublisherInterstitialAd mPublisherInterstitialAd;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_train_finished);

        // Ad remove-------------

//        mPublisherInterstitialAd = new PublisherInterstitialAd(this);
//        mPublisherInterstitialAd.setAdUnitId("ca-app-pub-7815894766256601/7234792738");
//        mPublisherInterstitialAd.loadAd(new PublisherAdRequest.Builder().build());
//
//        mPublisherInterstitialAd.setAdListener(new AdListener() {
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

        initialization();
        getCounts();
        getMostMistakenWord();

        cb = sp.getInt("cb", 0);


    }

    private void getCounts(){

        mistakes = sp.getInt("mistakeFavorite",0);
        totalFavCount = sp.getInt("favoriteWordCount",0);
        repeat = sp.getInt("repeatationPerSession",5);

        wordsCount.setText(""+totalFavCount);
        mistakesCount.setText(""+mistakes);
        correct.setText(""+(repeat*totalFavCount));



    }
    private void initialization(){

        sp = getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);;
        languageId = sp.getInt("language",0);
        wordsCount = (TextView)findViewById(R.id.tf_word_num);
        mistakesCount = (TextView)findViewById(R.id.tf_wrong_num);
        correct = (TextView)findViewById(R.id.tf_correct_num);
        mostMistake = (TextView)findViewById(R.id.tf_most);
        word = (TextView)findViewById(R.id.tf_word);
        definition = (TextView)findViewById(R.id.tf_definition);
        spanish = (TextView)findViewById(R.id.tf_spanish);
        example = (TextView)findViewById(R.id.tf_example);
        rateCard = findViewById(R.id.rate_card);
        rateCard.setOnClickListener(this);

        home = (FloatingActionButton) findViewById(R.id.tf_home);
        home.setColorNormal(getResources().getColor(R.color.grey100));
        practiceAgain = (FancyButton)findViewById(R.id.tf_train_again);

        practiceAgain.setText("PRACTICE AGAIN");

        trophy = (ImageView) findViewById(R.id.tf_trophy);
        welldone = (TextView)findViewById(R.id.tf_well_done);
        noWrongAnswer = (TextView)findViewById(R.id.tf_no_wrong_answer);

        trophy.setVisibility(View.INVISIBLE);
        welldone.setVisibility(View.INVISIBLE);
        noWrongAnswer.setVisibility(View.INVISIBLE);

        wordsCount.setText("205");
        mistakesCount.setText("85");
        toolbar = findViewById(R.id.train_finished_toolbar);
        toolbar.setTitle("Train Finished");
        boolean soundState = sp.getBoolean("soundState",true);
        MediaPlayer mPlayer2;

        if(soundState){
            mPlayer2= MediaPlayer.create(this, R.raw.train_finished);
            mPlayer2.start();
        }


        practiceAgain.setOnClickListener(this);
        home.setOnClickListener(this);




    }
    private void getMostMistakenWord(){
        List<String> deserialized = new ArrayList<>();

        String word = sp.getString("MostMistakenWord","no");
        StringBuilder sb = new StringBuilder(word);


        if(word.equalsIgnoreCase("no")){

            trophy.setVisibility(View.VISIBLE);
            welldone.setVisibility(View.VISIBLE);
            noWrongAnswer.setVisibility(View.VISIBLE);

                trophy.setImageResource(R.drawable.new_trophy);




        }else{
            deserialized = builderToNums(sb);

            this.word.setText(deserialized.get(0));
            this.definition.setText(deserialized.get(1));
            if(languageId >0){
                this.spanish.setText(deserialized.get(2));
                this.example.setText(deserialized.get(3));
            }else {
                this.spanish.setText(deserialized.get(3));

            }
            this.mostMistake.setVisibility(View.VISIBLE);
            this.mostMistake.setText("Most mistaken word");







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

        if(v == home){


            this.startActivity(new Intent(this, MainActivity.class));
            this.finish();
        }

        if( v == practiceAgain ){

            this.startActivity(new Intent(this, Practice.class));
            this.finish();
        }



        if( v == rateCard){

            Uri appUrl = Uri.parse("https://play.google.com/store/apps/details?id=com.fortitude.shamsulkarim.toefl");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);

        }

    }




}
