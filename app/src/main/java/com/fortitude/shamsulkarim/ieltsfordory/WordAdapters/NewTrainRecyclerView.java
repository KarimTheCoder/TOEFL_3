package com.fortitude.shamsulkarim.ieltsfordory.WordAdapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.speech.tts.TextToSpeech;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.Word;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


import java.util.Locale;

import mehdi.sakout.fancybuttons.FancyButton;

/**
 * Created by karim on 7/1/17.
 */

public class NewTrainRecyclerView extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements TextToSpeech.OnInitListener{

    String[] examples  = new String[3];
    Word word;
    Bitmap bitmap;
    Context ctx;
    String[] imageQualityArray = {"High","Medium","Low"};
    String[] imageFolderName = {"high","medium","low"};
    final static int DEFINATION_VIEW = 0;
    final static int EXAMPLE_VIEW = 1;
    final static int SERVER_IMAGE_VIEW = 2;
    final static int AD_LAYOUT = 3;
    static int pos;
    int languageId;
    SharedPreferences sp;
    boolean connected;
    TextToSpeech tts;
    String level;
    private FirebaseStorage storage;
    private StorageReference storageRef;
    int cb;

    public NewTrainRecyclerView(Context context, Word word){

        tts = new TextToSpeech(context, this);
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReferenceFromUrl("gs://toefl-310f4.appspot.com");

        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        try{
            if(connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                    connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED) {
                //we are connected to a network
                connected = true;
            }
            else{
                connected = false;}
        }catch (NullPointerException i ){

        }


        this.word = word;
        this.ctx = context;
        sp = ctx.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        cb = sp.getInt("cb",0);
        languageId = sp.getInt("language",0);
        level = sp.getString("level","NOTHING");
        examples[0] = word.getExample1();
        examples[1] = word.getExample2();
        examples[2] = word.getExample3();

    }



    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {


        View view;
        if(viewType == DEFINATION_VIEW){
            if(languageId >0 ){

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.train_defination_layout,parent,false);

            }
            else {
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.train_english_only,parent,false);
            }
            DefinationAdapter viewHolder = new DefinationAdapter(view);

