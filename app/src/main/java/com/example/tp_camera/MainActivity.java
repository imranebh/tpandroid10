package com.example.tp_camera;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.media.MediaRecorder;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView cameraInfoTextView;
    private Button btnOpenCamera;
    private Button btnRecordAudio;
    private Button btnRecordVideo;
    private ImageView imageView;
    private String currentPhotoPath;
    private String currentAudioPath;
    private String currentVideoPath;
    private MediaRecorder audioRecorder;
    private boolean isRecordingAudio = false;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    dispatchTakePictureIntent();
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> requestAudioPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startAudioRecording();
                } else {
                    Toast.makeText(this, "Audio permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    File f = new File(currentPhotoPath);
                    imageView.setImageURI(Uri.fromFile(f));
                    Toast.makeText(this, "Photo saved to: " + currentPhotoPath, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Intent> takeVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Toast.makeText(this, "Video saved to: " + currentVideoPath, Toast.LENGTH_LONG).show();
                } else {
                    currentVideoPath = null;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cameraInfoTextView = findViewById(R.id.camera_info_textview);
        btnOpenCamera = findViewById(R.id.btn_open_camera);
        btnRecordAudio = findViewById(R.id.btn_record_audio);
        btnRecordVideo = findViewById(R.id.btn_record_video);
        imageView = findViewById(R.id.imageView);

        checkCameraCount();

        btnOpenCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnRecordAudio.setOnClickListener(v -> {
            if (isRecordingAudio) {
                stopAudioRecording();
                return;
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                startAudioRecording();
            } else {
                requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        btnRecordVideo.setOnClickListener(v -> dispatchRecordVideoIntent());
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isRecordingAudio) {
            stopAudioRecording();
        }
    }

    private void checkCameraCount() {
        CameraManager manager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            String[] cameraIds = manager.getCameraIdList();
            if (cameraIds.length > 0) {
                cameraInfoTextView.setText("Number of cameras: " + cameraIds.length);
            } else {
                cameraInfoTextView.setText("Phone has no cameras");
                btnOpenCamera.setEnabled(false);
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
            cameraInfoTextView.setText("Error accessing camera info");
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private File createAudioFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String audioFileName = "AUDIO_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        File audio = File.createTempFile(audioFileName, ".m4a", storageDir);
        currentAudioPath = audio.getAbsolutePath();
        return audio;
    }

    private File createVideoFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String videoFileName = "VIDEO_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        File video = File.createTempFile(videoFileName, ".mp4", storageDir);
        currentVideoPath = video.getAbsolutePath();
        return video;
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.tp_camera.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                takePictureLauncher.launch(takePictureIntent);
            }
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void dispatchRecordVideoIntent() {
        Intent takeVideoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        if (takeVideoIntent.resolveActivity(getPackageManager()) != null) {
            File videoFile = null;
            try {
                videoFile = createVideoFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
            }
            if (videoFile != null) {
                Uri videoUri = FileProvider.getUriForFile(this,
                        "com.example.tp_camera.fileprovider",
                        videoFile);
                takeVideoIntent.putExtra(MediaStore.EXTRA_OUTPUT, videoUri);
                takeVideoLauncher.launch(takeVideoIntent);
            }
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void startAudioRecording() {
        File audioFile;
        try {
            audioFile = createAudioFile();
        } catch (IOException ex) {
            Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            audioRecorder = new MediaRecorder();
            audioRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            audioRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            audioRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            audioRecorder.setOutputFile(audioFile.getAbsolutePath());
            audioRecorder.prepare();
            audioRecorder.start();
            isRecordingAudio = true;
            btnRecordAudio.setText("Stop Audio Recording");
            btnOpenCamera.setEnabled(false);
            btnRecordVideo.setEnabled(false);
        } catch (IOException | RuntimeException ex) {
            if (audioRecorder != null) {
                audioRecorder.release();
                audioRecorder = null;
            }
            Toast.makeText(this, "Audio recording failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopAudioRecording() {
        try {
            audioRecorder.stop();
            Toast.makeText(this, "Audio saved to: " + currentAudioPath, Toast.LENGTH_LONG).show();
        } catch (RuntimeException ex) {
            Toast.makeText(this, "Audio recording too short", Toast.LENGTH_SHORT).show();
        } finally {
            if (audioRecorder != null) {
                audioRecorder.release();
                audioRecorder = null;
            }
            isRecordingAudio = false;
            btnRecordAudio.setText("Record Audio");
            btnOpenCamera.setEnabled(true);
            btnRecordVideo.setEnabled(true);
        }
    }
}
