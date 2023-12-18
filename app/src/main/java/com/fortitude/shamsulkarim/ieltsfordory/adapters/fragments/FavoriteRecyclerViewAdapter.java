package com.fortitude.shamsulkarim.ieltsfordory.adapters.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.speech.tts.TextToSpeech;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.filters.CustomFilterFavorite;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.AdvancedWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.BeginnerWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IntermediatewordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mehdi.sakout.fancybuttons.FancyButton;

/**
 * Created by sk on 1/1/17.
 */

public class FavoriteRecyclerViewAdapter extends RecyclerView.Adapter<FavoriteRecyclerViewAdapter.WordViewHolder>  implements Filterable {


    List<Boolean> isFav = new ArrayList<>();
    public List<Word> words,filterList;
    CustomFilterFavorite filter;
    Context context;
    AdvancedWordDatabase aDb;
    BeginnerWordDatabase bDb;
    IntermediatewordDatabase iDb;
    SharedPreferences sp;
    int languageId;
    int favoriteCount;
    String languageName[] = {"","spanish","hindi","bengali"};


    public FavoriteRecyclerViewAdapter(Context context, List<Word> words) {
        this.context = context;

        this.words = words;
        this.filterList = words;

        sp = context.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        if(!sp.contains("favoriteCountProfile")){

            sp.edit().putInt("favoriteCountProfile",0).apply();


        }else {

            favoriteCount = sp.getInt("favoriteCountProfile",0);

        }

        languageId =sp.getInt("language",0);
        aDb = new AdvancedWordDatabase(context);
        bDb = new BeginnerWordDatabase(context);
        iDb = new IntermediatewordDatabase(context);


        addFav();
    }



    private void addFav(){

        for(int i = 0; i < words.size(); i++){

            isFav.add(true);



        }



    }


