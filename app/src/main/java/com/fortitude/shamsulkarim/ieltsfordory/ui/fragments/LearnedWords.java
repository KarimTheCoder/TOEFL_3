package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;


import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arlib.floatingsearchview.FloatingSearchView;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.ui.Practice.Practice;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.ui.train.StartTrainingActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utils.Fab;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.fragments.WordRecyclerViewAdapter;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.gordonwong.materialsheetfab.MaterialSheetFab;

import java.util.ArrayList;
import java.util.List;

import mehdi.sakout.fancybuttons.FancyButton;


/**
 * A simple {@link Fragment} subclass.
 */
public class LearnedWords extends Fragment implements View.OnClickListener{



    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private WordRecyclerViewAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private ArrayList<Object> words = new ArrayList<>();
    private boolean isShowingFabOption = false;
    private List<Word> practiceWords = new ArrayList<>();
    private boolean connected = false;

    private TextView havenotlearned;
    private ImageView noLearnedImage;
    private List<String> beginnerFav;
    private BeginnerWordDatabase beginnerDatabase;
    private IntermediatewordDatabase intermediatewordDatabase;
    private AdvancedWordDatabase advancedWordDatabase;
    private SharedPreferences sp;
    private Spinner spinner;
    private MaterialSheetFab materialSheetFab;
    private Fab fab;
    private int selection;
    private FancyButton startLearning;
    private String level;
    private int languageId;
    private FloatingSearchView sv;

    private List<String> bWord,aWord,iWord;
    private List<Integer> bWordDatabasePosition, aWordDatabasePosition, iWordDatabasePosition;
    private TextView item1, item2, item3;
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_learned_words,container,false);
        practiceWords = new ArrayList<>();

