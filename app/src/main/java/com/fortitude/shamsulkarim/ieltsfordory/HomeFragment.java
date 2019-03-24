package com.fortitude.shamsulkarim.ieltsfordory;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.CardView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar;

import az.plainpie.PieView;
import mehdi.sakout.fancybuttons.FancyButton;

/**
 * Created by Shamsul Karim on 13-Dec-16.
 */

public class HomeFragment extends Fragment implements View.OnClickListener{


    private CardView advanceCard,intermediateCard,beginnerCard;
    private PieView advancePie, intermediatePie, beginnerPie;
    private SharedPreferences sp;
    private RoundCornerProgressBar homeProgress;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.home_fragment,container,false);
        sp = v.getContext().getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);

        advanceCard = v.findViewById(R.id.advance_card_home);
        intermediateCard = v.findViewById(R.id.intermediate_card_home);
        beginnerCard = v.findViewById(R.id.beginner_card_home);
        advanceCard.setPreventCornerOverlap(false);
        intermediateCard.setPreventCornerOverlap(false);
        beginnerCard.setPreventCornerOverlap(false);

        advancePie = v.findViewById(R.id.advance_pie);
        intermediatePie = v.findViewById(R.id.intermediate_pie);
        beginnerPie = v.findViewById(R.id.beginner_pie);
        homeProgress = v.findViewById(R.id.home_progress);



        advanceCard.setOnClickListener(this);
        intermediateCard.setOnClickListener(this);
        beginnerCard.setOnClickListener(this);

        setPercentageAndProgress();



        return v;
    }


    @Override
    public void onClick(View v) {


        if(v == advanceCard){

            sp.edit().putString("level","advance").apply();
            v.getContext().startActivity(new Intent(v.getContext(), StartTrainingActivity.class));

        }

        if(v ==intermediateCard){

            sp.edit().putString("level","intermediate").apply();
            v.getContext().startActivity(new Intent(v.getContext(), StartTrainingActivity.class));

        }

        if(v == beginnerCard){

            sp.edit().putString("level","beginner").apply();
            v.getContext().startActivity(new Intent(v.getContext(), StartTrainingActivity.class));

        }
    }

    private void setPercentageAndProgress(){

        int advaceWordSize = getResources().getStringArray(R.array.advanced_words).length;
        int intermediateWordSize = getResources().getStringArray(R.array.intermediate_words).length;
        int beginnerWordSize = getResources().getStringArray(R.array.beginner_words).length;

        int advanceWordLearnedSize = sp.getInt("advance",0);
        int intermediateLearnedSize = sp.getInt("intermediate",0);
        int beginnerLearnedSize = sp.getInt("beginner",0);

        float advancePercentage = (advanceWordLearnedSize*100)/advaceWordSize;
        float intermediatePercentage = (intermediateLearnedSize*100)/intermediateWordSize;
        float beginnerPercentage = (beginnerLearnedSize*100)/beginnerWordSize;

        advancePie.setMaxPercentage(100);
        advancePie.setPercentage(advancePercentage);

        intermediatePie.setMaxPercentage(100);
        intermediatePie.setPercentage(intermediatePercentage);

        beginnerPie.setMaxPercentage(100);
        beginnerPie.setPercentage(beginnerPercentage);

        homeProgress.setProgressBackgroundColor(getResources().getColor(R.color.deepGrey));
        homeProgress.setProgressColor(getResources().getColor(R.color.colorPrimary));
        homeProgress.setMax(advaceWordSize+intermediateWordSize+beginnerWordSize);
        homeProgress.setProgress(advanceWordLearnedSize+intermediateLearnedSize+beginnerLearnedSize);






    }
}
