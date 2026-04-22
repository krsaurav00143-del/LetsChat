package com.example.letschat;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class UserListActivity extends AppCompatActivity {

    ListView userListView;
    ArrayList<User> users = new ArrayList<>();
    UserAdapter adapter;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        userListView = findViewById(R.id.userListView);
        adapter = new UserAdapter(this, users);
        userListView.setAdapter(adapter);

        db = FirebaseDatabase.getInstance().getReference("users");

        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                users.clear();

                for (DataSnapshot data : snapshot.getChildren()) {

                    User user = data.getValue(User.class);

                    if (!data.getKey().equals(FirebaseAuth.getInstance().getUid())) {
                        user.uid = data.getKey(); // 🔥 IMPORTANT
                        users.add(user);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // 👉 CLICK USER → OPEN CHAT
        userListView.setOnItemClickListener((parent, view, position, id) -> {

            User selectedUser = users.get(position);

            Intent intent = new Intent(UserListActivity.this, ChatActivity.class);
            intent.putExtra("uid", selectedUser.uid);
            intent.putExtra("name", selectedUser.name);

            startActivity(intent);
        });
    }
}