    @Override
    public WordViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view;
        if(languageId >= 1){

            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_view_favorite_two_language,parent,false);

        }else {

            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_view_favorite_one_language,parent,false);
        }



        WordViewHolder viewHolder = new WordViewHolder(view);
        return viewHolder;
    }




    public void onBindViewHolder(WordViewHolder holder, int position) {

        int pos = position;

        Word word = words.get(pos);

        if(isFav.get(pos) == true){


            holder.favorite.setIconResource(R.drawable.favorite_icon_active);
        }else {
         holder.favorite.setIconResource(R.drawable.favorite_icon);


        }

        if(languageId == 1){


            holder.secondLanguageName.setText(languageName[1]);
        }

        if(languageId == 2){


            holder.secondLanguageName.setText(languageName[2]);
        }

        if(languageId == 3){


            holder.secondLanguageName.setText(languageName[3]);
        }




        if(languageId >= 1){

            holder.translationView.setText(word.getTranslation());
            holder.secondTranslation.setText(word.getExtra());


        }else {

            holder.translationView.setText(word.getTranslation());
        }

        holder.wordView.setText(word.getPronun());

        holder.grammarView.setText(word.getGrammar());
        holder.exampleView1.setText(word.getExample1());
        holder.exampleView2.setText(word.getExample2());
        holder.exampleView3.setText(word.getExample3());


    }


    @Override
    public int getItemCount() {
        return words.size();
    }

    @Override
    public Filter getFilter() {
        if(filter==null)
        {
            filter=new CustomFilterFavorite(filterList,this);
        }

        return filter;
    }


    class WordViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, TextToSpeech.OnInitListener{

        TextView wordView,translationView, grammarView, exampleView1,exampleView2,exampleView3,secondLanguageName,secondTranslation;
        FancyButton favorite, speaker;
        TextToSpeech tts;
        CardView cardView;


        public WordViewHolder(View itemView) {
            super(itemView);
            Typeface ABeeZee = Typeface.createFromAsset(itemView.getContext().getAssets(),"fonts/ABeeZee-Regular.ttf");
            Typeface ABeeZeeItalic  = Typeface.createFromAsset(itemView.getContext().getAssets(),"fonts/ABeeZee-Italic.ttf");
            tts = new TextToSpeech(itemView.getContext(), this);

            //englishLanguage = (TextView)itemView.findViewById(R.id.favorite_second_language);
            secondLanguageName = (TextView)itemView.findViewById(R.id.favorite_second_language2);
            secondTranslation = (TextView)itemView.findViewById(R.id.favorite_second_translation);
            wordView = (TextView)itemView.findViewById(R.id.favorite_card_word);
            translationView = (TextView)itemView.findViewById(R.id.favorite_card_translation);
            grammarView = (TextView)itemView.findViewById(R.id.favorite_card_grammar);

            exampleView1 = (TextView)itemView.findViewById(R.id.favorite_card_example1);
            exampleView2 = (TextView)itemView.findViewById(R.id.favorite_card_example2);
            exampleView3 = (TextView)itemView.findViewById(R.id.favorite_card_example3);
            speaker = (FancyButton) itemView.findViewById(R.id.favorite_speaker);
            cardView = (CardView)itemView.findViewById(R.id.recycler_view_card);
            cardView.setPreventCornerOverlap(false);

//
//            wordView.setTypeface(ABeeZee);
//            translationView.setTypeface(ABeeZee);
//            grammarView.setTypeface(ABeeZee);
//
//            exampleView1.setTypeface(ABeeZee);
//
//
//            exampleView2.setTypeface(ABeeZee);
//            exampleView3.setTypeface(ABeeZee);
//
//            if(languageId == 1){
//                secondLanguageName.setTypeface(ABeeZeeItalic);
//                secondTranslation.setTypeface(ABeeZee);
////                secondLanguageName.setText("Spanish");
//            }
//            if(languageId == 2){
//                secondLanguageName.setText("Bangla");
//            }
//            if(languageId == 3){
//                secondLanguageName.setText("Hindi");
//            }

            favorite = (FancyButton) itemView.findViewById(R.id.favorite_favorite);
            favorite.setOnClickListener(this);
            speaker.setOnClickListener(this);

        }

        @Override
        public void onClick(View view) {




           // Toast.makeText(view.getContext(),"level: "+words.get(getAdapterPosition()).level+ "DatabasePosition: "+words.get(getAdapterPosition()).databasePosition,Toast.LENGTH_SHORT).show();

            if( view == speaker){

                String word = words.get(getBindingAdapterPosition()).getWord();
                tts.setLanguage(Locale.US);
                tts.speak(word, TextToSpeech.QUEUE_ADD, null,null);


            }

            if(view.getId() == R.id.favorite_favorite){


                if(favorite.getTag() == null){

                    favorite.setIconResource(R.drawable.ic_favorite);
                    favorite.setTag(R.drawable.ic_favorite);
                    isFav.set(getBindingAdapterPosition(),false);


                    if(favoriteCount > 0){

                        favoriteCount--;
                        sp.edit().putInt("favoriteCountProfile",favoriteCount).apply();

                    }

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("beginner")){

                        bDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","False");

                    }

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("intermediate")){
                        iDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","False");

                    }

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("advance")){

                        aDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","False");


                    }





                }else {
                    favoriteCount++;
                    sp.edit().putInt("favoriteCountProfile",favoriteCount).apply();


                    isFav.set(getBindingAdapterPosition(),true);
                    favorite.setIconResource(R.drawable.favorite_card_view);
                    favorite.setTag(null);

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("beginner")){

                        bDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","True");
                    }

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("interediate")){
                        iDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","True");

                    }

                    if(words.get(getBindingAdapterPosition()).level.equalsIgnoreCase("advance")){

                        aDb.updateFav(words.get(getBindingAdapterPosition()).databasePosition+"","True");


                    }

                }




            }
        }

        @Override
        public void onInit(int status) {

        }
    }





}
