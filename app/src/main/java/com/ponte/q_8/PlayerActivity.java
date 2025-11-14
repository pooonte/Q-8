package com.ponte.q_8;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PlayerActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private SeekBar seekBar;
    private Handler handler = new Handler();
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        TextView titleView = findViewById(R.id.songTitle);
        TextView artistView = findViewById(R.id.songArtist);
        ImageButton btnPlayPause = findViewById(R.id.btnPlayPause);
        Button btnBackToList = findViewById(R.id.btnBackToList);
        seekBar = findViewById(R.id.seekBar);

        String title = getIntent().getStringExtra("title");
        String artist = getIntent().getStringExtra("artist");

        titleView.setText(title);
        artistView.setText(artist);

        setupMediaPlayer();
        setupSeekBar();

        btnPlayPause.setOnClickListener(v -> togglePlayPause());

        btnBackToList.setOnClickListener(v -> finish());
    }

    private void setupMediaPlayer() {
        String path = getIntent().getStringExtra("path");
        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(this, Uri.parse(path)); // используем Uri
            mediaPlayer.prepare();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupSeekBar() {
        if (mediaPlayer != null) {
            seekBar.setMax(mediaPlayer.getDuration());
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        mediaPlayer.seekTo(progress);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });

            updateSeekBar();
        }
    }

    private void updateSeekBar() {
        if (mediaPlayer != null && isPlaying) {
            seekBar.setProgress(mediaPlayer.getCurrentPosition());
            handler.postDelayed(this::updateSeekBar, 1000);
        }
    }

    private void togglePlayPause() {
        ImageButton btnPlayPause = findViewById(R.id.btnPlayPause);
        if (mediaPlayer != null) {
            if (!isPlaying) {
                mediaPlayer.start();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
                isPlaying = true;
                updateSeekBar();
            } else {
                mediaPlayer.pause();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacksAndMessages(null);
    }
}