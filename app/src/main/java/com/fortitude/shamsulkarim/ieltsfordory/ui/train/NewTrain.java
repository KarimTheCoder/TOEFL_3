package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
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
import android.widget.ImageView;
import android.widget.TextView;

import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.NewTrainRecyclerView;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.github.clans.fab.FloatingActionButton;
import com.muddzdev.styleabletoastlibrary.StyleableToast;
import com.yarolegovich.lovelydialog.LovelyStandardDialog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import mehdi.sakout.fancybuttons.FancyButton;

public class NewTrain extends AppCompatActivity implements View.OnClickListener, TextToSpeech.OnInitListener{

    private String[] wordArray, translationArray,grammarArray,pronunArray,example1array,example2Array,example3Array, spanish;
    private CardView wordCard, answerCard1, answerCard2, answerCard3, answerCard4;
    private TextView wordView, answerView1, answerView2, answerView3, answerView4, wordViewMiddle;
    private FloatingActionButton fab;
    private ImageView eggBackground;
    private View trainCircle1, trainCircle2, trainCircle3, trainCircle4;
    private TextToSpeech tts;
    private FancyButton speak;
    private int lastMistake = 13;
    private int mistakes = 0;
    private SharedPreferences sp;
    private ArrayList<Word> words, fiveWords;
    private RoundCornerProgressBar progress1;
    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private String level;
    private int wordsPerSession = 5;
    private int FIVE_WORD_SIZE = 0;
    private boolean IsWrongAnswer = true;
    private int showCycle = 0;
    private int quizCycle = 0;
    private int color = 0;
    private int languageId = 0;
    private int repeatPerSession = 5;
    private int totalCycle = 0;
    private int[] mistakeCollector;
    private int noshowads = 0;
    private int nextCount = 0;
    private int progressCount = 0;
    private boolean next  = true;
    private boolean  alreadyclicked = true;
    private boolean progress = false;
    private int totalMistakeCount, totalCorrects;
    private boolean soundState = true;
    private int cb;
    private boolean isAdShown1 = false;








    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_new_train);

//        NewTrain.this.startActivity(new Intent(getApplicationContext(), TrainFinishedActivity.class));
//        NewTrain.this.finish();




        sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        level = sp.getString("level","NOTHING");
        languageId = sp.getInt("language",0);
        soundState = sp.getBoolean("soundState",true);
        noshowads = sp.getInt("noshowads",0);

        if(!sp.contains("totalWrongCount"+level)){

            sp.edit().putInt("totalWrongCount"+level,0).apply();



        }else {
            totalMistakeCount = sp.getInt("totalWrongCount"+level,0);
            totalCorrects =  sp.getInt("totalCorrects",0);
            cb = sp.getInt("cb",0);


        }

        // ad remove

//        mPublisherInterstitialAd = new PublisherInterstitialAd(this);
//        mPublisherInterstitialAd.setAdUnitId("ca-app-pub-7815894766256601/7234792738");
//        mPublisherInterstitialAd.loadAd(new PublisherAdRequest.Builder().build());




        tts = new TextToSpeech(this, this);


                initialization();
                gettingResources();
                initializingWords();
                showWords(showCycle);

        mistakeCollector = new int[fiveWords.size()];

        for(int i = 0; i < mistakeCollector.length; i ++){

            mistakeCollector[i] = 0;
        }
        //Toast.makeText(this,"fiveWordsize: "+fiveWords.size(),Toast.LENGTH_SHORT).show();

        sp.edit().putInt("fiveWordSize",fiveWords.size()).apply();

        noshowads++;

        sp.edit().putInt("noshowads",noshowads).apply();



        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {


            @Override
            public void handleOnBackPressed() {


                new LovelyStandardDialog(NewTrain.this)
                        .setTopColorRes(R.color.colorPrimary)
                        .setButtonsColorRes(R.color.colorPrimary)
                        .setIcon(R.drawable.ic_leave)
                        .setTitle("Do you want to leave this session, "+sp.getString("userName","Boo")+"?")
                        .setMessage("Leaving this session will make you lose your progress")
                        .setPositiveButton(android.R.string.ok, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                NewTrain.this.startActivity(new Intent(NewTrain.this, MainActivity.class));
                                NewTrain.this.finish();
                            }
                        })
                        .setNegativeButton(android.R.string.no, null)
                        .show();

            }
        });

    }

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


