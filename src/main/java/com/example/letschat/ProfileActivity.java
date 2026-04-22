package com.example.letschat;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class ProfileActivity extends AppCompatActivity {

    EditText name;
    Button saveBtn;

    DatabaseReference usersRef;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        name = findViewById(R.id.name);
        saveBtn = findViewById(R.id.saveBtn);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        saveBtn.setOnClickListener(v -> {
            String username = name.getText().toString().trim();

            if (username.isEmpty()) {
                Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show();
                return;
            }

            usersRef.child(uid).child("name").setValue(username);
            Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show();
        });
    }
}