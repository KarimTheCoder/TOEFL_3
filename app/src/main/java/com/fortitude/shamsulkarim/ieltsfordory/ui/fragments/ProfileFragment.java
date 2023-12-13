package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;



import android.annotation.TargetApi;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;


import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.TimePicker;

import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.ui.settings.NewSettingActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utils.notification.AlarmReceiver;
import com.fortitude.shamsulkarim.ieltsfordory.utils.notification.LocalData;
import com.fortitude.shamsulkarim.ieltsfordory.utils.notification.NotificationScheduler;


import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import de.cketti.mailto.EmailIntentBuilder;
import mehdi.sakout.fancybuttons.FancyButton;

/**
 * A simple {@link Fragment} subclass.
 */
public class ProfileFragment extends Fragment implements View.OnClickListener {

    Toolbar toolbar;
    FancyButton reportABug,setReminder, downloadVocabularyBuilder;
    RoundCornerProgressBar wordProgress;
    TextView wordNum;
    SharedPreferences sp;
    int i,j;
    BeginnerWordDatabase beginnerDatabase;
    IntermediatewordDatabase intermediateDatabase;
    AdvancedWordDatabase advanceDatabase;
    /// notification

    String TAG = "RemindMe";
    LocalData localData;

    SwitchCompat reminderSwitch;
    TextView tvTime;



    int hour, min;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_profile_fragment, container, false);

        toolbar = v.findViewById(R.id.profile_toolbar);
        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();


        //----------------------------

        localData = new LocalData(getContext());
        reminderSwitch = v.findViewById(R.id.alarm_switch);
        tvTime = v.findViewById(R.id.alarm_time);
        hour = localData.get_hour();
        min = localData.get_min();
        setReminder = v.findViewById(R.id.set_alarm);
        setReminder.setEnabled(false);
        reminderSwitch.setChecked(false);
        reminderSwitch.setEnabled(false);
        tvTime.setText(getFormatedTime(hour, min));
        downloadVocabularyBuilder = v.findViewById(R.id.download_vocabulary_builder);



        //Toast.makeText(v.getContext(),"Reminder: "+localData.getReminderStatus(),Toast.LENGTH_LONG).show();

        if (!localData.getReminderStatus())
            setReminder.setAlpha(0.4f);

        sp = v.getContext().getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);

        //-------------SET DEFAULT alaarm

        if(!sp.contains("defaultAlarm")){

//            reminderSwitch.setChecked(true);
//            NotificationScheduler.setReminder(getContext(), AlarmReceiver.class, 18, 0);
//            tvTime.setText(getFormatedTime(hour, min));
//            setReminder.setAlpha(1f);
        }




//        reminderSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//                localData.setReminderStatus(isChecked);
//                if (isChecked) {
//                    Log.d(TAG, "onCheckedChanged: true");
//                    NotificationScheduler.setReminder(getContext(), AlarmReceiver.class, localData.get_hour(), localData.get_min());
//                    setReminder.setAlpha(1f);
//                } else {
//                    Log.d(TAG, "onCheckedChanged: false");
//                    NotificationScheduler.cancelReminder(getContext(), AlarmReceiver.class);
//                    setReminder.setAlpha(0.4f);
//                }
//
//            }
//        });


//        setReminder.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (localData.getReminderStatus())
//                    showTimePickerDialog(localData.get_hour(), localData.get_min());
//            }
//        });




        //-------------------------------

        try{
            activity.setSupportActionBar(toolbar);
        }catch (NullPointerException i){

        }



        wordProgress = v.findViewById(R.id.profile_progress_words);


//
        wordNum = v.findViewById(R.id.profile_words_num);
        reportABug = v.findViewById(R.id.report_bug);
//
//
        reportABug.setOnClickListener(this);
        downloadVocabularyBuilder.setOnClickListener(this);
