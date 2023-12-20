package com.fortitude.shamsulkarim.ieltsfordory.ui.practice;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Handler;
import android.speech.tts.TextToSpeech;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.NewTrainRecyclerView;
import com.github.clans.fab.FloatingActionButton;
import com.muddzdev.styleabletoastlibrary.StyleableToast;
import com.yarolegovich.lovelydialog.LovelyStandardDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import mehdi.sakout.fancybuttons.FancyButton;

public class Practice extends AppCompatActivity  implements View.OnClickListener, TextToSpeech.OnInitListener{

    private BeginnerWordDatabase beginnerDatabase;
    private IntermediatewordDatabase intermediateDatabase;
    private AdvancedWordDatabase advanceDatabase;
    private List<Word> words = new ArrayList<>();

    private List<Word> fiveWords, buttonQuestion;

    private SharedPreferences sp;
    private int color;
    private CardView wordCard, answerCard1, answerCard2, answerCard3, answerCard4;
    private TextView wordView, answerView1, answerView2, answerView3, answerView4;
    private FloatingActionButton fab;
    private FancyButton speak;
    private View trainCircle1, trainCircle2, trainCircle3, trainCircle4;
    private RoundCornerProgressBar progress1;
    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    int showCycle = 0;
    int quizCycle = 0;
    TextToSpeech tts;
    int FIVE_WORD_SIZE = 0;
    boolean IsWrongAnswer = true;
    int lastMistake = 13;
    int mistakes = 0;
    int[] mistakeCollector;
    int repeatPerSession = 5;
    int totalCycle = 0;
    int wordsPerSession = 5;
    int languageId;
    boolean soundState = true;
    int favoriteWrongs,totalCorrects;

    int progressCount = 0;
    boolean next  = true;
    boolean  alreadyclicked = true;
    boolean progress = false;
    int cb = 0;
    // DATABASE
    private List<String> bWord,aWord,iWord;
    private List<Integer> bWordDatabasePosition, aWordDatabasePosition, iWordDatabasePosition;
    //private PublisherInterstitialAd mPublisherInterstitialAd;
    private boolean isAdShown1 = false;
    //----------------------



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
            setContentView(R.layout.activity_new_train);

//            this.startActivity(new Intent(this, PracticeFinished.class));
//            this.finish();


        initializingSQLDatabase();
        initialization();

        getFavoriteWordRes();
        addFavoriteWord();

        addingNewWords();
        showWords(showCycle);


        mistakeCollector = new int[fiveWords.size()];
        sp.edit().putInt("favoriteWordCount",fiveWords.size()).apply();
        languageId = sp.getInt("language",0);
        soundState = sp.getBoolean("soundState",true);
        totalCorrects = sp.getInt("totalCorrects",0);
        cb = sp.getInt("cb",0);

        if(!sp.contains("favoriteWrongs")){

            sp.edit().putInt("favoriteWrongs",0).apply();


        }else {

            favoriteWrongs = sp.getInt("favoriteWrongs",0);

        }

