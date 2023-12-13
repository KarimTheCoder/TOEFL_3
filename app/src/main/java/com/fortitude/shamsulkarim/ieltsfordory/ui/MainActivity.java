package com.fortitude.shamsulkarim.ieltsfordory.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.FavLearnedState;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.ui.fragments.FavoriteWords;
import com.fortitude.shamsulkarim.ieltsfordory.ui.fragments.HomeFragment;
import com.fortitude.shamsulkarim.ieltsfordory.ui.fragments.LearnedWords;
import com.fortitude.shamsulkarim.ieltsfordory.ui.fragments.WordFragment;
import com.fortitude.shamsulkarim.ieltsfordory.ui.fragments.ProfileFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.muddzdev.styleabletoastlibrary.StyleableToast;

import java.util.ArrayList;
import java.util.List;

import mehdi.sakout.fancybuttons.FancyButton;


public class MainActivity extends AppCompatActivity  implements View.OnClickListener{


    // getting database instances

    // Data
    private BeginnerWordDatabase beginnerDatabase;
    private IntermediatewordDatabase intermediateDatabase;
    private AdvancedWordDatabase advanceDatabase;

    //-------------------------------

//    BottomNavigation bottomNavigation;
    SharedPreferences sp ;
    FancyButton homeButton, wordButton, learnedButton, favoriteButton, profileButton;

    //-------------------------------
    DatabaseReference ref;
    FirebaseDatabase firebaseDatabase;
    FirebaseUser user;
    private StringBuilder beginnerFavNumBuilder, intermediateFavNumBuilder, advanceFavNumBuilder;

    ImageView homeView,wordsView,learnedView,settingsView,favoriteView, bottomBarBackground;
    private Toast toast;
    private long lastBackPressTime = 0;
    private boolean connected;
    private FirebaseAuth mAuth;
    String toastMsg;
    View homeBottomLine, wordBottomLine, learnedBottomLine, favoriteBottomLine, profileBottomLine;
    int cb;
    public static String practice;
    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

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

        try {

            ConnectivityManager connectivityManager = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            if(connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                    connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                //we are connected to a network
                connected = true;
            }
            else{
                connected = false;
            }

        }catch (NullPointerException n){

            Toast.makeText(this,"Connection error",Toast.LENGTH_SHORT).show();
        }


        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);

        if(!sp.contains("soundState")){

            sp.edit().putBoolean("soundState",true).apply();
            sp.edit().putInt("totalCorrects",0).apply();
            sp.edit().putInt("noshowads",0).apply();


        }







        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        double x = Math.pow(dm.widthPixels/dm.xdpi,2);
        double y = Math.pow(dm.heightPixels/dm.ydpi,2);
        double screenInches = Math.sqrt(x+y);


        homeButton = (FancyButton)findViewById(R.id.home_button);
        wordButton = (FancyButton)findViewById(R.id.word_button);
        learnedButton = (FancyButton)findViewById(R.id.learned_button);
        favoriteButton = (FancyButton)findViewById(R.id.favorite_button);
        profileButton = (FancyButton)findViewById(R.id.profile_button);

        homeBottomLine = findViewById(R.id.home_bottom_line);
        wordBottomLine = findViewById(R.id.words_bottom_line);
        learnedBottomLine = findViewById(R.id.learned_bottom_line);
        favoriteBottomLine = findViewById(R.id.favorite_bottom_line);
        profileBottomLine = findViewById(R.id.profile_bottom_line);

        mAuth = FirebaseAuth.getInstance();

        //database
        beginnerDatabase = new BeginnerWordDatabase(this);
        advanceDatabase = new AdvancedWordDatabase(this);
        intermediateDatabase = new IntermediatewordDatabase(this);


        if(toastMsg.equalsIgnoreCase("normal")){
            if(screenInches <=4){

                homeButton.setPadding(12,12,12,12);
                wordButton.setPadding(12,12,12,12);
                learnedButton.setPadding(12,12,12,12);
                favoriteButton.setPadding(12,12,12,12);
                profileButton.setPadding(12,12,12,12);

            }else {
           homeButton.setPadding(25,25,25,25);
           wordButton.setPadding(25,25,25,25);
           learnedButton.setPadding(25,25,25,25);
           favoriteButton.setPadding(25,25,25,25);
           profileButton.setPadding(25,25,25,25);

            }

        }







        homeButton.setOnClickListener(this);
        wordButton.setOnClickListener(this);
        learnedButton.setOnClickListener(this);
        favoriteButton.setOnClickListener(this);
        profileButton.setOnClickListener(this);

        firebaseDatabase = FirebaseDatabase.getInstance();
        ref = firebaseDatabase.getReference();
        user = firebaseAuth.getCurrentUser();


