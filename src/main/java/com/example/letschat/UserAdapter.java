package com.example.letschat;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class UserAdapter extends ArrayAdapter<User> {

    Context context;
    ArrayList<User> users;

    public UserAdapter(Context context, ArrayList<User> users) {
        super(context, 0, users);
        this.context = context;
        this.users = users;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
        }

        TextView name = convertView.findViewById(android.R.id.text1);
        TextView status = convertView.findViewById(android.R.id.text2);

        User user = users.get(position);

        // 👤 USER NAME
        name.setText(user.name);

        // 🟢 STATUS
        if (user.status != null) {
            status.setText(user.status);
        } else {
            status.setText("offline");
        }

        return convertView;
    }
}