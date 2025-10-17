package com.example.twitter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GrokMessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_GROK = 2;

    private List<GrokMessage> messages;
    private OnMessageActionListener listener;

    public interface OnMessageActionListener {
        void onCopy(String text);
        void onShare(String text);
    }

    public GrokMessageAdapter(List<GrokMessage> messages, OnMessageActionListener listener) {
        this.messages = messages;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isUser() ? VIEW_TYPE_USER : VIEW_TYPE_GROK;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_USER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_grok_message_grok, parent, false);
            return new UserMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_grok_message_grok, parent, false);
            return new GrokMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        GrokMessage message = messages.get(position);

        if (holder instanceof UserMessageViewHolder) {
            ((UserMessageViewHolder) holder).bind(message);
        } else if (holder instanceof GrokMessageViewHolder) {
            ((GrokMessageViewHolder) holder).bind(message, listener);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // User Message ViewHolder
    static class UserMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;
        TextView tvTimestamp;

        UserMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
        }

        void bind(GrokMessage message) {
            tvMessage.setText(message.getText());
            tvTimestamp.setText(message.getTimestamp());
        }
    }

    // Grok Message ViewHolder
    static class GrokMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;
        TextView tvTimestamp;
        ImageButton btnCopy;
        ImageButton btnShare;

        GrokMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            btnCopy = itemView.findViewById(R.id.btn_copy);
            btnShare = itemView.findViewById(R.id.btn_share);
        }

        void bind(GrokMessage message, OnMessageActionListener listener) {
            tvMessage.setText(message.getText());
            tvTimestamp.setText(message.getTimestamp());

            btnCopy.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCopy(message.getText());
                }
            });

            btnShare.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onShare(message.getText());
                }
            });
        }
    }
}