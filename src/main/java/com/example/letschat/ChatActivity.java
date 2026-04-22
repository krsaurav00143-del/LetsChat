package com.example.letschat;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class ChatActivity extends AppCompatActivity {

    EditText messageBox;
    Button sendBtn;
    ListView chatList;

    ArrayList<String> messages = new ArrayList<>();
    ArrayList<String> messageKeys = new ArrayList<>();

    MessageAdapter adapter;
    DatabaseReference database;

    // 🔥 ONLINE STATUS
    DatabaseReference userStatusRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 🔝 TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        messageBox = findViewById(R.id.messageBox);
        sendBtn = findViewById(R.id.sendBtn);
        chatList = findViewById(R.id.chatList);

        adapter = new MessageAdapter(this, messages);
        chatList.setAdapter(adapter);

        database = FirebaseDatabase.getInstance().getReference("messages");

        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        String username = email.split("@")[0];

        // 🔥 ONLINE STATUS SETUP
        String uid = FirebaseAuth.getInstance().getUid();

        userStatusRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid);

        userStatusRef.child("status").setValue("online");

        // 📤 SEND MESSAGE
        sendBtn.setOnClickListener(v -> {
            String msg = messageBox.getText().toString().trim();

            if (!msg.isEmpty()) {

                String time = new SimpleDateFormat("hh:mm a", Locale.getDefault())
                        .format(new Date());

                String finalMsg = username + "\n" + msg + "\n" + time;

                database.push().setValue(finalMsg);
                messageBox.setText("");
            }
        });

        // 📥 RECEIVE MESSAGES
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                messages.clear();
                messageKeys.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    String msg = data.getValue(String.class);
                    messages.add(msg);
                    messageKeys.add(data.getKey());
                }

                adapter.notifyDataSetChanged();
                chatList.setSelection(messages.size() - 1);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ChatActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔥 LONG PRESS MENU
        chatList.setOnItemLongClickListener((parent, view, position, id) -> {

            String selectedMessage = messages.get(position);
            String selectedKey = messageKeys.get(position);

            String[] options = {"Copy", "Edit", "Delete"};

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Select Option")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {
                            // COPY
                            ClipboardManager clipboard =
                                    (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

                            ClipData clip = ClipData.newPlainText("msg", selectedMessage);
                            clipboard.setPrimaryClip(clip);

                            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
                        }

                        else if (which == 1) {
                            // EDIT
                            showEditDialog(selectedKey, selectedMessage);
                        }

                        else if (which == 2) {
                            // DELETE
                            database.child(selectedKey).removeValue();
                            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                        }

                    }).show();

            return true;
        });
    }

    // ✏️ EDIT MESSAGE
    private void showEditDialog(String key, String oldMessage) {

        EditText editText = new EditText(this);
        editText.setText(oldMessage);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Edit Message")
                .setView(editText)
                .setPositiveButton("Update", (dialog, which) -> {

                    String newMsg = editText.getText().toString().trim();

                    if (!newMsg.isEmpty()) {
                        database.child(key).setValue(newMsg);
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ☰ MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.menu_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        if (item.getItemId() == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        }

        if (item.getItemId() == R.id.menu_settings) {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
        }

        return true;
    }

    // 🟢 ONLINE / OFFLINE
    @Override
    protected void onStart() {
        super.onStart();
        if (userStatusRef != null) {
            userStatusRef.child("status").setValue("online");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (userStatusRef != null) {
            userStatusRef.child("status").setValue("offline");
        }
    }
}