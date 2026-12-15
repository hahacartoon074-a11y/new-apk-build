package com.example.androidaistudio;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import android.view.View;
import java.io.File;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private EditText script;
    private Spinner language;
    private Button make;
    private boolean ready = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackgroundColor(0xFFF5F7FA);

        TextView title = new TextView(this);
        title.setText("AI Video & Audio Studio");
        title.setTextSize(24);
        title.setTextColor(0xFF172554);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("লেখা থেকে ভয়েস তৈরি করুন (ডিভাইসের Text-to-Speech ব্যবহার করে)।");
        hint.setTextSize(16);
        root.addView(hint);

        script = new EditText(this);
        script.setHint("এখানে আপনার স্ক্রিপ্ট লিখুন...");
        script.setMinLines(5);
        script.setGravity( topGravity() );
        root.addView(script, new LinearLayout.LayoutParams(-1, 0, 1));

        language = new Spinner(this);
        String[] langs = {"বাংলা", "English (US)", "Hindi", "English (UK)"};
        language.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, langs));
        root.addView(language);

        make = new Button(this);
        make.setText("ভয়েস তৈরি করুন");
        make.setEnabled(false);
        root.addView(make);

        TextView status = new TextView(this);
        status.setText("Text-to-Speech প্রস্তুত হচ্ছে...");
        root.addView(status);

        tts = new TextToSpeech(this, result -> {
            ready = result == TextToSpeech.SUCCESS;
            make.setEnabled(ready);
            status.setText(ready ? "প্রস্তুত। আপনার ফোনে প্রয়োজনীয় ভাষার ভয়েস ডেটা থাকতে হবে।" :
                    "Text-to-Speech চালু হয়নি। ফোনের TTS সেটিংস পরীক্ষা করুন।");
        });

        make.setOnClickListener(v -> {
            String text = script.getText().toString().trim();
            if (text.isEmpty()) { status.setText("আগে স্ক্রিপ্ট লিখুন।"); return; }
            Locale loc;
            switch (language.getSelectedItemPosition()) {
                case 1: loc = Locale.US; break;
                case 2: loc = new Locale("hi", "IN"); break;
                case 3: loc = Locale.UK; break;
                default: loc = new Locale("bn", "IN");
            }
            int availability = tts.isLanguageAvailable(loc);
            if (availability < TextToSpeech.LANG_AVAILABLE) {
                status.setText("এই ভাষার ভয়েস ডেটা ফোনে নেই। TTS language data ইনস্টল করুন।");
                return;
            }
            tts.setLanguage(loc);
            File dir = new File(getExternalFilesDir(null), "Audio");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "studio_voice.wav");
            int code = tts.synthesizeToFile(text, null, out, "voice_output");
            status.setText(code == TextToSpeech.SUCCESS ?
                    "অডিও তৈরি হচ্ছে: " + out.getAbsolutePath() :
                    "অডিও তৈরি করা যায়নি। আবার চেষ্টা করুন।");
        });
        setContentView(root);
    }

    private int topGravity() { return android.view.Gravity.TOP; }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
