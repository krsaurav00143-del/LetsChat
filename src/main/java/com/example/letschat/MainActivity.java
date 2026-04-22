package com.example.letschat;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            // User already logged in → go to chat
            startActivity(new Intent(MainActivity.this, ChatActivity.class));
        } else {
            // New user → go to register
            startActivity(new Intent(MainActivity.this, RegisterActivity.class));
        }

        finish();
    }
}