//
//
//        if(!alreadyclicked && !next){
//
//            next = true;
//
//
//            T.scheduleAtFixedRate(new TimerTask() {
//                @Override
//                public void run() {
//                    runOnUiThread(new Runnable()
//                    {
//                        @Override
//                        public void run()
//                        {
//
//                            nextCount++;
////                            fab.setProgress(nextCount,true);
//
//                            if( nextCount == 5){
//                                nextCount = 0;
//                                alreadyclicked = true;
//                                cancel();
//                            }
//                        }
//                    });
//                }
//            }, 1000, 1000);
//
//
//        }
//
//
//
        if( alreadyclicked){
            toNextWord(v);
            alreadyclicked = false;
            next = false;
        }







    }


    public void settingNextProgress(){
        final Handler handler = new Handler();

        handler.post(new Runnable() {

            int i = 0;
            @Override
            public void run() {
                i++;




                if( i <= 5){
                    fab.setProgress(i,true);
                    alreadyclicked = true;
                }
                handler.postDelayed(this,1000l);

            }
        });



    }


    public void toNextWord(View view){
        if (showCycle >= FIVE_WORD_SIZE){
            // ad remvoe

            //isAdShown1 = showInterstitialAd(isAdShown1);

            answerCard1.setVisibility(View.VISIBLE);
            answerCard2.setVisibility(View.VISIBLE);
            answerCard3.setVisibility(View.VISIBLE);
            answerCard4.setVisibility(View.VISIBLE);
            speak.setVisibility(View.VISIBLE);
            wordView.setText(fiveWords.get(quizCycle).getWord());

            quizWords(quizCycle, view);

        }

        showWords(showCycle);

    }
    @Override
    public void onClick(View v) {

        if( v== speak){

            String word = wordView.getText().toString();
            if(showCycle < FIVE_WORD_SIZE+1){

                word = wordView.getText().toString();

                tts.setLanguage(Locale.US);
                tts.speak(word, TextToSpeech.QUEUE_ADD, null,null);

                if(showCycle == FIVE_WORD_SIZE){
                    showCycle++;
                }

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

    private void showWords(int showCycle){

        Handler handler = new Handler();

            if( showCycle < FIVE_WORD_SIZE){

                wordView.setText(fiveWords.get(showCycle).getWord());
//                wordViewMiddle.setText(fiveWords.get(showCycle).getWord());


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

    private void quizWords(int quizCycle, View v){


        if(quizCycle == 0){

            answerCardAnimation();
        }
        if(showCycle >= FIVE_WORD_SIZE|| quizCycle <= (FIVE_WORD_SIZE*repeatPerSession)-1){



            answerCard1.setVisibility(View.VISIBLE);
            answerCard2.setVisibility(View.VISIBLE);
            answerCard3.setVisibility(View.VISIBLE);
            answerCard4.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.INVISIBLE);
            fab.animate().scaleX(0f).scaleY(0f).setDuration(350L).setInterpolator(new AnticipateOvershootInterpolator());


            checkingAnswer(v);
            cycleQuiz(quizCycle,v);
        }


    }

    private void initialization(){
        //Typeface comfortaRegular = Typeface.createFromAsset(getAssets(),"fonts/Comfortaa-Regular.ttf");

        recyclerView = findViewById(R.id.train_recyclerView);
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        wordsPerSession = sp.getInt("wordsPerSession",5);
        repeatPerSession = sp.getInt("repeatationPerSession",5);

        wordCard =    findViewById(R.id.wordCard);
        wordView =    findViewById(R.id.train_word);
        answerCard1 = findViewById(R.id.answer_card1);
        answerCard2 = findViewById(R.id.answer_card2);
        answerCard3 = findViewById(R.id.answer_card3);
        answerCard4 = findViewById(R.id.answer_card4);
        answerView1 = findViewById(R.id.train_answer_text1);
        answerView2 = findViewById(R.id.train_answer_text2);
        answerView3 = findViewById(R.id.train_answer_text3);
        answerView4 = findViewById(R.id.train_answer_text4);
        speak =       findViewById(R.id.train_speaker_icon);
        speak.setVisibility(View.INVISIBLE);

        fab = findViewById(R.id.train_fab);
        fab.setMax(5);
        progress1 = findViewById(R.id.progress_1);
        progress1.setSecondaryProgressColor(ContextCompat.getColor(this,R.color.colorPrimaryDark));
        progress1.setProgressColor(ContextCompat.getColor(this,R.color.colorPrimary));
        progress1.setProgressBackgroundColor(ContextCompat.getColor(this,(R.color.grey)));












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

    }

    private void gettingResources() {




        if(level.equalsIgnoreCase("beginner") ){




            wordArray = getResources().getStringArray(R.array.beginner_words);
            translationArray = getResources().getStringArray(R.array.beginner_translation);

            grammarArray =  getResources().getStringArray(R.array.beginner_grammar);
            pronunArray =  getResources().getStringArray(R.array.beginner_pronunciation);
            example1array = getResources().getStringArray(R.array.beginner_example1);
            example2Array = getResources().getStringArray(R.array.beginner_example2);
            example3Array = getResources().getStringArray(R.array.beginner_example3);
            if(languageId == 1){

                spanish = getResources().getStringArray(R.array.beginner_spanish);
            }
            if(languageId == 2){

                spanish = getResources().getStringArray(R.array.beginner_hindi);
            }
            if(languageId == 3){

                spanish = getResources().getStringArray(R.array.beginner_bengali);
            }

        }



        else if(level.equalsIgnoreCase("intermediate")){


            wordArray = getResources().getStringArray(R.array.intermediate_words);
            translationArray = getResources().getStringArray(R.array.intermediate_translation);
            spanish = getResources().getStringArray(R.array.intermediate_spanish);
            grammarArray =  getResources().getStringArray(R.array.intermediate_grammar);
            pronunArray =  getResources().getStringArray(R.array.intermediate_pronunciation);
            example1array = getResources().getStringArray(R.array.intermediate_example1);
            example2Array = getResources().getStringArray(R.array.intermediate_example2);
            example3Array = getResources().getStringArray(R.array.intermediate_example3);


            if(languageId == 1){

                spanish = getResources().getStringArray(R.array.intermediate_spanish);
            }
            if(languageId == 2){

                spanish = getResources().getStringArray(R.array.intermediate_hindi);
            }
            if(languageId == 3){

                spanish = getResources().getStringArray(R.array.intermediate_bengali);
            }



        }
        else if(level.equalsIgnoreCase("advance")){


            wordArray = getResources().getStringArray(R.array.advanced_words);
            translationArray = getResources().getStringArray(R.array.advanced_translation);
            spanish = getResources().getStringArray(R.array.advance_spanish);
            grammarArray =  getResources().getStringArray(R.array.advanced_grammar);
            pronunArray =  getResources().getStringArray(R.array.advanced_pronunciation);
            example1array = getResources().getStringArray(R.array.advanced_example1);
            example2Array = getResources().getStringArray(R.array.advanced_example2);
            example3Array = getResources().getStringArray(R.array.advanced_example3);

            if(languageId == 1){

                spanish = getResources().getStringArray(R.array.advance_spanish);
            }
            if(languageId == 2){

                spanish = getResources().getStringArray(R.array.advance_hindi);
            }
            if(languageId == 3){

                spanish = getResources().getStringArray(R.array.advance_bengali);
            }



        }




    }

    private  void initializingWords(){

        words = new ArrayList<>();


        SharedPreferences sp = this.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        if(!sp.contains(level)){
            sp.edit().putInt(level,0).apply();
        }
        int countWords = sp.getInt(level,0);

        //Toast.makeText(this, "learnedWords"+countWords+" level"+level, Toast.LENGTH_SHORT).show();




        for (int i = 0; i < wordArray.length; i++) {
            if(languageId > 0){
                words.add(new Word(wordArray[i], translationArray[i],spanish[i], pronunArray[i],grammarArray[i],example1array[i],example2Array[i],example3Array[i],""));

            }
            else{

                words.add(new Word(wordArray[i], translationArray[i],"", pronunArray[i],grammarArray[i],example1array[i],example2Array[i],example3Array[i],""));

            }

        }
//
//        for (int j = 0; j < words.size(); j++) {
//            if (learnedWords.size() > 0) {
//                if (words.contains(learnedWords.get(j))) {
//
//                    words.remove(words.indexOf(learnedWords.get(j)));
//                }
//
//            }
//        }
        wordsPerSession += countWords;

        if( wordsPerSession > words.size()){
            wordsPerSession = words.size();
        }



        if(wordsPerSession <= words.size()){
            for ( int k = countWords; k < wordsPerSession; k++) {
                fiveWords.add(words.get(k));
            }
        }
        if(countWords >= words.size()){



            Intent intent = new Intent(this,NoWordLeft.class);
            this.startActivity(intent);
            this.finish();
        }

        sp.edit().putInt("fiveWordSize",fiveWords.size()).apply();
        FIVE_WORD_SIZE = fiveWords.size();
        progress1.setMax(FIVE_WORD_SIZE+(FIVE_WORD_SIZE*repeatPerSession));
        progress1.setSecondaryProgress(FIVE_WORD_SIZE);



    }

    private void answerCardAnimation(){


                answerCard1.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
                answerCard2.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
                answerCard3.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());
                answerCard4.animate().translationY(0f).alpha(1f).setDuration(500L).setInterpolator(new AccelerateDecelerateInterpolator());



    }

    private void cycleQuiz(int quizCycle, View v){


        if(this.quizCycle <= (FIVE_WORD_SIZE*repeatPerSession)-1){

            ArrayList<Word> answers = gettingAnswer();
            if(!IsWrongAnswer){
                IsWrongAnswer = true;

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
        if( quizCycle == FIVE_WORD_SIZE ){

            quizCycle = 0;
        }

        ArrayList<Word> answers = new ArrayList<>();


        if( this.quizCycle <=(FIVE_WORD_SIZE*repeatPerSession)-1){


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



        String answer = "";


        if(this.quizCycle < (FIVE_WORD_SIZE*repeatPerSession)){

            if(languageId == 0){
                answer = fiveWords.get(quizCycle).getTranslation().toString();
            }
            else {
                answer = fiveWords.get(quizCycle).getExtra().toString();

            }




        if(v == answerCard1){

            if(answerView1.getText().toString().equalsIgnoreCase(answer)){
                StyleableToast.makeText(this, "Correct!", 10, R.style.correct).show();

                this.quizCycle++;

                this.totalCycle++;

                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.correct);
                    mPlayer2.start();
                }
                totalCorrects++;

                answerCardAnimation2();

            }else {

                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                    mPlayer2.start();
                }

                mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;

                wrongAnswerAnimation();

                mistakes++;
                totalMistakeCount++;

                if( lastMistake == quizCycle){
                    StyleableToast.makeText(this, "wrong answer again",10, R.style.wrong_again).show();


                }else {


                    
                    lastMistake = quizCycle;
                    if(mistakes <= 3){

                        StyleableToast.makeText(this, "Chicken brain", 10, R.style.wrong).show();

                    }
                    if(mistakes >= 4){
                        StyleableToast.makeText(this, "Mama mia! wrong answer", 10, R.style.MyToast).show();

                    }
                }








        } }

         if(v == answerCard2) {

             if (answerView2.getText().toString().equalsIgnoreCase(answer)) {
                 StyleableToast.makeText(this, "Correct!", 10, R.style.correct).show();
                 this.quizCycle++;

                 this.totalCycle++;
                 if(soundState){
                     mPlayer2= MediaPlayer.create(this, R.raw.correct);
                     mPlayer2.start();
                 }
                 totalCorrects++;

                 answerCardAnimation2();

             } else {


                 mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;
                 wrongAnswerAnimation();
                 if(soundState){
                     mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                     mPlayer2.start();
                 }


                 mistakes++;
                 totalMistakeCount++;

                 if( lastMistake == quizCycle){
                     StyleableToast.makeText(this, "wrong answer again", 10, R.style.wrong_again).show();


                 }else {

                     lastMistake = quizCycle;
                     if(mistakes <= 3){

                         StyleableToast.makeText(this, "Chicken brain", 10, R.style.wrong).show();

                     }
                     if(mistakes >= 4){
                         StyleableToast.makeText(this, "Mama mia! wrong answer", 10, R.style.MyToast).show();

                     }
                 }


             }
         }

        if(v == answerCard3){

            if(answerView3.getText().toString().equalsIgnoreCase(answer)){

                StyleableToast.makeText(this, "Correct!", 10, R.style.correct).show();
                this.quizCycle++;

                this.totalCycle++;
                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.correct);
                    mPlayer2.start();
                }
                totalCorrects++;

                answerCardAnimation2();

            }else {
                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                    mPlayer2.start();
                }

                mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;

                wrongAnswerAnimation();


                mistakes++;
                totalMistakeCount++;

                if( lastMistake == quizCycle){
                    StyleableToast.makeText(this, "Wrong answer again", 10, R.style.wrong_again).show();


                }else {

                    lastMistake = quizCycle;
                    if(mistakes <= 3){

                        StyleableToast.makeText(this, "Chicken brain", 10, R.style.wrong).show();

                    }
                    if(mistakes >= 4){
                        StyleableToast.makeText(this, "Mama mia! wrong answer", 10, R.style.MyToast).show();

                    }
                }

            }


        }
        if(v == answerCard4){

            if(answerView4.getText().toString().equalsIgnoreCase(answer)){

                StyleableToast.makeText(this, "Correct!", 10, R.style.correct).show();
                this.quizCycle++;

                this.totalCycle++;
                answerCardAnimation2();
                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.correct);
                    mPlayer2.start();
                }
                totalCorrects++;

                cycleQuiz(quizCycle, v);



            }else {
                if(soundState){
                    mPlayer2= MediaPlayer.create(this, R.raw.incorrect);
                    mPlayer2.start();
                }


                mistakeCollector[quizCycle] = mistakeCollector[quizCycle]+1;

                wrongAnswerAnimation();


                mistakes++;
                totalMistakeCount++;

                if( lastMistake == quizCycle){
                    StyleableToast.makeText(this, "wrong answer again?", 10, R.style.wrong_again).show();


                }else {

                    lastMistake = quizCycle;
                    if(mistakes <= 3){

                        StyleableToast.makeText(this, "Chicken brain", 10, R.style.wrong).show();

                    }
                    if(mistakes >= 4){
                        StyleableToast.makeText(this, "Mama mia! Wrong answer", 10, R.style.MyToast).show();

                    }
                }

            }


        }

        }



        progress1.setProgress(totalCycle+showCycle);

        if( quizCycle == FIVE_WORD_SIZE ){

            quizCycle = 0;
        }
        wordView.setText(fiveWords.get(quizCycle).getWord());

        if (totalCycle == (FIVE_WORD_SIZE*repeatPerSession)){
            // isAdShown1 = showInterstitialAd(isAdShown1);

            int pos = getMostMistakenWord(mistakeCollector);
            sp.edit().putInt("NTmistakes",mistakes).apply();
            sp.edit().putInt("totalWrongCount"+level,totalMistakeCount).apply();
            sp.edit().putInt("totalCorrects",totalCorrects).apply();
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

                    NewTrain.this.startActivity(new Intent(getApplicationContext(), TrainFinishedActivity.class));
                    NewTrain.this.finish();
                }
            }, 200L);



        }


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
//
//        wordViewMiddle.setText("");
//        wordViewMiddle.setVisibility(View.INVISIBLE);
        answerCard1.setVisibility(View.INVISIBLE);
        answerCard2.setVisibility(View.INVISIBLE);
        answerCard3.setVisibility(View.INVISIBLE);
        answerCard4.setVisibility(View.INVISIBLE);
        wordView.setVisibility(View.VISIBLE);
        speak.setVisibility(View.INVISIBLE);


        wordView.setText(fiveWords.get(quizCycle).getWord());
//        wordViewMiddle.setText(fiveWords.get(quizCycle).getWord());

        DefExamAnimation();
        adapter = new NewTrainRecyclerView(this,fiveWords.get(quizCycle));
        recyclerView.setAdapter(adapter);

//        DisplayMetrics dm = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(dm);
//        float width = dm.widthPixels;
//        float height = dm.heightPixels;
//
//        final ValueAnimator va = ValueAnimator.ofFloat(height,0);
//
//        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){
//
//            @Override
//            public void onAnimationUpdate(ValueAnimator valueAnimator) {
//
//                float value = (float)valueAnimator.getAnimatedValue();
//                recyclerView.setTranslationY(value/10);
//            }
//        });
//
//
//        va.setRepeatMode(ValueAnimator.REVERSE);
//        va.setInterpolator(new DecelerateInterpolator());
//        va.setDuration(400L);
//        va.start();


    }

    @Override
    public void onInit(int status) {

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
//                    // ad remove
//                    mPublisherInterstitialAd.show();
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


}