//        ConnectivityManager connectivityManager = (ConnectivityManager)v.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
//        if(connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
//                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
//            //we are connected to a network
//            connected = true;
//        }
//        else{
//            connected = false;
//        }




        setUpFab(v);
        sp = v.getContext().getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        languageId = sp.getInt("language",0);
        beginnerFav = new ArrayList<>();
        intermediatewordDatabase = new IntermediatewordDatabase(getContext());
        advancedWordDatabase = new AdvancedWordDatabase(getContext());
        beginnerDatabase = new BeginnerWordDatabase(getContext());
        havenotlearned = (TextView)v.findViewById(R.id.havenotlearned);
        havenotlearned.setVisibility(View.INVISIBLE);
        noLearnedImage = (ImageView)v.findViewById(R.id.no_learned_image);
        noLearnedImage.setVisibility(View.INVISIBLE);
        spinner = (Spinner)v.findViewById(R.id.word_spinner);
        startLearning = (FancyButton)v.findViewById(R.id.nl_start_learning);
        startLearning.setOnClickListener(this);
        startLearning.setBackgroundColor(ContextCompat.getColor(requireContext(),R.color.colorPrimary));
        startLearning.setBorderColor(ContextCompat.getColor(requireContext(),R.color.colorPrimaryDark));
        startLearning.setFocusBackgroundColor(ContextCompat.getColor(requireContext(),R.color.colorPrimary));
        sv= (FloatingSearchView) v.findViewById(R.id.mSearch);

        toolbar = (Toolbar)v.findViewById(R.id.learned_toolbar);
        toolbar.setTitle("LEARNED");
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(),R.color.colorPrimary));
        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        activity.setSupportActionBar(toolbar);

        words = getBeginnerWords();
        recyclerView = (RecyclerView)v.findViewById(R.id.recycler_view_learned_words);
        layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        adapter = new WordRecyclerViewAdapter(getContext(), words);
        recyclerView.setAdapter(adapter);



        bWord = new ArrayList<>();
        aWord = new ArrayList<>();
        iWord = new ArrayList<>();
        bWordDatabasePosition = new ArrayList<>();
        aWordDatabasePosition = new ArrayList<>();
        iWordDatabasePosition = new ArrayList<>();


        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
 @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (dy > 0) {
                    System.out.println("Scrolled Downwards");
                    fabAnimation(false);

                    if(isShowingFabOption){

//                        fam.animate().rotation(-20f);
                        isShowingFabOption = false;

                    }


                } else if (dy < 0) {
                    System.out.println("Scrolled Upwards");
                    fabAnimation(true);


                } else {

                    System.out.println("No Vertical Scrolled");
                }
            }
        });

        // Spinner

        if (!sp.contains("prevLearnedSelection")) {



            sp.edit().putInt("prevLearnedSelection", 0).apply();

        } else {

            selection = sp.getInt("prevLearnedSelection", 0);
        }


        if(selection == 0){
            level = "beginner";






            beginnerWordInitialization();
        }
        if( selection == 1){

            level = "intermediate";

            intermediateWordInitialization();
        }

        if( selection == 2){
            level = "advance";

            advanceWordInitialization();
        }
        spinner.setSelection(selection);




        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {


                if (i == 0) {


                    sp.edit().putInt("prevLearnedSelection",0).apply();
                    sp.edit().putInt("prevWordSelection", 0).apply();
                    beginnerWordInitialization();
                }
                if (i == 1) {

                    sp.edit().putInt("prevWordSelection", 1).apply();
                    sp.edit().putInt("prevLearnedSelection",1).apply();
                    intermediateWordInitialization();
                }

                if (i == 2) {

                    sp.edit().putInt("prevWordSelection", 2).apply();
                    sp.edit().putInt("prevLearnedSelection",2).apply();
                    advanceWordInitialization();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        //SEARCH

        sv.setDimBackground(false);
        sv.setShowSearchKey(true);
        sv.setOnClearSearchActionListener(new FloatingSearchView.OnClearSearchActionListener() {
            @Override
            public void onClearSearchClicked() {
                spinner.setVisibility(View.VISIBLE);
            }
        });
        sv.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                spinner.setVisibility(View.VISIBLE);
            }
        });
        sv.setOnLeftMenuClickListener(new FloatingSearchView.OnLeftMenuClickListener() {
            @Override
            public void onMenuOpened() {
                spinner.setVisibility(View.VISIBLE);
            }

            @Override
            public void onMenuClosed() {

            }
        });
        sv.setOnClearSearchActionListener(new FloatingSearchView.OnClearSearchActionListener() {
            @Override
            public void onClearSearchClicked() {
                spinner.setVisibility(View.VISIBLE);
            }
        });


        sv.setOnQueryChangeListener(new FloatingSearchView.OnQueryChangeListener() {


            @Override
            public void onSearchTextChanged(String oldQuery, String newQuery) {
                adapter.getFilter().filter(newQuery);
                spinner.setVisibility(View.INVISIBLE);
            }




        });

        return v;

        //---------------------------------------------------------------------------------------------------
    }


    /// setup fab


    private void setUpFab(View v){


        fab = (Fab)v.findViewById(R.id.fab);
        fab.setColorNormal(ContextCompat.getColor(requireContext(),R.color.colorPrimary));
        fab.setColorPressed(ContextCompat.getColor(requireContext(),R.color.colorPrimaryDark));
        View sheetView = v.findViewById(R.id.fab_sheet);
        View overlay = v.findViewById(R.id.overlay);
        int sheetColor = ContextCompat.getColor(requireContext(),R.color.colorPrimary);
        int fabColor = ContextCompat.getColor(requireContext(),R.color.beginnerS);
        materialSheetFab = new MaterialSheetFab<>(fab, sheetView, overlay,
                sheetColor, fabColor);

        item1 = (TextView)v.findViewById(R.id.advance_fab);
        item2 = (TextView)v.findViewById(R.id.intermediate_fab);
        item3 = (TextView)v.findViewById(R.id.beginner_fab);

        item1.setOnClickListener(this);
        item2.setOnClickListener(this);
        item3.setOnClickListener(this);
    }

    ///// Spinner--------------------------


    protected void fabAnimation(boolean isVisible) {
        if (isVisible) {

            fab.animate().translationY(0f);

        } else {

            fab.animate().translationY(60f+500);

        }
    }

    private void beginnerWordInitialization(){
        level = "beginner";


        words.clear();

        words = getBeginnerWords();

        if(words.size() <= 0){
            havenotlearned.setVisibility(View.VISIBLE);
            noLearnedImage.setVisibility(View.VISIBLE);
            startLearning.setVisibility(View.VISIBLE);
            fab.setVisibility(View.INVISIBLE);
        }else {

            havenotlearned.setVisibility(View.INVISIBLE);
            noLearnedImage.setVisibility(View.INVISIBLE);
            startLearning.setVisibility(View.INVISIBLE);
            fab.setVisibility(View.VISIBLE);

            if (connected) {

            //    addNativeExpressAds();

            }
        }

        adapter = new WordRecyclerViewAdapter(getContext(), words);
        recyclerView.setAdapter(adapter);

        if (words.size()> 0){

            if (connected) {


            //    setUpAndLoadNativeExpressAds();
            }

        }




    }

    private void advanceWordInitialization(){
        level = "advance";
        words.clear();
//        startLearning.setBackgroundColor(getResources().getColor(R.color.advanceS));
//        startLearning.setBorderColor(getResources().getColor(R.color.advanceP));
//        startLearning.setFocusBackgroundColor(getResources().getColor(R.color.advanceP));




        words = getAdvanceWords();

        if(words.size() <= 0){
            havenotlearned.setVisibility(View.VISIBLE);
            noLearnedImage.setVisibility(View.VISIBLE);
            startLearning.setVisibility(View.VISIBLE);
            fab.setVisibility(View.INVISIBLE);
        }else {

            havenotlearned.setVisibility(View.INVISIBLE);
            noLearnedImage.setVisibility(View.INVISIBLE);
            startLearning.setVisibility(View.INVISIBLE);
            fab.setVisibility(View.VISIBLE);

            if (connected) {

            //    addNativeExpressAds();

            }
        }

        adapter = new WordRecyclerViewAdapter(getContext(), words);
        recyclerView.setAdapter(adapter);

        if (words.size()> 0){

            if (connected) {


            //    setUpAndLoadNativeExpressAds();
            }

        }


    }

    private void intermediateWordInitialization(){
        level = "intermediate";
//        startLearning.setBackgroundColor(getResources().getColor(R.color.intermediateS));
//        startLearning.setBorderColor(getResources().getColor(R.color.intermedateP));
//        startLearning.setFocusBackgroundColor(getResources().getColor(R.color.intermedateP));


        words.clear();
        words = getIntermediateWords();


        if(words.size() <= 0){
            havenotlearned.setVisibility(View.VISIBLE);
            noLearnedImage.setVisibility(View.VISIBLE);
            startLearning.setVisibility(View.VISIBLE);
            fab.setVisibility(View.INVISIBLE);
        }else {

            havenotlearned.setVisibility(View.INVISIBLE);
            noLearnedImage.setVisibility(View.INVISIBLE);
            startLearning.setVisibility(View.INVISIBLE);
            fab.setVisibility(View.VISIBLE);

            if (connected) {

            //    addNativeExpressAds();

            }
        }


        adapter = new WordRecyclerViewAdapter(getContext(), words);
        recyclerView.setAdapter(adapter);


        if (words.size()> 0){

            if (connected) {


            //    setUpAndLoadNativeExpressAds();
            }

        }
    }


    // Getting words

    public ArrayList<Object> getAdvanceWords(){
        int advanceLearnedCount = sp.getInt("advance",0);
         ArrayList<Object> getWords = new ArrayList<>();

        String[] extraArray = new String[getResources().getStringArray(R.array.advanced_words).length];
        String[] advanceWordArray = getResources().getStringArray(R.array.advanced_words);
        String[] advanceTranslationArray = getResources().getStringArray(R.array.advanced_translation);
        String[] advancePronunciationArray = getResources().getStringArray(R.array.advanced_pronunciation);
        String[] advanceGrammarArray = getResources().getStringArray(R.array.advanced_grammar);
        String[] advanceExampleArray1 = getResources().getStringArray(R.array.advanced_example1);
        String[] advanceExampleArray2 = getResources().getStringArray(R.array.advanced_example2);
        String[] advanceExampleArray3 = getResources().getStringArray(R.array.advanced_example3);




//        if(languageId == 0){
//
//            for(int i = 0; i < getResources().getStringArray(R.array.advanced_words).length; i++){
//
//
//                extraArray[i] = "";
//            }
//
//        }
//
        if(languageId == 1){

            extraArray = getResources().getStringArray(R.array.advance_spanish);
        }
        if(languageId == 2){

            extraArray = getResources().getStringArray(R.array.advance_hindi);
        }
        if(languageId == 3){

            extraArray = getResources().getStringArray(R.array.advance_bengali);
        }


        int[] favNum = advanceFavoriteWordChecker();



        for(int i = 0 ; i < advanceLearnedCount; i++){

            getWords.add(new Word(advanceWordArray[i],advanceTranslationArray[i],extraArray[i],advancePronunciationArray[i],advanceGrammarArray[i],advanceExampleArray1[i], advanceExampleArray2[i], advanceExampleArray3[i],"advance",favNum[i],i));

        }

        return getWords;

    }

    public ArrayList<Object> getIntermediateWords(){
        ArrayList<Object> getWords = new ArrayList<>();
        int beginnerLearnedCount = sp.getInt("intermediate",0);

        String[]  intermediateWordArray= getResources().getStringArray(R.array.intermediate_words);
        String[] intermediateTranslationArray = getResources().getStringArray(R.array.intermediate_translation);
        String[] intermediatePronunciationArray = getResources().getStringArray(R.array.intermediate_pronunciation);
        String[] intermediateGrammarArray = getResources().getStringArray(R.array.intermediate_grammar);
        String[] intermediateExampleArray1 = getResources().getStringArray(R.array.intermediate_example1);
        String[] intermediateExampleArray2 = getResources().getStringArray(R.array.intermediate_example2);
        String[] intermediateExampleArray3 = getResources().getStringArray(R.array.intermediate_example3);
        String[] extraArray = new String[getResources().getStringArray(R.array.intermediate_words).length];

        if(languageId == 0){

            for(int i = 0; i < getResources().getStringArray(R.array.intermediate_words).length; i++){


                extraArray[i] = "";
            }

        }
//
        if(languageId == 1){

            extraArray = getResources().getStringArray(R.array.intermediate_spanish);
        }
        if(languageId == 2){

            extraArray = getResources().getStringArray(R.array.intermediate_hindi);
        }
        if(languageId == 3){

            extraArray = getResources().getStringArray(R.array.intermediate_bengali);
        }



        int[] favNum = intermediateFavoriteWordChecker();

        for(int i = 0 ; i < beginnerLearnedCount; i++){

            getWords.add(new Word(intermediateWordArray[i], intermediateTranslationArray[i],extraArray[i], intermediatePronunciationArray[i], intermediateGrammarArray[i], intermediateExampleArray1[i],intermediateExampleArray2[i],intermediateExampleArray3[i],"intermediate",favNum[i],i));

        }

        return getWords;


    }

    public ArrayList<Object> getBeginnerWords(){

        ArrayList<Object> getWords = new ArrayList<>();

        SharedPreferences sp = getContext().getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        int beginnerLearnedCount = sp.getInt("beginner",0);
        String[]  beginnerWordArray= getResources().getStringArray(R.array.beginner_words);
        String[] beginnerTranslationArray = getResources().getStringArray(R.array.beginner_translation);
        String[] beginnerPronunciationArray = getResources().getStringArray(R.array.beginner_pronunciation);
        String[] beginnerGrammarArray = getResources().getStringArray(R.array.beginner_grammar);
        String[] beginnerExampleArray1 = getResources().getStringArray(R.array.beginner_example1);
        String[] beginnerExampleArray2 = getResources().getStringArray(R.array.beginner_example2);
        String[] beginnerExampleArray3 = getResources().getStringArray(R.array.beginner_example3);

        String[] extraArray = new String[getResources().getStringArray(R.array.beginner_words).length];

//        if(languageId == 0){
//
//            for(int i = 0; i < getResources().getStringArray(R.array.beginner_words).length; i++){
//
//
//                extraArray[i] = "";
//            }
//
//        }
//
        if(languageId == 1){

            extraArray = getResources().getStringArray(R.array.beginner_spanish);
        }
        if(languageId == 2){


            extraArray = getResources().getStringArray(R.array.beginner_hindi);
        }
        if(languageId == 3){

            extraArray = getResources().getStringArray(R.array.beginner_bengali);

        }

        int[] favNum = favoriteWordChecker();



        for(int i = 0 ; i < beginnerLearnedCount; i++){

            getWords.add(new Word(beginnerWordArray[i],beginnerTranslationArray[i],extraArray[i],beginnerPronunciationArray[i],beginnerGrammarArray[i],beginnerExampleArray1[i], beginnerExampleArray2[i],beginnerExampleArray3[i],"beginner",favNum[i],i));

        }

        return getWords;

    }


    @Override
    public void onClick(View view) {


        if(view == item1){


            sp.edit().putString("practice","learned").apply();
            sp.edit().putString("level","advance").apply();

            practiceWords.clear();
            List <Object> wordObjects = getAdvanceWords();
            int wordObjectsSize = wordObjects.size();

            for(int i =0; i < wordObjectsSize; i++){

                Word word = (Word) wordObjects.get(i);
                practiceWords.add(word);

            }

            if(practiceWords.size() >= 5){
                getContext().startActivity(new Intent(getContext(), Practice.class));


            }else {
                Toast.makeText(getContext(),"There must be atleast five words", Toast.LENGTH_SHORT).show();

            }
        }

        if(view == item2){



            sp.edit().putString("practice","learned").apply();
            sp.edit().putString("level","intermediate").apply();

            practiceWords.clear();
//            practiceWords =
            List <Object> wordObjects = getIntermediateWords();
            int wordObjectsSize = wordObjects.size();

            for(int i =0; i < wordObjectsSize; i++){

                Word word = (Word) wordObjects.get(i);
                practiceWords.add(word);

            }

            if(practiceWords.size() >= 5){
                getContext().startActivity(new Intent(getContext(), Practice.class));


            }else {
                Toast.makeText(getContext(),"There must be atleast five words", Toast.LENGTH_SHORT).show();

            }
        }
        if(view == item3){



            sp.edit().putString("practice","learned").apply();
            sp.edit().putString("level","beginner").apply();

            practiceWords.clear();
            List <Object> wordObjects = getBeginnerWords();
            int wordObjectsSize = wordObjects.size();

            for(int i =0; i < wordObjectsSize; i++){

                Word word = (Word) wordObjects.get(i);
                practiceWords.add(word);

            }

            if(practiceWords.size() >= 5){
                getContext().startActivity(new Intent(getContext(), Practice.class));

                isShowingFabOption = false;

            }else {
                Toast.makeText(getContext(),"There must be atleast five words", Toast.LENGTH_SHORT).show();

                isShowingFabOption = false;
            }
        }


        if(view == startLearning){

            if(level.equalsIgnoreCase("beginner")){


                sp.edit().putString("level","beginner").apply();
                view.getContext().startActivity(new Intent(view.getContext(), StartTrainingActivity.class));

            }

            if(level.equalsIgnoreCase("intermediate")){

                sp.edit().putString("level","intermediate").apply();
                view.getContext().startActivity(new Intent(view.getContext(), StartTrainingActivity.class));

            }

            if(level.equalsIgnoreCase("advance")){

                sp.edit().putString("level","advance").apply();
                view.getContext().startActivity(new Intent(view.getContext(), StartTrainingActivity.class));

            }


        }

    }

