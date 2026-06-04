package com.test.morsecodeapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;

import com.test.morsecodeapp.R;

public class SettingsActivity extends AppCompatActivity {

    private SeekBar seekBarFlashlightSpeed, seekBarSoundDuration;
    private SharedPreferences sharedPreferences;
    private RadioGroup radioGroupFrequency;
    private static final String PREFS_NAME = "MorseCodePrefs";
    private static final String FLASHLIGHT_SPEED_KEY = "FlashlightSpeed";
    private static final String SOUND_DURATION_KEY = "SoundDuration"; // New key for sound duration


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        seekBarFlashlightSpeed = findViewById(R.id.seekBarFlashlightSpeed);
        seekBarSoundDuration = findViewById(R.id.seekBarSoundDuration);
        int savedSoundDuration = getSoundDurationSetting();
        seekBarSoundDuration.setProgress(savedSoundDuration);
        radioGroupFrequency = findViewById(R.id.radioGroupFrequency);

        int savedSpeed = getFlashlightSpeedSetting();
        seekBarFlashlightSpeed.setProgress(savedSpeed);

        int savedFrequency = sharedPreferences.getInt("MorseCodeFrequency", 800); // Default to 800 Hz
        switch (savedFrequency) {
            case 300:
                radioGroupFrequency.check(R.id.radioButton300Hz);
                break;
            case 700:
                radioGroupFrequency.check(R.id.radioButton700Hz);
                break;
            case 1000:
                radioGroupFrequency.check(R.id.radioButton1000Hz);
                break;
        }

        seekBarFlashlightSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    saveFlashlightSpeedSetting(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Not used
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Not used
            }

        });

        radioGroupFrequency.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                int frequency = 700;   // Default frequency

                if (checkedId == R.id.radioButton300Hz) {
                    frequency = 300;
                } else if (checkedId == R.id.radioButton700Hz) {
                    frequency = 700;
                } else if (checkedId == R.id.radioButton1000Hz) {
                    frequency = 1000;
                }
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("MorseCodeFrequency", frequency);
                editor.apply();
            }
        });


        seekBarSoundDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    saveSoundDurationSetting(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Not used
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Not used
            }
        });


        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(view -> finish());


    }

    private void saveFlashlightSpeedSetting(int speed) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(FLASHLIGHT_SPEED_KEY, speed);
        editor.apply();
    }

    private int getFlashlightSpeedSetting() {
        return sharedPreferences.getInt(FLASHLIGHT_SPEED_KEY, 100); // Default speed
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Close this activity and return to the previous one if any
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveSoundDurationSetting(int duration) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(SOUND_DURATION_KEY, duration);
        editor.apply();
    }

    private int getSoundDurationSetting() {
        return sharedPreferences.getInt(SOUND_DURATION_KEY, 100); // Default duration
    }
}
