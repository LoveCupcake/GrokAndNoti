package com.example.twitter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aallam.openai.api.chat.ChatCompletion;
import com.aallam.openai.api.chat.ChatCompletionRequest;
import com.aallam.openai.api.chat.ChatMessage;
import com.aallam.openai.client.OpenAI;
import com.aallam.openai.client.OpenAIConfig;
import com.aallam.openai.client.OpenAIKt;
import com.example.twitter.api.ChatMessageHelperKt;
import com.example.twitter.api.*;
import com.example.twitter.api.HelperKt;
import com.example.twitter.api.OpenAIHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import io.ktor.client.engine.android.Android;
import io.ktor.client.*;
import io.ktor.client.engine.*;
import com.aallam.openai.api.http.Timeout;
import java.util.Collections;
import com.aallam.openai.client.*;
import kotlin.time.Duration;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.*;


public class GrokFragment extends DialogFragment {

    // Views from the XML layout
    private EditText etMessage;
    private ImageButton fabSend;
    private RecyclerView rvChat;
    private LinearLayout typingIndicator;
    private LinearLayout emptyState;
    private ImageButton btnBack, btnNewChat;

    private OpenAI openAI;
    private GrokMessageAdapter adapter;
    private List<GrokMessage> messages;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);


        // Initialize OpenAI client
        openAI = OpenAIKt.OpenAI(new OpenAIConfig(
                BuildConfig.GROK_API_KEY,  LoggingHelperKt.createLoggingConfig(), HelperKt.createTimeout(60), "",HelperKt.createHeaders() , HelperKt.createOpenAIHost(""), HelperKt.createProxyConfig(null), HelperKt.createRetryStrategy(20), HelperKt.createHttpClient().getEngine(), HelperKt.createEmptyHttpConfig()
        ));

        messages = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.grok_fragment, container, false);

        initViews(view);
        setupChatRecyclerView();
        setupListeners();
        updateEmptyState();

        return view;
    }

    private void initViews(View view) {
        etMessage = view.findViewById(R.id.et_message);
        fabSend = view.findViewById(R.id.fab_send);
        rvChat = view.findViewById(R.id.rv_chat);
        typingIndicator = view.findViewById(R.id.typing_indicator);
        emptyState = view.findViewById(R.id.empty_state);
        btnBack = view.findViewById(R.id.btn_back);
        btnNewChat = view.findViewById(R.id.btn_new_chat);
    }

    private void setupChatRecyclerView() {
        adapter = new GrokMessageAdapter(messages, new GrokMessageAdapter.OnMessageActionListener() {
            @Override
            public void onCopy(String text) {
                copyToClipboard(text);
            }

            @Override
            public void onShare(String text) {
                shareText(text);
            }
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);
    }

    private void setupListeners() {
        // Send button
        fabSend.setOnClickListener(v -> sendChatMessage());

        // Back button
        btnBack.setOnClickListener(v -> dismiss());

        // New chat button
        btnNewChat.setOnClickListener(v -> clearChat());

        // Enable/disable send button based on input
        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                fabSend.setEnabled(s.toString().trim().length() > 0);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void sendChatMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (messageText.isEmpty()) return;

        // Add user message
        GrokMessage userMessage = new GrokMessage(messageText, true, getCurrentTimestamp());
        messages.add(userMessage);
        adapter.notifyItemInserted(messages.size() - 1);
        rvChat.smoothScrollToPosition(messages.size() - 1);

        // Clear input
        etMessage.setText("");

        // Show typing indicator
        typingIndicator.setVisibility(View.VISIBLE);
        updateEmptyState();

        // Fetch response
        fetchChatResponse();
    }

    private void fetchChatResponse() {
        // Build conversation history
        List<ChatMessage> chatMessages = new ArrayList<>();
        chatMessages.add(ChatMessageHelperKt.chatMessage(ChatRole.SYSTEM,
                "You are Grok, a witty and helpful AI assistant created by xAI. " +
                        "You have a rebellious streak and a sharp sense of humor. " +
                        "Be conversational, engaging, and don't be afraid to show personality."));

        // Add last 10 messages for context
        int startIndex = Math.max(0, messages.size() - 10);
        for (int i = startIndex; i < messages.size(); i++) {
            GrokMessage msg = messages.get(i);
            chatMessages.add(ChatMessageHelperKt.chatMessage(
                    msg.isUser() ? ChatRole.USER : ChatRole.ASSISTANT,
                    msg.getText()
            ));
        }

        ChatCompletionRequest request = HelperKt.makeChatCompletionRequest("gpt-3.5-turbo", chatMessages);
        CompletableFuture<ChatCompletion> future = OpenAIHelper.fetchChatCompletion(openAI, request);

        future.thenAccept(completion -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    typingIndicator.setVisibility(View.GONE);
                    fabSend.setEnabled(true);

                    String response = completion.getChoices().get(0).getMessage().getContent();
                    GrokMessage grokMessage = new GrokMessage(response, false, getCurrentTimestamp());
                    messages.add(grokMessage);
                    adapter.notifyItemInserted(messages.size() - 1);
                    rvChat.smoothScrollToPosition(messages.size() - 1);
                    updateEmptyState();
                });
            }
        }).exceptionally(throwable -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    typingIndicator.setVisibility(View.GONE);
                    fabSend.setEnabled(true);
                    Toast.makeText(getContext(), "Failed: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
            return null;
        });
    }

    private void clearChat() {
        messages.clear();
        adapter.notifyDataSetChanged();
        updateEmptyState();
        Toast.makeText(getContext(), "Chat cleared", Toast.LENGTH_SHORT).show();
    }

    private void updateEmptyState() {
        emptyState.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
        rvChat.setVisibility(messages.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void copyToClipboard(String text) {
        if (getContext() != null) {
            ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Grok message", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareText(String text) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}