        for(int i = 0; i < mistakeCollector.length; i ++){

            mistakeCollector[i] = 0;

        }
        //--------ad remove

//        mPublisherInterstitialAd = new PublisherInterstitialAd(this);
//        mPublisherInterstitialAd.setAdUnitId("ca-app-pub-7815894766256601/7234792738");
//        mPublisherInterstitialAd.loadAd(new PublisherAdRequest.Builder().build());


        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {


            @Override
            public void handleOnBackPressed() {


                new LovelyStandardDialog(Practice.this)
                        .setTopColorRes(R.color.colorPrimary)
                        .setButtonsColorRes(R.color.colorPrimary)
                        .setIcon(R.drawable.ic_leave)
                        .setTitle("Do you want to leave this session, "+sp.getString("userName","Boo")+"?")
                        .setMessage("Leaving this session will make you lose your progress")
                        .setPositiveButton(android.R.string.ok, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Practice.this.startActivity(new Intent(Practice.this, MainActivity.class));
                                Practice.this.finish();
                            }
                        })
                        .setNegativeButton(android.R.string.no, null)
                        .show();

            }
        });


    }
    //----------------------------------------------------------------------------------------------


    public void next(View v){

        speak.setVisibility(View.INVISIBLE);
        Timer T=new Timer();

        if(!progress){

            progress = true;


            T.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {

                            progressCount++;
                            fab.setProgress(progressCount,true);

                            if( progressCount == 5){
                                progressCount = 0;
                                alreadyclicked = true;
                                progress = false;
                                cancel();
                            }
                        }
                    });
                }
            }, 1000, 1000);


        }


        if( alreadyclicked){

            if (showCycle >= FIVE_WORD_SIZE){

                // ad remove
                // isAdShown1 = showInterstitialAd(isAdShown1);

                answerCard1.setVisibility(View.VISIBLE);
                answerCard2.setVisibility(View.VISIBLE);
                answerCard3.setVisibility(View.VISIBLE);
                answerCard4.setVisibility(View.VISIBLE);
                quizWords(quizCycle, v);

            }

            showWords(showCycle);


            alreadyclicked = false;
            next = false;
        }




    }


    @Override
    public void onClick(View v) {

        if( v== speak){
            String word ="";

            if(showCycle < FIVE_WORD_SIZE+1){

                word = wordView.getText().toString();

                if(showCycle == FIVE_WORD_SIZE){
                    showCycle++;
                }

            }else {

                word = wordView.getText().toString();

            }
            tts.setLanguage(Locale.US);
            tts.speak(word, TextToSpeech.QUEUE_ADD, null,null);

        }


        if( v == answerCard1 || v == answerCard2 || v == answerCard3 ||  v == answerCard4 ){


            if( quizCycle <= (FIVE_WORD_SIZE*repeatPerSession)-1){
                quizWords(quizCycle, v);

            }

        }

    }



    //---------- Showing Words

    private void showWords(int showCycle){

        Handler handler = new Handler();

        if( showCycle < FIVE_WORD_SIZE){

            wordView.setText(fiveWords.get(showCycle).getWord());
           // wordViewMiddle.setText(fiveWords.get(showCycle).getWord());

            if(showCycle == 0){
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        DefExamAnimation();
                    }
                }, 200L);
            }else {


                DefExamAnimation();
            }


            adapter = new NewTrainRecyclerView(this,fiveWords.get(showCycle));
            recyclerView.setAdapter(adapter);
            this.showCycle++;
            progress1.setProgress(quizCycle+showCycle);
        }



    }

    //--------- Quizing

    private void quizWords(int quizCycle, View v){


        if(quizCycle == 0){

            answerCardAnimation();

        }
        if(showCycle >=FIVE_WORD_SIZE|| quizCycle <= (FIVE_WORD_SIZE*repeatPerSession)-1){

            //wordView.setVisibility(View.INVISIBLE);
            answerCard1.setVisibility(View.VISIBLE);
            answerCard2.setVisibility(View.VISIBLE);
            answerCard3.setVisibility(View.VISIBLE);
            answerCard4.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.INVISIBLE);
            speak.setVisibility(View.VISIBLE);
            fab.animate().scaleX(0f).scaleY(0f).setDuration(350L).setInterpolator(new AnticipateOvershootInterpolator());


            checkingAnswer(v);
            cycleQuiz(quizCycle,v);
        }


    }
    private void cycleQuiz(int quizCycle, View v){


        if(this.quizCycle <=(FIVE_WORD_SIZE*repeatPerSession)-1){

            ArrayList<Word> answers = gettingAnswer();
            if(!IsWrongAnswer){
                IsWrongAnswer = true;

            }else {
               // wordViewMiddle.setVisibility(View.VISIBLE);
                wordView.setText(fiveWords.get(this.quizCycle).getWord());
            }

            if( languageId == 0){

                answerView1.setText(answers.get(0).getTranslation());
                answerView2.setText(answers.get(1).getTranslation());
                answerView3.setText(answers.get(2).getTranslation());
                answerView4.setText(answers.get(3).getTranslation());
            }else {
                answerView1.setText(answers.get(0).getExtra());
                answerView2.setText(answers.get(1).getExtra());
                answerView3.setText(answers.get(2).getExtra());
                answerView4.setText(answers.get(3).getExtra());

            }

        }

    }
    private ArrayList<Word> gettingAnswer() {

        ArrayList<Word> answers = new ArrayList<>();
        List<Word> words = new ArrayList<>();
        words.addAll(fiveWords) ;
        if( quizCycle == FIVE_WORD_SIZE ){

            quizCycle = 0;
        }


        if( this.quizCycle <= (FIVE_WORD_SIZE*repeatPerSession)-1){


            Word word = fiveWords.get(this.quizCycle);

            Collections.shuffle(words);
            for (int i = 0; i < 4;i++) {

                answers.add(words.get(i));

            }

            if( !answers.contains(word)){

                answers.set(0,word);

            }

            Collections.shuffle(answers);

        }
        return answers;
    }
    private void checkingAnswer(final View v){

        MediaPlayer mPlayer2;


        if(this.quizCycle < (FIVE_WORD_SIZE*repeatPerSession)){

            String answer;
            if(languageId == 0){
                answer = fiveWords.get(quizCycle).getTranslation().toString();
            }else {
                answer = fiveWords.get(quizCycle).getExtra().toString();

            }


            if(v == answerCard1){


                if(answerView1.getText().toString().equalsIgnoreCase(answer)){
                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.correct);
                        mPlayer2.start();
                    }
                    totalCorrects++;

                    StyleableToast.makeText(this, "Correct!", 5, R.style.correct).show();

                    this.quizCycle++;
                    totalCycle++;

                    answerCardAnimation2();

                }else {

                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                        mPlayer2.start();
                    }
                    mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;
                    //wordViewMiddle.setText("");
                    speak.setVisibility(View.INVISIBLE);
                    wrongAnswerAnimation();

                    mistakes++;

                    if( lastMistake == quizCycle){
                        StyleableToast.makeText(this, "wrong answer again", 5, R.style.wrong_again).show();


                    }else {

                        lastMistake = quizCycle;
                        if(mistakes <= 3){

                            StyleableToast.makeText(this, "Chicken brain", 5, R.style.wrong).show();

                        }
                        if(mistakes >= 4){
                            StyleableToast.makeText(this, "Mama mia! wrong answer", 5, R.style.MyToast).show();

                        }
                    }








                } }

            if(v == answerCard2) {

                if (answerView2.getText().toString().equalsIgnoreCase(answer)) {

                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.correct);
                        mPlayer2.start();
                    }
                    totalCorrects++;

                    StyleableToast.makeText(this, "Correct!", 5, R.style.correct).show();
                    this.quizCycle++;
                    totalCycle++;

                    answerCardAnimation2();

                } else {
                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                        mPlayer2.start();
                    }
                   // wordViewMiddle.setText("");
                    speak.setVisibility(View.INVISIBLE);
                    wrongAnswerAnimation();

                    mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;
                    mistakes++;

                    if( lastMistake == quizCycle){
                        StyleableToast.makeText(this, "wrong answer again", 5, R.style.wrong_again).show();


                    }else {

                        lastMistake = quizCycle;
                        if(mistakes <= 3){

                            StyleableToast.makeText(this, "Chicken brain", 5, R.style.wrong).show();

                        }
                        if(mistakes >= 4){
                            StyleableToast.makeText(this, "Mama mia! wrong answer", 5, R.style.MyToast).show();

                        }
                    }


                }
            }

            if(v == answerCard3){

                if(answerView3.getText().toString().equalsIgnoreCase(answer)){
                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.correct);
                        mPlayer2.start();
                    }
                    totalCorrects++;

                    StyleableToast.makeText(this, "Correct!", 5, R.style.correct).show();
                    this.quizCycle++;
                    totalCycle++;

                    answerCardAnimation2();

                }else {
                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                        mPlayer2.start();
                    }
                   // wordViewMiddle.setText("");
                    speak.setVisibility(View.INVISIBLE);
                    wrongAnswerAnimation();

                    mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;
                    mistakes++;

                    if( lastMistake == quizCycle){
                        StyleableToast.makeText(this, "Wrong answer again", 5, R.style.wrong_again).show();


                    }else {

                        lastMistake = quizCycle;
                        if(mistakes <= 3){

                            StyleableToast.makeText(this, "Chicken brain", 5, R.style.wrong).show();

                        }
                        if(mistakes >= 4){
                            StyleableToast.makeText(this, "Mama mia! wrong answer", 5, R.style.MyToast).show();

                        }
                    }

                }


            }
            if(v == answerCard4){

                if(answerView4.getText().toString().equalsIgnoreCase(answer)){
                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.correct);
                        mPlayer2.start();
                    }
                    totalCorrects++;

                    StyleableToast.makeText(this, "Correct!", 5, R.style.correct).show();
                    this.quizCycle++;
                    totalCycle++;
                    answerCardAnimation2();

                    cycleQuiz(quizCycle, v);



                }else {

                    if(soundState){
                        mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                        mPlayer2.start();
                    }
                //    wordViewMiddle.setText("");
                    speak.setVisibility(View.INVISIBLE);
                    wrongAnswerAnimation();


                    mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;
                    mistakes++;

                    if( lastMistake == quizCycle){
                        StyleableToast.makeText(this, "wrong answer again?", 5, R.style.wrong_again).show();


                    }else {

                        lastMistake = quizCycle;
                        if(mistakes <= 3){

                            StyleableToast.makeText(this, "Chicken brain", 5, R.style.wrong).show();

                        }
                        if(mistakes >= 4){
                            StyleableToast.makeText(this, "Mama mia! Wrong answer", 5, R.style.MyToast).show();

                        }
                    }

                }


            }

        }
        if( quizCycle == FIVE_WORD_SIZE ){

            quizCycle = 0;
        }


        progress1.setProgress(totalCycle+showCycle);
        sp.edit().putInt("mistakeFavorite",mistakes).apply();
        sp.edit().putInt("favoriteWrongs",mistakes+favoriteWrongs).apply();
        sp.edit().putInt("totalCorrects",totalCorrects).apply();

        if (totalCycle == (FIVE_WORD_SIZE*repeatPerSession)){

            int pos = getMostMistakenWord(mistakeCollector);

            if(pos != -1){

                String word = fiveWords.get(pos).getPronun();
                String def = fiveWords.get(pos).getTranslation();
                String spanish = fiveWords.get(pos).getExtra();
                String example = fiveWords.get(pos).getExample2();

                StringBuilder mostMistakenWord = new StringBuilder("shit"+"+"+word+"+"+def+"+"+spanish+"+"+example);
                sp.edit().putString("MostMistakenWord",mostMistakenWord.toString()).apply();


            }else {
                sp.edit().putString("MostMistakenWord","no").apply();

            }



            Handler handler = new Handler();

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    Practice.this.startActivity(new Intent(getApplicationContext(), PracticeFinished.class));
                    Practice.this.finish();
                }
            },0L);



        }


    }

    // --------- Initializing

    private void initialization(){
        Typeface comfortaRegular = Typeface.createFromAsset(getAssets(),"fonts/Comfortaa-Regular.ttf");

        recyclerView = (RecyclerView)findViewById(R.id.train_recyclerView);
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        wordsPerSession = sp.getInt("wordsPerSession",5);
        repeatPerSession = sp.getInt("repeatationPerSession",5);

        // DATABASE
        bWord = new ArrayList<>();
        aWord = new ArrayList<>();
        iWord = new ArrayList<>();
        bWordDatabasePosition = new ArrayList<>();
        aWordDatabasePosition = new ArrayList<>();
        iWordDatabasePosition = new ArrayList<>();


        color = R.color.practiceColor;
        buttonQuestion = new ArrayList<>();

        tts = new TextToSpeech(this, this);

        wordCard =    (CardView)findViewById(R.id.wordCard);
        wordView =    (TextView)findViewById(R.id.train_word);
        answerCard1 = (CardView)findViewById(R.id.answer_card1);
        answerCard2 = (CardView)findViewById(R.id.answer_card2);
        answerCard3 = (CardView)findViewById(R.id.answer_card3);
        answerCard4 = (CardView)findViewById(R.id.answer_card4);
        answerView1 = (TextView)findViewById(R.id.train_answer_text1);
        answerView2 = (TextView)findViewById(R.id.train_answer_text2);
        answerView3 = (TextView)findViewById(R.id.train_answer_text3);
        answerView4 = (TextView)findViewById(R.id.train_answer_text4);
        speak =       (FancyButton)findViewById(R.id.train_speaker_icon);
        speak.setVisibility(View.INVISIBLE);
       // wordViewMiddle = (TextView)findViewById(R.id.train_word_middle);
        fab = (FloatingActionButton)findViewById(R.id.train_fab);
        fab.setMax(5);
        progress1 = (RoundCornerProgressBar) findViewById(R.id.progress_1);
        trainCircle1 = (View)findViewById(R.id.train_circle1);
        trainCircle2 = (View)findViewById(R.id.train_circle2);
        trainCircle3 = (View)findViewById(R.id.train_circle3);
        trainCircle4 = (View)findViewById(R.id.train_circle4);



        progress1.setProgressColor(ContextCompat.getColor(this,R.color.colorPrimary));
        progress1.setSecondaryProgressColor(ContextCompat.getColor(this,R.color.colorPrimaryDark));
        progress1.setProgressBackgroundColor(ContextCompat.getColor(this,R.color.grey));
        fab.setColorNormal(ContextCompat.getColor(this,R.color.colorPrimary));
        fab.setColorPressed(ContextCompat.getColor(this,R.color.colorPrimaryDark));
        fiveWords = new ArrayList<>();

        answerCard1.setAlpha(0f);
        answerCard2.setAlpha(0f);
        answerCard3.setAlpha(0f);
        answerCard4.setAlpha(0f);

        answerCard1.setY(100f);
        answerCard2.setY(100f);
        answerCard3.setY(100f);
        answerCard4.setY(100f);


        answerCard1.setOnClickListener(this);
        answerCard2.setOnClickListener(this);
        answerCard3.setOnClickListener(this);
        answerCard4.setOnClickListener(this);
        speak.setOnClickListener(this);

        answerCard1.setVisibility(View.INVISIBLE);
        answerCard2.setVisibility(View.INVISIBLE);
        answerCard3.setVisibility(View.INVISIBLE);
        answerCard4.setVisibility(View.INVISIBLE);
//        wordViewMiddle.setVisibility(View.INVISIBLE);

      //  wordView.setTypeface(comfortaRegular);
    }
    private void addingNewWords() {

        fiveWords = new ArrayList<>();
        fiveWords.clear();
        String practice = sp.getString("practice","learned");

        if(practice.equalsIgnoreCase("favorite")){
            fiveWords = words;

            for(int i = 0; i < fiveWords.size(); i++){

                fiveWords.get(i).setSeen(false);


            }


        }

        if(practice.equalsIgnoreCase("learned")){
            fiveWords = getLearnedWords();

            for(int i = 0; i < fiveWords.size(); i++){

                fiveWords.get(i).setSeen(false);



            }


        }

        FIVE_WORD_SIZE = fiveWords.size();
        progress1.setMax(FIVE_WORD_SIZE+(FIVE_WORD_SIZE*repeatPerSession));
        progress1.setSecondaryProgress(FIVE_WORD_SIZE);



    }



    // ------- Animation -------------------------------
    private void answerCardAnimation(){

        answerCard1.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
        answerCard2.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
        answerCard3.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
        answerCard4.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());

    }
    private void answerCardAnimation2(){
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        float width = dm.widthPixels;
        float height = dm.heightPixels;

        final ValueAnimator va = ValueAnimator.ofFloat(height,0);

        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){

            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {

                float value = (float)valueAnimator.getAnimatedValue();
                answerCard1.setTranslationY(value/10);
                answerCard2.setTranslationY(value/10);
                answerCard3.setTranslationY(value/10);
                answerCard4.setTranslationY(value/10);
            }
        });


        va.setRepeatMode(ValueAnimator.REVERSE);
        va.setInterpolator(new DecelerateInterpolator());
        va.setDuration(400L);
        va.start();




    }
    private void wrongAnswerAnimation(){
        IsWrongAnswer = false;

        fab.animate().scaleX(1f).scaleY(1f).setDuration(350L).setInterpolator(new AnticipateOvershootInterpolator());

        recyclerView.setVisibility(View.VISIBLE);
      //  wordViewMiddle.setText("");
      //  wordViewMiddle.setVisibility(View.INVISIBLE);
        answerCard1.setVisibility(View.INVISIBLE);
        answerCard2.setVisibility(View.INVISIBLE);
        answerCard3.setVisibility(View.INVISIBLE);
        answerCard4.setVisibility(View.INVISIBLE);
        speak.setVisibility(View.INVISIBLE);
        wordView.setVisibility(View.VISIBLE);
        wordView.setText(fiveWords.get(quizCycle).getWord());
    //    wordViewMiddle.setText(fiveWords.get(quizCycle).getWord());

        DefExamAnimation();
        adapter = new NewTrainRecyclerView(this,fiveWords.get(quizCycle));
        recyclerView.setAdapter(adapter);


    }
    private void DefExamAnimation(){

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        float width = dm.widthPixels;
        float height = dm.heightPixels;

        final ValueAnimator va = ValueAnimator.ofFloat(height,0);

        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){

            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {

                float value = (float)valueAnimator.getAnimatedValue();
                recyclerView.setTranslationY(value/10);
            }
        });


        va.setRepeatMode(ValueAnimator.REVERSE);
        va.setInterpolator(new DecelerateInterpolator());
        va.setDuration(400L);
        va.start();




    }


    @Override
    public void onInit(int status) {

    }



    private int getMostMistakenWord(int[] list){

        int wordIndex = 0;
        int pos = -1;


        for(int i = 0; i < list.length; i++){

            int current = list[i];

            if( current> wordIndex){
                pos = i;

               wordIndex = current;

            }

        }

        return pos;
    }

    private void initializingSQLDatabase(){

        beginnerDatabase = new BeginnerWordDatabase(this);
        advanceDatabase = new AdvancedWordDatabase(this);
        intermediateDatabase = new IntermediatewordDatabase(this);
    }

    private void getFavoriteWordRes(){


        Cursor aRes = advanceDatabase.getData();
        Cursor bRes = beginnerDatabase.getData();
        Cursor iRes = intermediateDatabase.getData();

        while (aRes.moveToNext()){

            aWord.add(aRes.getString(2));
            int pos = (Integer) aRes.getInt(0);
            aWordDatabasePosition.add(pos);

        }

        while (bRes.moveToNext()){

            bWord.add(bRes.getString(2));
            int pos = (Integer) bRes.getInt(0);
            bWordDatabasePosition.add(pos);

        }

        while (iRes.moveToNext()){

            iWord.add(iRes.getString(2));
            int pos = (Integer) iRes.getInt(0);
            iWordDatabasePosition.add(pos);

        }

    }

    public   void addFavoriteWord(){

        words.clear();
        int languageId = sp.getInt("language",0);


        String[] beginnerSecondTranslation = new String[getResources().getStringArray(R.array.beginner_words).length];
        String[] intermediateSecondTranslation = new String[getResources().getStringArray(R.array.intermediate_words).length];
        String[] advanceSecondTranslation = new String[getResources().getStringArray(R.array.advanced_words).length];

        if(languageId == 0){

            for(int i = 0; i < getResources().getStringArray(R.array.beginner_words).length; i++){


                beginnerSecondTranslation[i] = "";
            }

        }

        if(languageId == 1){

            beginnerSecondTranslation = getResources().getStringArray(R.array.beginner_spanish);
            intermediateSecondTranslation = getResources().getStringArray(R.array.intermediate_spanish);
            advanceSecondTranslation = getResources().getStringArray(R.array.advance_spanish);
        }
        if(languageId == 3){

            beginnerSecondTranslation = getResources().getStringArray(R.array.beginner_bengali);
            intermediateSecondTranslation = getResources().getStringArray(R.array.intermediate_bengali);
            advanceSecondTranslation = getResources().getStringArray(R.array.advance_bengali);
        }
        if(languageId == 2){

            beginnerSecondTranslation = getResources().getStringArray(R.array.beginner_hindi);
            intermediateSecondTranslation = getResources().getStringArray(R.array.intermediate_hindi);
            advanceSecondTranslation = getResources().getStringArray(R.array.advance_hindi);
        }

        int aWordSize = aWord.size();
        int bWordSize = bWord.size();
        int iWordSize = iWord.size();

        String[] beginnerWordArray = getResources().getStringArray(R.array.beginner_words);
        String[] beginnerTranslationArray = getResources().getStringArray(R.array.beginner_translation);
        String[] beginnerPronunciationArray = getResources().getStringArray(R.array.beginner_pronunciation);
        String[] beginnerGrammarArray = getResources().getStringArray(R.array.beginner_grammar);
        String[] beginnerExampleArray1 = getResources().getStringArray(R.array.beginner_example1);
        String[] beginnerExampleArray2 = getResources().getStringArray(R.array.beginner_example2);
        String[] beginnerExampleArray3 = getResources().getStringArray(R.array.beginner_example3);

        String[] intermediateWordArray = getResources().getStringArray(R.array.intermediate_words);
        String[] intermediateTranslationArray = getResources().getStringArray(R.array.intermediate_translation);
        String[] intermediatePronunciationArray = getResources().getStringArray(R.array.intermediate_pronunciation);
        String[] intermediateGrammarArray = getResources().getStringArray(R.array.intermediate_grammar);
        String[] intermediateExampleArray1 = getResources().getStringArray(R.array.intermediate_example1);
        String[] intermediateExampleArray2 = getResources().getStringArray(R.array.intermediate_example2);
        String[] intermediateExampleArray3 = getResources().getStringArray(R.array.intermediate_example3);

        String[] advanceWordArray = getResources().getStringArray(R.array.advanced_words);
        String[] advanceTranslationArray = getResources().getStringArray(R.array.advanced_translation);
        String[] advancePronunciationArray = getResources().getStringArray(R.array.advanced_pronunciation);
        String[] advanceGrammarArray = getResources().getStringArray(R.array.advanced_grammar);
        String[] advanceExampleArray1 = getResources().getStringArray(R.array.advanced_example1);
        String[] advanceExampleArray2 = getResources().getStringArray(R.array.advanced_example2);
        String[] advanceExampleArray3 = getResources().getStringArray(R.array.advanced_example3);


        for(int i = 0; i < aWordSize; i++){






            if(aWord.get(i).equalsIgnoreCase("True")){

                Word word = new Word(advanceWordArray[i],advanceTranslationArray[i],advanceSecondTranslation[i],advancePronunciationArray[i],advanceGrammarArray[i],advanceExampleArray1[i],advanceExampleArray2[i], advanceExampleArray3[i],aWordDatabasePosition.get(i),"Advance");
                words.add(word);

            }

        }

        for(int i =0 ; i < bWordSize; i++){

            if(bWord.get(i).equalsIgnoreCase("True")){

                Word word = new Word(beginnerWordArray[i],beginnerTranslationArray[i],beginnerSecondTranslation[i],beginnerPronunciationArray[i],beginnerGrammarArray[i],beginnerExampleArray1[i],beginnerExampleArray2[i],beginnerExampleArray3[i],bWordDatabasePosition.get(i),"Beginner");

                words.add(word);
            }

        }

        for(int i =0 ; i < iWordSize; i++){

            if(iWord.get(i).equalsIgnoreCase("True")){

                Word word = new Word(intermediateWordArray[i],intermediateTranslationArray[i],intermediateSecondTranslation[i],intermediatePronunciationArray[i],intermediateGrammarArray[i],intermediateExampleArray1[i],intermediateExampleArray2[i],intermediateExampleArray3[i],iWordDatabasePosition.get(i),"Intermediate");
                words.add(word);

            }

        }

        //Toast.makeText(this,words.get(0).getWord(),Toast.LENGTH_SHORT).show();



    }

    public List<Word> getLearnedWords(){

        List<Word> getWords = new ArrayList<>();
        String level = sp.getString("level","beginner");
        int languageId = sp.getInt("language",0);

        int LearnedCount = sp.getInt(level,0);

        if(level.equalsIgnoreCase("beginner")){

            String[]  beginnerWordArray= getResources().getStringArray(R.array.beginner_words);
            String[] beginnerTranslationArray = getResources().getStringArray(R.array.beginner_translation);
            String[] beginnerPronunciationArray = getResources().getStringArray(R.array.beginner_pronunciation);
            String[] beginnerGrammarArray = getResources().getStringArray(R.array.beginner_grammar);
            String[] beginnerExampleArray1 = getResources().getStringArray(R.array.beginner_example1);
            String[] beginnerExampleArray2 = getResources().getStringArray(R.array.beginner_example2);
            String[] beginnerExampleArray3 = getResources().getStringArray(R.array.beginner_example3);
            String[] extraArray = new String[getResources().getStringArray(R.array.beginner_words).length];

            if(languageId == 1){

                extraArray = getResources().getStringArray(R.array.beginner_spanish);
            }
            if(languageId == 2){


                extraArray = getResources().getStringArray(R.array.beginner_hindi);
            }
            if(languageId == 3){

                extraArray = getResources().getStringArray(R.array.beginner_bengali);

            }


            for(int i = 0 ; i < LearnedCount; i++){

                getWords.add(new Word(beginnerWordArray[i],beginnerTranslationArray[i],extraArray[i],beginnerPronunciationArray[i],beginnerGrammarArray[i],beginnerExampleArray1[i], beginnerExampleArray2[i],beginnerExampleArray3[i],"beginner",0,i));

            }



        }

        if(level.equalsIgnoreCase("intermediate")){


            String[]  beginnerWordArray= getResources().getStringArray(R.array.intermediate_words);
            String[] beginnerTranslationArray = getResources().getStringArray(R.array.intermediate_translation);
            String[] beginnerPronunciationArray = getResources().getStringArray(R.array.intermediate_pronunciation);
            String[] beginnerGrammarArray = getResources().getStringArray(R.array.intermediate_grammar);
            String[] beginnerExampleArray1 = getResources().getStringArray(R.array.intermediate_example1);
            String[] beginnerExampleArray2 = getResources().getStringArray(R.array.intermediate_example2);
            String[] beginnerExampleArray3 = getResources().getStringArray(R.array.intermediate_example3);
            String[] extraArray = new String[getResources().getStringArray(R.array.intermediate_words).length];

            if(languageId == 1){

                extraArray = getResources().getStringArray(R.array.intermediate_spanish);
            }
            if(languageId == 2){


                extraArray = getResources().getStringArray(R.array.intermediate_hindi);
            }
            if(languageId == 3){

                extraArray = getResources().getStringArray(R.array.intermediate_bengali);

            }


            for(int i = 0 ; i < LearnedCount; i++) {

                getWords.add(new Word(beginnerWordArray[i], beginnerTranslationArray[i], extraArray[i], beginnerPronunciationArray[i], beginnerGrammarArray[i], beginnerExampleArray1[i], beginnerExampleArray2[i], beginnerExampleArray3[i], "beginner", 0, i));

            }

        }


        if(level.equalsIgnoreCase("advance")){


            String[]  beginnerWordArray= getResources().getStringArray(R.array.advanced_words);
            String[] beginnerTranslationArray = getResources().getStringArray(R.array.advanced_translation);
            String[] beginnerPronunciationArray = getResources().getStringArray(R.array.advanced_pronunciation);
            String[] beginnerGrammarArray = getResources().getStringArray(R.array.advanced_grammar);
            String[] beginnerExampleArray1 = getResources().getStringArray(R.array.advanced_example1);
            String[] beginnerExampleArray2 = getResources().getStringArray(R.array.advanced_example2);
            String[] beginnerExampleArray3 = getResources().getStringArray(R.array.advanced_example3);
            String[] extraArray = new String[getResources().getStringArray(R.array.advanced_words).length];

            if(languageId == 1){

                extraArray = getResources().getStringArray(R.array.advance_spanish);
            }
            if(languageId == 2){


                extraArray = getResources().getStringArray(R.array.advance_hindi);
            }
            if(languageId == 3){

                extraArray = getResources().getStringArray(R.array.advance_bengali);

            }


            for(int i = 0 ; i < LearnedCount; i++) {

                getWords.add(new Word(beginnerWordArray[i], beginnerTranslationArray[i], extraArray[i], beginnerPronunciationArray[i], beginnerGrammarArray[i], beginnerExampleArray1[i], beginnerExampleArray2[i], beginnerExampleArray3[i], "beginner", 0, i));

            }

        }


        return getWords;

    }

//    private Boolean showInterstitialAd(Boolean isAdShown){
//
//        if(mPublisherInterstitialAd.isLoaded()){
//
//
//
//            if( isAdShown == false){
//
//                if( cb != 1){
//
//                    ///------------ad remove
//
//                   mPublisherInterstitialAd.show();
//                }
//
//
//
//                isAdShown = true;
//            }
//
//
//        }
//        return isAdShown;
//
//    }
}
