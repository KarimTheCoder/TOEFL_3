package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.ui.settings.SettingActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utils.AdRemovalBilling;

public class StartTrainingActivity extends AppCompatActivity implements View.OnClickListener{

    private TextView learnedText,leftText;
    private RoundCornerProgressBar progressBar;
    private int learnedWordCount,totalWordCount;
    private Toolbar toolbar;

    int i = 0;
    CardView pro, removeAds;
    int totalMistakeCount;
    AdRemovalBilling billing;
    SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_start_training);





        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        String level = sp.getString("level","");
        learnedWordCount = sp.getInt(level,0);

        if(!sp.contains("totalWrongCount"+level)){

            sp.edit().putInt("totalWrongCount"+level,0).apply();

        }else {
            totalMistakeCount = sp.getInt("totalWrongCount"+level,0);

        }



        initialization();
        levelPicker(level);
        //increaseNum();







    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.start_training_menus, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (id == R.id.profile_menu_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }



    public void onStartTraining(View view){
        Intent intent = new Intent(this, NewTrain.class);
        this.startActivity(intent);
        this.finish();
    }

    private void initialization(){


        learnedText = findViewById(R.id.start_training_learned_word_text);
        leftText = findViewById(R.id.start_training_left_word_text);
        progressBar = findViewById(R.id.start_training_progress);
        toolbar = findViewById(R.id.start_training_toolbar);




        try{
            setSupportActionBar(toolbar);
        }catch (NullPointerException ignored){

        }

        pro = findViewById(R.id.go_pro_card);
        removeAds = findViewById(R.id.fund_card);
        pro.setPreventCornerOverlap(false);
        removeAds.setPreventCornerOverlap(false);

        billing = new AdRemovalBilling(this, sp);
        billing.start();

        pro.setOnClickListener(this);
        removeAds.setOnClickListener(this);



    }

    private void levelPicker(String level){

        if(level.equalsIgnoreCase("beginner") ){
            totalWordCount = getResources().getStringArray(R.array.beginner_words).length;







            toolbar.setTitle("Beginner");
            learnedText.setText(learnedWordCount+" words learned");
            leftText.setText(totalWordCount-learnedWordCount+" words left");
            progressBar.setMax(totalWordCount);
            progressBar.setProgress(learnedWordCount);


        }
        else if(level.equalsIgnoreCase("intermediate")){

            totalWordCount = getResources().getStringArray(R.array.intermediate_words).length;





            toolbar.setTitle("Intermediate");
            learnedText.setText(learnedWordCount+" words learned");
            leftText.setText(totalWordCount-learnedWordCount+" words left");
            progressBar.setMax(totalWordCount);
            progressBar.setProgress(learnedWordCount);


        }
       else if(level.equalsIgnoreCase("advance")){


            toolbar.setTitle("Advance");
            totalWordCount = getResources().getStringArray(R.array.advanced_words).length;
            learnedText.setText(learnedWordCount+" words learned");
            leftText.setText(totalWordCount-learnedWordCount+" words left");
            progressBar.setMax(totalWordCount);
            progressBar.setProgress(learnedWordCount);





        }
    }




    @Override
    public void onClick(View v) {


        if( v == pro){

            Uri appUrl = Uri.parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.toeflpro");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);
        }


        if( v == removeAds){
            billing.launchPurchase();

        }

    }

    @Override
    protected void onDestroy() {
        if (billing != null) {
            billing.end();
        }
        super.onDestroy();
    }
}
