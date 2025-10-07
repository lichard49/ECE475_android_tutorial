package com.lichard49.mldemo;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioRecord;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.tensorflow.lite.support.audio.TensorAudio;
import org.tensorflow.lite.support.label.Category;
import org.tensorflow.lite.task.audio.classifier.AudioClassifier;
import org.tensorflow.lite.task.audio.classifier.Classifications;

import java.io.IOException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.RECORD_AUDIO
            }, 0);
        }

        TextView textView = findViewById(R.id.output);

        try {
            AudioClassifier audioClassifier = AudioClassifier.createFromFile(this, "yamnet.tflite");
            TensorAudio tensorAudio = audioClassifier.createInputTensorAudio();

            AudioRecord audioRecord = audioClassifier.createAudioRecord();
            audioRecord.startRecording();

            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    tensorAudio.load(audioRecord);
                    List<Classifications> output = audioClassifier.classify(tensorAudio);

                    StringBuffer stringBuffer = new StringBuffer();
                    Classifications c = output.getFirst();
                    for (Category category : c.getCategories()) {
                        if (category.getScore() > 0.3) {
                            stringBuffer.append(category.getLabel())
                                    .append(" [")
                                    .append(String.format("%.3f", category.getScore()))
                                    .append("]\n");
                        }
                    }
                    runOnUiThread(() -> textView.setText(stringBuffer.toString()));
                }
            }, 1, 500);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}