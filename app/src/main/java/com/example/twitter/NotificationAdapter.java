package com.example.twitter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    private List<Notifications> notifications;
    private OnNotificationClickListener listener;

    public NotificationAdapter(List<Notifications> notifications, OnNotificationClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    /**
     * Interface for handling notification actions
     */
    public interface OnNotificationClickListener {
        void onFollowClick(Notifications notification);

        void onLikeClick(Notifications notification);

        void onAvatarClick(Notifications.User notification);

        void onNotificationClick(Notifications notification);
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notifications notification = notifications.get(position);
        holder.bind(notification, listener);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivNotificationIcon;
        private CardView cvAvatar, cvAvatar2;
        private ImageView ivUserAvatar, ivUserAvatar2;
        private TextView tvNotificationText;
        private TextView tvTweetContent;
        private CardView ivTweetImage;
        private TextView tvTimestamp;
        private Button btnFollow;
        private View unreadIndicator;
        private View divider;
        private ImageView ivTweetThumbnail;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivNotificationIcon = itemView.findViewById(R.id.iv_notification_icon);
            cvAvatar = itemView.findViewById(R.id.cv_avatar);
            cvAvatar2 = itemView.findViewById(R.id.cv_avatar_2);
            ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            ivUserAvatar2 = itemView.findViewById(R.id.iv_user_avatar_2);
            tvNotificationText = itemView.findViewById(R.id.tv_notification_text);
            tvTweetContent = itemView.findViewById(R.id.tv_tweet_content);
            ivTweetImage = itemView.findViewById(R.id.iv_tweet_image);
            ivTweetThumbnail = itemView.findViewById(R.id.iv_tweet_thumbnail);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            btnFollow = itemView.findViewById(R.id.btn_follow);
            unreadIndicator = itemView.findViewById(R.id.unread_indicator);
        }

        void bind(Notifications notification, OnNotificationClickListener listener){
            setNotificationIcon(notification.getType());

            // Set user avatar
            if(notification.getUser() != null){
                Glide.with(itemView.getContext())
                        .load(notification.getUser().getAvatarUrl())
                        .placeholder(R.drawable.ic_default_avatar)
                        .into(ivUserAvatar);
            }

            // Set additional user avatar
            if(notification.getAdditionalUsers() != null && !notification.getAdditionalUsers().isEmpty()){
                cvAvatar2.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(notification.getAdditionalUsers().get(0).getAvatarUrl())
                        .placeholder(R.drawable.ic_default_avatar)
                        .into(ivUserAvatar2);
            } else {
                cvAvatar2.setVisibility(View.GONE);
            }

            // Set notification text
            tvNotificationText.setText(notification.getNotificationText());

            // Set tweet content
            if(notification.getTweetContent() != null && !notification.getTweetContent().isEmpty()){
                tvTweetContent.setVisibility(View.VISIBLE);
                tvTweetContent.setText(notification.getTweetContent());
            } else {
                tvTweetContent.setVisibility(View.GONE);
            }

            // Set tweet image
            if(notification.getTweetImageUrl() != null && !notification.getTweetImageUrl().isEmpty()){
                ivTweetImage.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(notification.getTweetImageUrl())
                        .placeholder(R.drawable.image)
                        .into(ivTweetThumbnail);
            } else {
                ivTweetImage.setVisibility(View.GONE);
            }

            // Set timestamp
            tvTimestamp.setText(notification.getRelativeTime());

            // Show follow button for follow notifications
            if (Notifications.TYPE_FOLLOW.equals(notification.getType())) {
                btnFollow.setVisibility(View.VISIBLE);
                btnFollow.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onFollowClick(notification);
                    }
                });
            } else {
                btnFollow.setVisibility(View.GONE);
            }

            // Set unread indicator
            unreadIndicator.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);

            // Set background for unread notifications
            itemView.setBackgroundColor(notification.isRead() ?
                    0xFF000000 : 0xFF0A0A0A);

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });

            cvAvatar.setOnClickListener(v -> {
                if (listener != null && notification.getUser() != null) {
                    listener.onAvatarClick(notification.getUser());
                }
            });
        }

        private void setNotificationIcon(String type) {
            switch (type) {
                case Notifications.TYPE_LIKE:
                    ivNotificationIcon.setImageResource(R.drawable.ic_like);
                    ivNotificationIcon.setColorFilter(0xFFF91880); // Pink
                    break;

                case Notifications.TYPE_RETWEET:
                    ivNotificationIcon.setImageResource(R.drawable.ic_retweet);
                    ivNotificationIcon.setColorFilter(0xFF00BA7C); // Green
                    break;

                case Notifications.TYPE_MENTION:
                case Notifications.TYPE_REPLY:
                case Notifications.TYPE_QUOTE:
                    ivNotificationIcon.setImageResource(R.drawable.ic_mention);
                    ivNotificationIcon.setColorFilter(0xFF1D9BF0); // Blue
                    break;

                case Notifications.TYPE_FOLLOW:
                    ivNotificationIcon.setImageResource(R.drawable.person_add);
                    ivNotificationIcon.setColorFilter(0xFF1D9BF0); // Blue
                    break;

                default:
                    ivNotificationIcon.setImageResource(R.drawable.ic_notifications);
                    ivNotificationIcon.setColorFilter(0xFF71767B); // Gray
                    break;
            }
        }
    }
}