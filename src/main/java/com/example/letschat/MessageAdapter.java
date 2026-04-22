package com.example.letschat;

import android.content.Context;
import android.view.*;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MessageAdapter extends ArrayAdapter<String> {

    Context context;
    ArrayList<String> messages;

    public MessageAdapter(Context context, ArrayList<String> messages) {
        super(context, 0, messages);
        this.context = context;
        this.messages = messages;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        String msg = messages.get(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.message_bubble, parent, false);
        }

        TextView messageText = convertView.findViewById(R.id.messageText);
        messageText.setText(msg);

        String currentUser = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        if (msg.startsWith(currentUser.split("@")[0])) {
            ((LinearLayout) convertView).setGravity(Gravity.END);
            messageText.setBackgroundColor(0xFF6A5ACD);
        } else {
            ((LinearLayout) convertView).setGravity(Gravity.START);
            messageText.setBackgroundColor(0xFF888888);
        }

        return convertView;
    }
}