//        bottomNavigation = (BottomNavigation)findViewById(R.id.BottomNavigation);
//        bottomNavigation.setOnMenuItemClickListener(this);

        homeView = (ImageView)findViewById(R.id.no_word_home);

//        settingsView = (ImageView)findViewById(R.id.settings);
//        favoriteView = (ImageView)findViewById(R.id.favorite_home);
//        bottomBarBackground = (ImageView)findViewById(R.id.bottom_bar_backgroung);
        beginnerFavNumBuilder = new StringBuilder();
        intermediateFavNumBuilder = new StringBuilder();
        advanceFavNumBuilder  = new StringBuilder();



        practice = "";



        HomeFragment homeFragment = new HomeFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.frag,homeFragment).commit();



// firebase auto sync
        if(mAuth.getCurrentUser() != null && connected) {

            try {

                ref.child(mAuth.getCurrentUser().getUid()).addChildEventListener(new ChildEventListener() {

                    @Override
                    public void onChildAdded(DataSnapshot dataSnapshot, String s) {

                    }

                    @Override
                    public void onChildChanged(DataSnapshot dataSnapshot, String s) {

//                if(dataSnapshot.exists()) {
                        String data = dataSnapshot.getValue(String.class);
                        String key = dataSnapshot.getKey();

//                    Toast.makeText(getApplicationContext(), key + " " + data, Toast.LENGTH_SHORT).show();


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

            }catch (NullPointerException n){

                Toast.makeText(this,"Reference exception",Toast.LENGTH_SHORT).show();

            }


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

    // Firebase
    //----------------------------------------------------------------------------------------------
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

        FavLearnedState favLearnedState = new FavLearnedState(sp.getString("userName","Boo"),beginnerLearnedNum,intermediateLearnedNum,advanceLearnedNum,beginnerNumString,intermediateNumString,advanceFavNumString);


        if( currentUser != null && connected){

            try{
                ref.child(user.getUid()).setValue(favLearnedState);
            }catch (NullPointerException n){

                Toast.makeText(this,"update failure",Toast.LENGTH_SHORT).show();
            }

        }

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


            StyleableToast.makeText(this, "Advance favorite synced",10, R.style.syncing).show();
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

            StyleableToast.makeText(this, "Intermediate favorite synced",10, R.style.syncing).show();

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
            StyleableToast.makeText(this, "Beginner favorite synced",10, R.style.syncing).show();

        }





    }

    private void syncSPIfLearnedDataChanged(String data, String key){


        if(key.equalsIgnoreCase("advanceLearnedCount")){

            int localAdvanceLearned = sp.getInt("advance",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("advance",firebaseSaved).apply();
                StyleableToast.makeText(this, "Advance learned words synced",10, R.style.syncing).show();

            }

        }

        if(key.equalsIgnoreCase("intermediateLearnedCount")){

            int localAdvanceLearned = sp.getInt("intermediate",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("intermediate",firebaseSaved).apply();

                StyleableToast.makeText(this, "Intermediate learned words synced",10, R.style.syncing).show();

            }

        }

        if(key.equalsIgnoreCase("beginnerLearnedCount")){

            int localAdvanceLearned = sp.getInt("beginner",0);
            int firebaseSaved = Integer.parseInt(data);

            if( firebaseSaved > localAdvanceLearned){

                sp.edit().putInt("beginner",firebaseSaved).apply();

                StyleableToast.makeText(this, "Beginner learned words synced",10, R.style.syncing).show();

            }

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
                backToNums.add(Integer.parseInt(strNum));
            }
        }


        if( numBuilder.length() > 0 && numBuilder != null){

            String lastNum = numBuilder.substring(plusPosition[plusCount-1]+1, numBuilder.length());
            backToNums.add(Integer.parseInt(lastNum));

        }

        return backToNums;
    }
    @Override
    protected void onStop() {
        super.onStop();

        if(firebaseAuth.getCurrentUser() !=null && connected){


            updateFirebase();

        }


    }


    @Override
    public void onBackPressed() {
        if (this.lastBackPressTime < System.currentTimeMillis() - 4000) {
            toast = Toast.makeText(this, "Press back again to close this app", Toast.LENGTH_LONG);
            toast.show();
            this.lastBackPressTime = System.currentTimeMillis();
        } else {
            if (toast != null) {
                toast.cancel();
            }
            super.onBackPressed();
        }



    }

    @Override
    public void onClick(View v) {

        if( v == homeButton){

//            homeButton.setIconResource(R.drawable.ic_home);
//            wordButton.setIconResource(R.drawable.ic_words);
//            learnedButton.setIconResource(R.drawable.ic_school);
//            favoriteButton.setIconResource(R.drawable.ic_favorite);
//            profileButton.setIconResource(R.drawable.ic_person);
            HomeFragment homeFragment = new HomeFragment();
            getSupportFragmentManager().beginTransaction().replace(R.id.frag,homeFragment).commit();


            homeBottomLine.setVisibility(View.VISIBLE);
            wordBottomLine.setVisibility(View.INVISIBLE);
            learnedBottomLine.setVisibility(View.INVISIBLE);
            favoriteBottomLine.setVisibility(View.INVISIBLE);
            profileBottomLine.setVisibility(View.INVISIBLE);



        }

        if(v == wordButton){

//            homeButton.setIconResource(R.drawable.ic_home);
//            wordButton.setIconResource(R.drawable.ic_library_books_active);
//            learnedButton.setIconResource(R.drawable.ic_school);
//            favoriteButton.setIconResource(R.drawable.ic_favorite);
//            profileButton.setIconResource(R.drawable.ic_person);
            WordFragment wordFragment = new WordFragment();
            getSupportFragmentManager().beginTransaction().replace(R.id.frag,wordFragment).commit();

            homeBottomLine.setVisibility(View.INVISIBLE);
            wordBottomLine.setVisibility(View.VISIBLE);
            learnedBottomLine.setVisibility(View.INVISIBLE);
            favoriteBottomLine.setVisibility(View.INVISIBLE);
            profileBottomLine.setVisibility(View.INVISIBLE);



        }
        if(v == learnedButton){

//            homeButton.setIconResource(R.drawable.ic_home);
//            wordButton.setIconResource(R.drawable.ic_library_books);
//            learnedButton.setIconResource(R.drawable.ic_school_active);
//            favoriteButton.setIconResource(R.drawable.ic_favorite);
//            profileButton.setIconResource(R.drawable.ic_person);
            LearnedWords learnedWords = new LearnedWords();
            getSupportFragmentManager().beginTransaction().replace(R.id.frag,learnedWords).commit();

            homeBottomLine.setVisibility(View.INVISIBLE);
            wordBottomLine.setVisibility(View.INVISIBLE);
            learnedBottomLine.setVisibility(View.VISIBLE);
            favoriteBottomLine.setVisibility(View.INVISIBLE);
            profileBottomLine.setVisibility(View.INVISIBLE);


        }
        if(v == favoriteButton){

//            homeButton.setIconResource(R.drawable.ic_home);
//            wordButton.setIconResource(R.drawable.ic_library_books);
//            learnedButton.setIconResource(R.drawable.ic_school);
//            favoriteButton.setIconResource(R.drawable.ic_favorite_active);
//            profileButton.setIconResource(R.drawable.ic_person);
            FavoriteWords favoriteWords = new FavoriteWords();
            getSupportFragmentManager().beginTransaction().replace(R.id.frag,favoriteWords).commit();

            homeBottomLine.setVisibility(View.INVISIBLE);
            wordBottomLine.setVisibility(View.INVISIBLE);
            learnedBottomLine.setVisibility(View.INVISIBLE);
            favoriteBottomLine.setVisibility(View.VISIBLE);
            profileBottomLine.setVisibility(View.INVISIBLE);

        }
        if(v == profileButton){
//            homeButton.setIconResource(R.drawable.ic_home);
//            wordButton.setIconResource(R.drawable.ic_library_books);
//            learnedButton.setIconResource(R.drawable.ic_school);
//            favoriteButton.setIconResource(R.drawable.ic_favorite);
//            profileButton.setIconResource(R.drawable.ic_person_active);
            ProfileFragment setting = new ProfileFragment();
            getSupportFragmentManager().beginTransaction().replace(R.id.frag,setting).commit();

            homeBottomLine.setVisibility(View.INVISIBLE);
            wordBottomLine.setVisibility(View.INVISIBLE);
            learnedBottomLine.setVisibility(View.INVISIBLE);
            favoriteBottomLine.setVisibility(View.INVISIBLE);
            profileBottomLine.setVisibility(View.VISIBLE);

        }
    }
}