//
//
        initializingSQLDatabase(v.getContext());
        setProgress();
        setCorrectsMistakesFavorite();

        return v;


    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {


        try{
            getActivity().getMenuInflater().inflate(R.menu.profile_toolbar_menus,menu);

        }catch (NullPointerException i ){

        }






    }

    @Override
    public void onResume() {
        super.onResume();
        reminderSwitch.setChecked(localData.getReminderStatus());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int itemId = item.getItemId();

        if (itemId == R.id.profile_menu_settings) {
            try {
                getActivity().startActivity(new Intent(getActivity().getBaseContext(), NewSettingActivity.class));
            } catch (NullPointerException i) {
                // Handle NullPointerException if needed
            }
        } else if (itemId == R.id.menu_item_rate) {
            Uri appUrl = Uri.parse("https://play.google.com/store/apps/details?id=com.fortitude.shamsulkarim.toefl");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);
        } else if (itemId == R.id.menu_item_share) {
            Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
            sharingIntent.setType("text/plain");
            String shareBodyText = "https://play.google.com/store/apps/details?id=com.fortitude.shamsulkarim.toefl";
            sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Learn vocabulary using this app");
            sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBodyText);
            startActivity(Intent.createChooser(sharingIntent, "Sharing Option"));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    public void setProgress(){

        final int wordSize = getResources().getStringArray(R.array.beginner_words).length+getResources().getStringArray(R.array.intermediate_words).length+getResources().getStringArray(R.array.advanced_words).length;
        final int learnedSize = sp.getInt("beginner",0)+sp.getInt("intermediate",0)+sp.getInt("advance",0);
        final int leftSize = wordSize-learnedSize;

        wordNum.setText(""+learnedSize);

        wordProgress.setMax(wordSize);
        wordProgress.setProgress(learnedSize);
        wordProgress.setProgressColor(getResources().getColor(R.color.colorPrimary));

//        learnedNum.setText(""+learnedSize);
//        learnedProgress.setMax(wordSize);
//        learnedProgress.setBackgroundColor(getResources().getColor(R.color.grey));
//        learnedProgress.setProgressColor(getResources().getColor(R.color.colorPrimary));
//
//        leftNum.setText(""+leftSize);
//        leftProgress.setMax(wordSize);
//
//        leftProgress.setBackgroundColor(getResources().getColor(R.color.grey));
//        leftProgress.setProgressColor(getResources().getColor(R.color.colorPrimary));
//        learnedProgress.setProgress(learnedSize);
//        leftProgress.setProgress(leftSize);
//        wordProgress.setProgress(wordSize);
//        final Handler handler = new Handler();

    }

    public void setCorrectsMistakesFavorite(){

        final int totalwrongs = sp.getInt("totalWrongCountbeginner",0)+sp.getInt("totalWrongCountintermediate",0)+sp.getInt("totalWrongCountadvance",0)+sp.getInt("favoriteWrongs",0);
        final int totalCorrects = sp.getInt("totalCorrects",0);
        final int favoriteSize = getFavCount();

    }

    private int getFavCount() {
        int count = 0;


        Cursor res = advanceDatabase.getData();
        Cursor res1 = beginnerDatabase.getData();
        Cursor res2 = intermediateDatabase.getData();


        while (res.moveToNext()) {

            if (res.getString(2).equalsIgnoreCase("true")) {

                count++;
            }


        }

        while (res1.moveToNext()) {

            if (res1.getString(2).equalsIgnoreCase("true")) {

                count++;
            }


        }

        while (res2.moveToNext()) {

            if (res2.getString(2).equalsIgnoreCase("true")) {

                count++;
            }




        }

        return count;
    }
    private void initializingSQLDatabase(Context context){

        beginnerDatabase = new BeginnerWordDatabase(context);
        advanceDatabase = new AdvancedWordDatabase(context);
        intermediateDatabase = new IntermediatewordDatabase(context);
    }

    @Override
    public void onClick(View v) {

        if(v == reportABug){

            try{
                EmailIntentBuilder.from(getActivity().getBaseContext())
                        .to("fortitudedevs@gmail.com")
                        .subject("Fortitude TOEFL Vocabulary")
                        .body("")
                        .start();
            }catch (NullPointerException i){

            }
        }

        if(v == downloadVocabularyBuilder){


            Uri appUrl = Uri.parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilder");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            this.startActivity(rateApp);

        }

    }



    /// SET NOTIFICATION

    private void showTimePickerDialog(int h, int m) {



        TimePickerDialog builder = new TimePickerDialog(getContext(), R.style.DialogTheme,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int hour, int min) {
                        Log.d(TAG, "onTimeSet: hour " + hour);
                        Log.d(TAG, "onTimeSet: min " + min);
                        localData.set_hour(hour);
                        localData.set_min(min);
                        tvTime.setText(getFormatedTime(hour, min));
                        NotificationScheduler.setReminder(getContext(), AlarmReceiver.class, localData.get_hour(), localData.get_min());


                    }
                }, h, m, false);


        builder.show();

    }

    public String getFormatedTime(int h, int m) {
        final String OLD_FORMAT = "HH:mm";
        final String NEW_FORMAT = "hh:mm a";

        String oldDateString = h + ":" + m;
        String newDateString = "";

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT, getCurrentLocale());
            Date d = sdf.parse(oldDateString);
            sdf.applyPattern(NEW_FORMAT);
            newDateString = sdf.format(d);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return newDateString;
    }

    @TargetApi(Build.VERSION_CODES.N)
    public Locale getCurrentLocale() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return getResources().getConfiguration().getLocales().get(0);
        } else {
            //noinspection deprecation
            return getResources().getConfiguration().locale;
        }
    }
}