//    private void setUpAndLoadNativeExpressAds() {
//        // Use a Runnable to ensure that the RecyclerView has been laid out before setting the
//        // ad size for the Native Express ad. This allows us to set the Native Express ad's
//        // width to match the full width of the RecyclerView.
//        recyclerView.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                final float scale = LearnedWords.this.getResources().getDisplayMetrics().density;
//                // Set the ad size and ad unit ID for each Native Express ad in the items list.
//                for (int i = 0; i <= words.size(); i += 12) {
//                    final NativeExpressAdView adView =
//                            (NativeExpressAdView) words.get(i);
//                    final RelativeLayout cardView = (RelativeLayout) getView().findViewById(R.id.ad_view_container);
//                    final int adWidth = cardView.getWidth() - cardView.getPaddingLeft()
//                            - cardView.getPaddingRight();
//                    AdSize adSize = new AdSize((int) (adWidth / scale), 80);
//                    adView.setAdSize(adSize);
//                    adView.setAdUnitId("ca-app-pub-7815894766256601/9351876774");
//                }
//
//                // Load the first Native Express ad in the items list.
//                loadNativeExpressAd(0);
//            }
//        },100L);
//    }
//
//    private void loadNativeExpressAd(final int index) {
//
//        if (index >= words.size()) {
//            return;
//        }
//
//        Object item = words.get(index);
//        if (!(item instanceof NativeExpressAdView)) {
//            throw new ClassCastException("Expected item at index " + index + " to be a Native"
//                    + " Express ad.");
//        }
//
//        final NativeExpressAdView adView = (NativeExpressAdView) item;
//
//        // Set an AdListener on the NativeExpressAdView to wait for the previous Native Express ad
//        // to finish loading before loading the next ad in the items list.
//        adView.setAdListener(new AdListener() {
//            @Override
//            public void onAdLoaded() {
//                super.onAdLoaded();
//                // The previous Native Express ad loaded successfully, call this method again to
//                // load the next ad in the items list.
//                loadNativeExpressAd(index + 12);
//            }
//
//            @Override
//            public void onAdFailedToLoad(int errorCode) {
//                // The previous Native Express ad failed to load. Call this method again to load
//                // the next ad in the items list.
//                Log.e("MainActivity", "The previous Native Express ad failed to load. Attempting to"
//                        + " load the next Native Express ad in the items list.");
//                loadNativeExpressAd(index + 12);
//            }
//        });
//
//        // Load the Native Express ad.
//        adView.loadAd(new AdRequest.Builder().build());
//    }
//
//    private void addNativeExpressAds() {
//
//        // Loop through the items array and place a new Native Express ad in every ith position in
//        // the items List.
//        for (int i = 0; i <= words.size(); i += 12) {
//            final NativeExpressAdView adView = new NativeExpressAdView(getContext());
//            words.add(i, adView);
//        }
//    }


    /// Favorite word checker

    private int[] favoriteWordChecker() {

        beginnerFav.clear();
        Cursor beginnerRes = beginnerDatabase.getData();


        while (beginnerRes.moveToNext()) {

            beginnerFav.add(beginnerRes.getString(2));

        }


        int[] favNum = new int[beginnerFav.size()];

        for (int i = 0; i < beginnerFav.size(); i++) {

            if (beginnerFav.get(i).equalsIgnoreCase("true")) {

                favNum[i] = 1;


            } else {

                favNum[i] = 0;

            }

        }

        return favNum;


    }

    private int[] intermediateFavoriteWordChecker() {

        beginnerFav.clear();
        Cursor beginnerRes = intermediatewordDatabase.getData();


        while (beginnerRes.moveToNext()) {

            beginnerFav.add(beginnerRes.getString(2));

        }


        int[] favNum = new int[beginnerFav.size()];

        for (int i = 0; i < beginnerFav.size(); i++) {

            if (beginnerFav.get(i).equalsIgnoreCase("true")) {

                favNum[i] = 1;


            } else {

                favNum[i] = 0;

            }

        }

        return favNum;


    }

    private int[] advanceFavoriteWordChecker() {

        beginnerFav.clear();
        Cursor beginnerRes = advancedWordDatabase.getData();


        while (beginnerRes.moveToNext()) {

            beginnerFav.add(beginnerRes.getString(2));

        }


        int[] favNum = new int[beginnerFav.size()];

        for (int i = 0; i < beginnerFav.size(); i++) {

            if (beginnerFav.get(i).equalsIgnoreCase("true")) {

                favNum[i] = 1;


            } else {

                favNum[i] = 0;

            }

        }

        return favNum;


    }


}
