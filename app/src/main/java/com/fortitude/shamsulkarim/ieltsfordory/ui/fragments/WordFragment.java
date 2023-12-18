package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;


import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Spinner;

import com.arlib.floatingsearchview.FloatingSearchView;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.fragments.WordRecyclerViewAdapter;

import java.util.ArrayList;
import java.util.List;


/**
 * A simple {@link Fragment} subclass.
 */
public class WordFragment extends Fragment {
    private RecyclerView recyclerView;
    private WordRecyclerViewAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private ArrayList<Object> words = new ArrayList<>();
    private List<String> beginnerFav;
    Toolbar toolbar;
    BeginnerWordDatabase beginnerDatabase;
    IntermediatewordDatabase intermediatewordDatabase;
    AdvancedWordDatabase advancedWordDatabase;
    SharedPreferences sp;
    boolean connected = false;
    int languageId;
    Spinner spinner;
    int beginnerPos;
    private FloatingSearchView sv;

    public WordFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_new_word,container,false);

        toolbar = (Toolbar)v.findViewById(R.id.word_toolbar);
        toolbar.setTitle("WORDS");
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(),R.color.beginnerS));
        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        activity.setSupportActionBar(toolbar);
        sv= (FloatingSearchView) v.findViewById(R.id.mSearch);


                sp = getContext().getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
                languageId = sp.getInt("language",0);
                beginnerFav = new ArrayList<>();
                beginnerDatabase = new BeginnerWordDatabase(getContext());
                intermediatewordDatabase = new IntermediatewordDatabase(getContext());
                advancedWordDatabase = new AdvancedWordDatabase(getContext());
                spinner = (Spinner)v.findViewById(R.id.word_spinner);
                int selection = 0;

                if (!sp.contains("prevWordSelection")) {



                    sp.edit().putInt("prevWordSelection", 0).apply();
                    sp.edit().putInt("wordBeginnerScrollPosition",0).apply();

                } else {

                    selection = sp.getInt("prevWordSelection", 0);
                    beginnerPos = sp.getInt("wordBeginnerScrollPosition",0);
                }

                if(selection == 0){

                    beginnerWordInitialization2(getView());
                    recyclerView = (RecyclerView) v.findViewById(R.id.new_recycler_view);
                    layoutManager = new LinearLayoutManager(getContext());
                    recyclerView.setLayoutManager(layoutManager);
                    recyclerView.setHasFixedSize(true);
                    adapter = new WordRecyclerViewAdapter(getContext(), words);
                    recyclerView.setAdapter(adapter);
                    recyclerView.setVerticalScrollbarPosition(beginnerPos);

                }
                if( selection == 1){

                    intermediateWordInitialization(getView());
                    recyclerView = (RecyclerView) v.findViewById(R.id.new_recycler_view);
                    layoutManager = new LinearLayoutManager(getContext());
                    recyclerView.setLayoutManager(layoutManager);
                    recyclerView.setHasFixedSize(true);
                    adapter = new WordRecyclerViewAdapter(getContext(), words);
                    recyclerView.setAdapter(adapter);

                }

                if( selection == 2){

                    advanceWordInitialization(getView());
                    recyclerView = (RecyclerView) v.findViewById(R.id.new_recycler_view);
                    layoutManager = new LinearLayoutManager(getContext());
                    recyclerView.setLayoutManager(layoutManager);
                    recyclerView.setHasFixedSize(true);
                    adapter = new WordRecyclerViewAdapter(getContext(), words);
                    recyclerView.setAdapter(adapter);

                }

               recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                   @Override
                   public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                       super.onScrolled(recyclerView, dx, dy);

                       beginnerPos +=dy;

                       sp.edit().putInt("wordBeginnerScrollPosition",beginnerPos).apply();
                   }
               });



                languageId = sp.getInt("language",0);
                spinner.setSelection(selection);


                spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {




                        if (i == 0) {


                            sp.edit().putInt("prevWordSelection", 0).apply();
                            beginnerWordInitialization2(getView());
                            recyclerView = (RecyclerView) getView().findViewById(R.id.new_recycler_view);

                            layoutManager = new LinearLayoutManager(getContext());
                            recyclerView.setLayoutManager(layoutManager);
                            recyclerView.setHasFixedSize(true);
                            adapter = new WordRecyclerViewAdapter(getContext(), words);
                            recyclerView.setAdapter(adapter);
                            recyclerView.setVerticalScrollbarPosition(beginnerPos);

                        }
                        if (i == 1) {


                            sp.edit().putInt("prevWordSelection", 1).apply();
                            intermediateWordInitialization(getView());
                            recyclerView = (RecyclerView) getView().findViewById(R.id.new_recycler_view);
                            layoutManager = new LinearLayoutManager(getContext());
                            recyclerView.setLayoutManager(layoutManager);
                            recyclerView.setHasFixedSize(true);
                            adapter = new WordRecyclerViewAdapter(getContext(), words);
                            recyclerView.setAdapter(adapter);
                        }

                        if (i == 2) {

                            sp.edit().putInt("prevWordSelection", 2).apply();
                            advanceWordInitialization(getView());
                            recyclerView = (RecyclerView) getView().findViewById(R.id.new_recycler_view);
                            layoutManager = new LinearLayoutManager(getContext());
                            recyclerView.setLayoutManager(layoutManager);
                            recyclerView.setHasFixedSize(true);
                            adapter = new WordRecyclerViewAdapter(getContext(), words);
                            recyclerView.setAdapter(adapter);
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
//        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
//            @Override
//            public boolean onQueryTextSubmit(String query) {
//                return false;
//            }
//
//            @Override
//            public boolean onQueryTextChange(String query) {
//                //FILTER AS YOU TYPE
//                adapter.getFilter().filter(query);
//                return false;
//            }
//        });




        return v;
    }




    private void beginnerWordInitialization2(View v) {

        words.clear();
        String[] extraArray = new String[getResources().getStringArray(R.array.beginner_words).length];
        String[] beginnerWordArray = getResources().getStringArray(R.array.beginner_words);
        String[] beginnerTranslationArray = getResources().getStringArray(R.array.beginner_translation);
        String[] beginnerPronunciationArray = getResources().getStringArray(R.array.beginner_pronunciation);
        String[] beginnerGrammarArray = getResources().getStringArray(R.array.beginner_grammar);
        String[] beginnerExampleArray1 = getResources().getStringArray(R.array.beginner_example1);


        if(languageId == 1){


            extraArray = getResources().getStringArray(R.array.beginner_spanish);
        }
        if(languageId == 3){


            extraArray = getResources().getStringArray(R.array.beginner_bengali);
        }
        if(languageId == 2){


            extraArray = getResources().getStringArray(R.array.beginner_hindi);
        }



        int len = getResources().getStringArray(R.array.beginner_words).length;

        int[] favNum = beginnerFavoriteWordChecker();

        for (int i = 0; i < len; i++) {

            words.add(new Word(beginnerWordArray[i], beginnerTranslationArray[i], extraArray[i], beginnerPronunciationArray[i], beginnerGrammarArray[i], beginnerExampleArray1[i], "beginner", favNum[i],i));

        }




    }
    private void intermediateWordInitialization(View v) {
        words.clear();


        String[] extraArray= new String[getResources().getStringArray(R.array.intermediate_words).length];
        String[] intermediateWordArray = getResources().getStringArray(R.array.intermediate_words);
        String[] intermediateTranslationArray = getResources().getStringArray(R.array.intermediate_translation);
        String[] intermediatePronunciationArray = getResources().getStringArray(R.array.intermediate_pronunciation);
        String[] intermediateGrammarArray = getResources().getStringArray(R.array.intermediate_grammar);
        String[] intermediateExampleArray1 = getResources().getStringArray(R.array.intermediate_example1);



        if(languageId == 1){


            extraArray = getResources().getStringArray(R.array.intermediate_spanish);
        }
        if(languageId == 3){


            extraArray = getResources().getStringArray(R.array.intermediate_bengali);
        }
        if(languageId == 2){


            extraArray = getResources().getStringArray(R.array.intermediate_hindi);
        }


        int[] favNum = intermediateFavoriteWordChecker();
        int intermediateLen = getResources().getStringArray(R.array.intermediate_words).length;

        int word = intermediateWordArray.length;
        int translation = intermediateTranslationArray.length;
        int pronunciation = intermediatePronunciationArray.length;
        int grammar = intermediateGrammarArray.length;
        int example = intermediateExampleArray1.length;

     //  Toast.makeText(getContext(),"extraArray "+extraArray.length+" word: "+ word+" translation: "+translation+" pronunciation: "+pronunciation+" grammar: "+ grammar+" example: "+example,Toast.LENGTH_LONG).show();



        for (int i = 0; i < intermediateLen-1; i++) {

           words.add(new Word(intermediateWordArray[i], intermediateTranslationArray[i], extraArray[i], intermediatePronunciationArray[i], intermediateGrammarArray[i], intermediateExampleArray1[i], "intermediate", favNum[i],i));

        }



        if (connected) {

//            addNativeExpressAds();

        }


        if (connected) {


//            setUpAndLoadNativeExpressAds();
        }



    }
    private void advanceWordInitialization(View v) {

        words.clear();


        String[] extraArray = new String[getResources().getStringArray(R.array.beginner_words).length];
        String[] advanceWordArray = getResources().getStringArray(R.array.advanced_words);
        String[] advanceTranslationArray = getResources().getStringArray(R.array.advanced_translation);
        String[] advancePronunciationArray = getResources().getStringArray(R.array.advanced_pronunciation);
        String[] advanceGrammarArray = getResources().getStringArray(R.array.advanced_grammar);
        String[] advanceExampleArray1 = getResources().getStringArray(R.array.advanced_example1);
        extraArray = getResources().getStringArray(R.array.advance_spanish);

        if(languageId == 1){


            extraArray = getResources().getStringArray(R.array.advance_spanish);
        }
        if(languageId == 3){


            extraArray = getResources().getStringArray(R.array.advance_bengali);
        }
        if(languageId == 2){


            extraArray = getResources().getStringArray(R.array.advance_hindi);
        }



        int[] favNum = advanceFavoriteWordChecker();
        int len = getResources().getStringArray(R.array.advanced_words).length;

        for (int i = 0; i < len; i++) {

            words.add(new Word(advanceWordArray[i], advanceTranslationArray[i], extraArray[i], advancePronunciationArray[i], advanceGrammarArray[i], advanceExampleArray1[i], "advance", favNum[i],i));

        }

        if (connected) {

//            addNativeExpressAds();

        }



        if (connected) {


//            setUpAndLoadNativeExpressAds();
        }


    }

    // Favorite Checker
    private int[] beginnerFavoriteWordChecker() {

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
