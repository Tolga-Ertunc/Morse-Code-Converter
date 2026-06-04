package com.test.morsecodeapp;


import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ToggleButton;


import androidx.appcompat.app.AppCompatActivity;

import com.test.morsecodeapp.R;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUserInput;
    private TextView textViewMorseCode;
    private Button buttonConvert, buttonSettings;
    private ToggleButton toggleButtonFlashlight;
    private ToggleButton toggleAudio;
    private CameraManager cameraManager;
    private String cameraId;
    private ExecutorService executorService;
    private boolean isFlashlightEnabled;

    private boolean isAudioEnabled = false;

    Handler mainHandler;
    int maxSpeed = 1000; // Adjust this value as needed
    int speed;
    int dotDuration;
    int dashDuration;
    int interCharacterDuration;
    int interLetterDuration;
    int interWordDuration;

    // SharedPreferences, these are for storing user settings.
    private static final String PREFS_NAME = "MorseCodePrefs";
    private static final String FLASHLIGHT_SPEED_KEY = "FlashlightSpeed";
    private static final String SOUND_DURATION_KEY = "SoundDuration";
    private SharedPreferences sharedPreferences;

    // Morse code dictionary
    private static final Map<Character, String> morseCodeMap = new HashMap<>();

    static {
        morseCodeMap.put('a', ".-");
        morseCodeMap.put('b', "-...");
        morseCodeMap.put('c', "-.-.");
        morseCodeMap.put('d', "-..");
        morseCodeMap.put('e', ".");
        morseCodeMap.put('f', "..-.");
        morseCodeMap.put('g', "--.");
        morseCodeMap.put('h', "....");
        morseCodeMap.put('i', "..");
        morseCodeMap.put('j', ".---");
        morseCodeMap.put('k', "-.-");
        morseCodeMap.put('l', ".-..");
        morseCodeMap.put('m', "--");
        morseCodeMap.put('n', "-.");
        morseCodeMap.put('o', "---");
        morseCodeMap.put('p', ".--.");
        morseCodeMap.put('q', "--.-");
        morseCodeMap.put('r', ".-.");
        morseCodeMap.put('s', "...");
        morseCodeMap.put('t', "-");
        morseCodeMap.put('u', "..-");
        morseCodeMap.put('v', "...-");
        morseCodeMap.put('w', ".--");
        morseCodeMap.put('x', "-..-");
        morseCodeMap.put('y', "-.--");
        morseCodeMap.put('z', "--..");
        morseCodeMap.put(' ', "/");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainHandler = new Handler(Looper.getMainLooper());
        maxSpeed = 1000; // Adjust this value as needed


        
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        speed = sharedPreferences.getInt(FLASHLIGHT_SPEED_KEY, 1000);
        updateSpeedAndDurations();

        editTextUserInput = findViewById(R.id.editTextUserInput);
        textViewMorseCode = findViewById(R.id.textViewMorseCode);
        buttonConvert = findViewById(R.id.buttonConvert);
        buttonSettings = findViewById(R.id.buttonSettings);
        toggleButtonFlashlight = findViewById(R.id.toggleButtonFlashlight);
        executorService = Executors.newSingleThreadExecutor();
        toggleAudio = findViewById(R.id.toggle_audio);

        

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            cameraId = cameraManager.getCameraIdList()[0];
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }

        buttonConvert.setOnClickListener(view -> {
            String userInput = editTextUserInput.getText().toString().toLowerCase();
            String morseCode = convertTextToMorse(userInput);
            textViewMorseCode.setText(morseCode);
            if (isFlashlightEnabled) {
                int speed = getFlashlightSpeedSetting();
                executorService.submit(() -> flashMorseCode(morseCode, speed));
            }
        });

        toggleButtonFlashlight.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isFlashlightEnabled = isChecked;
        });

        toggleAudio.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAudioEnabled = isChecked;
        });

        buttonConvert.setOnClickListener(view -> {
            String userInput = editTextUserInput.getText().toString().toLowerCase();
            String morseCode = convertTextToMorse(userInput);
            textViewMorseCode.setText(morseCode);
            if (isFlashlightEnabled) {
                executorService.submit(() -> flashMorseCode(morseCode, getFlashlightSpeedSetting()));
            }
            if (isAudioEnabled) {
                executorService.submit(() -> audioMorseCode(morseCode, getFlashlightSpeedSetting()));
            }
        });

        buttonSettings.setOnClickListener(view -> {
            Intent settingsIntent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(settingsIntent);
        });
    }

    private String convertTextToMorse(String input) {
        StringBuilder morseCode = new StringBuilder();
        for (char character : input.toCharArray()) {
            String morse = morseCodeMap.get(character);
            morseCode.append(morse).append(" ");
        }
        return morseCode.toString().trim();
    }

    private void flashMorseCode(String morseCode, int speed) {
        speed = maxSpeed - speed; // Reverse the speed
        updateSpeedAndDurations();

        for (char dotDash : morseCode.toCharArray()) {
            try {
                if (dotDash == '.') {
                    mainHandler.post(() -> toggleFlashlight(true));
                    Thread.sleep(dotDuration);
                    mainHandler.post(() -> toggleFlashlight(false));
                    Thread.sleep(interCharacterDuration); // Pause between elements of the same letter
                } else if (dotDash == '-') {
                    mainHandler.post(() -> toggleFlashlight(true));
                    Thread.sleep(dashDuration);
                    mainHandler.post(() -> toggleFlashlight(false));
                    Thread.sleep(interCharacterDuration); // Pause between elements of the same letter
                } else if (dotDash == ' ') {
                    Thread.sleep(interLetterDuration); // Pause between letters
                } else if (dotDash == '/') {
                    Thread.sleep(interWordDuration); // Pause between words
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }


    private void toggleFlashlight(boolean state) {
        try {
            cameraManager.setTorchMode(cameraId, state);
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
    }

    
    private int getFlashlightSpeedSetting() {
        return sharedPreferences.getInt(FLASHLIGHT_SPEED_KEY, 1000); // Default speed
    }

    @Override
    protected void onPause() {
        super.onPause();
        toggleFlashlight(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
    }


    private void audioMorseCode(String morseCode, int speed) {
        updateSpeedAndDurations();
        final int sampleRate = 8000; // 8kHz
        int baseDuration = getSoundDurationSetting(); // Retrieve base duration setting

        // Retrieve the frequency from SharedPreferences
        int frequency = sharedPreferences.getInt("MorseCodeFrequency", 800); // Default to 800 Hz

        for (char dotDash : morseCode.toCharArray()) {
            int duration = dotDash == '.' ? baseDuration : dotDash == '-' ? baseDuration * 3 : 0;

            if (dotDash == '.' || dotDash == '-') {
                // Use the retrieved frequency for both dots and dashes
                generateAndPlayTone(frequency, duration, sampleRate);
            } else if (dotDash == ' ') {
                // Pause for inter-letter duration
                try {
                    Thread.sleep(interLetterDuration);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else if (dotDash == '/') {
                // Pause for inter-word duration
                try {
                    Thread.sleep(interWordDuration);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void generateAndPlayTone(int frequency, int duration, int sampleRate) {
        int numSamples = duration * sampleRate / 1000;
        double sample[] = new double[numSamples];
        byte generatedSnd[] = new byte[2 * numSamples];

        // Generate the tone
        for (int i = 0; i < numSamples; ++i) {
            sample[i] = Math.sin(2 * Math.PI * i / (sampleRate / frequency));
        }

        // Convert to 16 bit pcm sound array
        int idx = 0;
        for (final double dVal : sample) {
            final short val = (short) ((dVal * 32767));
            generatedSnd[idx++] = (byte) (val & 0x00ff);
            generatedSnd[idx++] = (byte) ((val & 0xff00) >>> 8);
        }

        AudioTrack audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC,
                sampleRate, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT, generatedSnd.length,
                AudioTrack.MODE_STATIC);
        audioTrack.write(generatedSnd, 0, generatedSnd.length);
        audioTrack.play();

        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            audioTrack.release();
        }
    }


    private int getSoundDurationSetting() {
        // Default value for sound duration setting
        int defaultSoundDuration = 100; // You can adjust this default value as needed

        // Retrieve the sound duration setting from SharedPreferences
        return sharedPreferences.getInt(SOUND_DURATION_KEY, defaultSoundDuration);
    }



    private void updateSpeedAndDurations() {
         // Reverse the speed
        dotDuration = speed;
        dashDuration = 3 * speed;

        interLetterDuration = 3 * speed;
        interCharacterDuration = speed;
        interWordDuration = 7 * speed;
    }
}
