package com.example.currencyconverterapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail;
    private ImageView ivProfile;
    private RecyclerView rvHistory;
    
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    
    private List<ConversionHistory> historyList;
    private HistoryAdapter adapter;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        ivProfile = findViewById(R.id.ivProfile);
        rvHistory = findViewById(R.id.rvHistory);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // History Setup
        historyList = new ArrayList<>();
        adapter = new HistoryAdapter(historyList);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);

        // Image Picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveImageToInternalStorage(uri);
                    }
                }
        );
        
        ivProfile.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        
        android.view.View btnClear = findViewById(R.id.tvClearHistory);
        btnClear.setOnClickListener(v -> clearHistory());

        loadProfile();
        loadLocalImage();
        loadHistory();
    }

    private void clearHistory() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).collection("history")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit().addOnSuccessListener(aVoid -> 
                        Toast.makeText(this, "History Cleared", Toast.LENGTH_SHORT).show()
                    );
                });
    }

    private void saveImageToInternalStorage(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            
            // Resize to save memory
            int maxDimension = 500;
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            float ratio = (float) width / height;
            
            if (width > maxDimension || height > maxDimension) {
                if (ratio > 1) {
                    width = maxDimension;
                    height = (int) (width / ratio);
                } else {
                    height = maxDimension;
                    width = (int) (height * ratio);
                }
                bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
            }

            // Save to internal storage (Unique per user)
            if (mAuth.getCurrentUser() != null) {
                String uid = mAuth.getCurrentUser().getUid();
                String filename = "profile_image_" + uid + ".jpg";
                
                FileOutputStream fos = openFileOutput(filename, Context.MODE_PRIVATE);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();

                ivProfile.setImageBitmap(bitmap);
                Toast.makeText(this, "Profile Photo Updated Locally", Toast.LENGTH_SHORT).show();
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadLocalImage() {
        if (mAuth.getCurrentUser() == null) return;
        try {
            String uid = mAuth.getCurrentUser().getUid();
            String filename = "profile_image_" + uid + ".jpg";
            
            FileInputStream fis = openFileInput(filename);
            Bitmap bitmap = BitmapFactory.decodeStream(fis);
            ivProfile.setImageBitmap(bitmap);
        } catch (Exception e) {
            // No image saved for THIS user yet, revert to default
            ivProfile.setImageResource(android.R.drawable.sym_def_app_icon);
        }
    }

    private void loadProfile() {
        if (mAuth.getCurrentUser() == null) return;
        
        String uid = mAuth.getCurrentUser().getUid();
        
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");
                        
                        tvName.setText(name != null ? name : "No Name");
                        tvEmail.setText(email != null ? email : mAuth.getCurrentUser().getEmail());
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadHistory() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).collection("history")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(20)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    
                    if (value != null) {
                        historyList.clear(); 
                        List<ConversionHistory> newItems = value.toObjects(ConversionHistory.class);
                        historyList.addAll(newItems);
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