            return viewHolder;
        }

        if( viewType == AD_LAYOUT){

            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.ad_layout,parent,false);
            BannerAdLayout bannerAdLayout = new BannerAdLayout(view);
            return bannerAdLayout;

        }


        if(viewType == SERVER_IMAGE_VIEW){

            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.image_from_server,parent,false);
            ImageViewHolder imageViewHolder = new ImageViewHolder(view);
            return imageViewHolder;


        }

        else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.train_examples,parent,false);
            ExampleAdapter exampleAdapter = new ExampleAdapter(view);
            return exampleAdapter;
        }



    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        int viewType = getItemViewType(position);
        pos = position;

        switch (viewType){


            case DEFINATION_VIEW:

                DefinationAdapter definationAdapter = (DefinationAdapter) holder;
                if(languageId >0){


                    definationAdapter.translation.setText(word.getTranslation());
                    definationAdapter.pronunciation.setText(word.getPronun());
                    definationAdapter.example1.setText(word.getExample1());
                    definationAdapter.example2.setText(word.getExample2());
                    definationAdapter.grammar.setText(word.getGrammar());
                    definationAdapter.spanish.setText(word.getExtra());
                }else {
                    definationAdapter.example1.setText(word.getExample1());
                    definationAdapter.example2.setText(word.getExample2());
                    definationAdapter.pronunciation.setText(word.getPronun());
                    definationAdapter.grammar.setText(word.getGrammar());
                    definationAdapter.translation.setText(word.getTranslation());
                }


                break;


            case SERVER_IMAGE_VIEW:

                int imageQualityNum = sp.getInt("imageQuality",1);

                String imageQualityString = imageFolderName[imageQualityNum];
                imageQualityString = imageQualityString.toLowerCase();

                final ImageViewHolder imageViewHolder = (ImageViewHolder) holder;


                if(connected){
//                    DownloadImage downloadImage = new DownloadImage(imageViewHolder.image,imageViewHolder.imageDownloadProgress,"aquatic");
//                    downloadImage.execute("aquatic");
                    String wordName = word.getWord();

                    imageViewHolder.imageState.setImageResource(R.drawable.waiting_for_image);
                    imageViewHolder.imageStateText.setText(R.string.waitingForImage);
                    imageViewHolder.imageText.setText(" ");

                    storageRef.child(imageQualityString+"/"+wordName+".png").getBytes(Long.MAX_VALUE).addOnSuccessListener(new OnSuccessListener<byte[]>() {


                        @Override
                        public void onSuccess(byte[] bytes) {
                            // Use the bytes to display the image
                            //String path= Environment.getExternalStorageDirectory()+"/"+editTextName.getText().toString();
                            bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                            imageViewHolder.image.setImageBitmap(bitmap);

                            imageViewHolder.imageState.setImageResource(0);
                            imageViewHolder.imageText.setText(examples[2]);
                            imageViewHolder.imageStateText.setText(" ");



//                imageView.setImageBitmap(Bitmap.createScaledBitmap(bmp, imageView.getWidth(),
//                        imageView.getHeight(), false));
                        }});


                }else {
                    imageViewHolder.imageText.setText(" ");
                    imageViewHolder.imageState.setImageResource(R.drawable.no_internet);
                    imageViewHolder.imageStateText.setText(R.string.noInternet);
                }



                break;

            case EXAMPLE_VIEW:
                ExampleAdapter exampleAdapter = (ExampleAdapter)holder;

                exampleAdapter.example.setText(examples[position-1]);
        }

    }

    @Override
    public int getItemCount() {
        return 3;
    }

    @Override
    public int getItemViewType(int position) {

        if( position == 0){

            return DEFINATION_VIEW;
        }else if( position == 1) {

            return SERVER_IMAGE_VIEW;
        }
        else {

            return AD_LAYOUT;
        }
    }

    @Override
    public void onInit(int status) {

    }

    public class DefinationAdapter extends RecyclerView.ViewHolder implements View.OnClickListener{

        TextView translation, spanish,languageName, grammar, pronunciation, example1,example2;
        FancyButton speak;

        //Typeface comfortaRegular;


        public DefinationAdapter(View itemView) {
            super(itemView);
            //comfortaRegular = Typeface.createFromAsset(itemView.getContext().getAssets(),"fonts/Comfortaa-Bold.ttf");

            translation = (TextView)itemView.findViewById(R.id.translation_train);
            spanish = (TextView)itemView.findViewById(R.id.spanish_translation_train);
            languageName = (TextView)itemView.findViewById(R.id.spanish);
            grammar = (TextView)itemView.findViewById(R.id.grammar_train);
            pronunciation = (TextView)itemView.findViewById(R.id.pronunciation_train);
            speak = (FancyButton)itemView.findViewById(R.id.train_speaker_icon);
            example1 = (TextView)itemView.findViewById(R.id.example1);
            example2 = (TextView)itemView.findViewById(R.id.example2);
            speak.setOnClickListener(this);


            if(languageId >0){
               // spanish.setTypeface(comfortaRegular);
            }

           // translation.setTypeface(comfortaRegular);

            if(languageId == 1){
                languageName.setText("Spanish");

            }
            if(languageId == 2){

                languageName.setText("Hindi");
            }
            if(languageId == 3){

                languageName.setText("Bangla");
            }

        }

        @Override
        public void onClick(View v) {

            if(v == speak){

                tts.setLanguage(Locale.US);
                tts.speak(word.getWord(), TextToSpeech.QUEUE_ADD, null);
            }

        }
    }

    public class ExampleAdapter extends RecyclerView.ViewHolder{

        TextView example;
        //Typeface comfortaRegular;

        public ExampleAdapter(View itemView) {
            super(itemView);

           // comfortaRegular = Typeface.createFromAsset(itemView.getContext().getAssets(),"fonts/Comfortaa-Regular.ttf");
            example = (TextView)itemView.findViewById(R.id.train_example);
          //  example.setTypeface(comfortaRegular);


        }
    }

    public class ImageViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{

        ImageView image, imageState, imageQualitySetting;
        TextView imageText,imageStateText, imageQualitySettingText;


        public ImageViewHolder(View itemView) {
            super(itemView);

            image = (ImageView)itemView.findViewById(R.id.server_image);
            imageQualitySetting = (ImageView)itemView.findViewById(R.id.image_quality);
            imageQualitySettingText = (TextView)itemView.findViewById(R.id.image_quality_text);
            imageState = (ImageView)itemView.findViewById(R.id.server_image_state);
            imageText = (TextView)itemView.findViewById(R.id.image_text);
            imageStateText = (TextView) itemView.findViewById(R.id.state_text);


            if(!sp.contains("imageQuality")){
                sp.edit().putInt("imageQuality",1).apply();

            }

            int imageQualityNum = sp.getInt("imageQuality",1);

            imageQualitySettingText.setText(imageQualityArray[imageQualityNum]);

            imageQualitySetting.setOnClickListener(this);


        }


        @Override
        public void onClick(View v) {
            if(v == imageQualitySetting){

                if(!sp.contains("imageQuality")){
                    sp.edit().putInt("imageQuality",1).apply();

                }else {

                    int imageQualityNum = 1+sp.getInt("imageQuality",1);

                    if(imageQualityNum == 3){
                        imageQualityNum = 0;
                        sp.edit().putInt("imageQuality",imageQualityNum).apply();
                    }else {
                        sp.edit().putInt("imageQuality",imageQualityNum).apply();
                    }



                }

                int imageQualityNum = sp.getInt("imageQuality",1);

                imageQualitySettingText.setText(imageQualityArray[imageQualityNum]);


            }
        }
    }

    private class BannerAdLayout extends  RecyclerView.ViewHolder{

        private AdView mAdView;

        private Context context;
        private View view;

        public BannerAdLayout(View itemView) {
            super(itemView);
            context = itemView.getContext();
            view = itemView;

            if( cb != 1){

                showNativeAd();
            }

        }

        private void showNativeAd() {

        }

    }
}
