package com.example.aichat;

import static android.content.ContentValues.TAG;

import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class mainactivity extends AppCompatActivity {

    private EditText inp;
    private ImageButton btn,settings;
    private RecyclerView rv;
    private ChatAdapter adapter;
    private static final int MAX_HISTORY_CHARS = 1000; // safety limit
    private final List<ChatMessage> messages = new ArrayList<>();

    private modelrunner modelRunner;

    private int maxLength = 70;
    private float lengthPenalty = 1.0f;
    private boolean isGenerating = false;
    public static final StringBuilder conversationHistory = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inp = findViewById(R.id.input);
        btn = findViewById(R.id.submit);
        rv = findViewById(R.id.rvChat);
        settings=findViewById(R.id.settings);

        adapter = new ChatAdapter(messages);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        modelRunner = new modelrunner(this); // rename your class to PascalCase too

        btn.setOnClickListener(v -> sendPrompt());
        inp.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendPrompt();
                return true;
            }
            return false;
        });
        settings.setOnClickListener(v -> openSettingsDialog());
    }

    private void sendPrompt() {
        String prompt = inp.getText().toString().trim();
        if (prompt.isEmpty() || isGenerating) return;
        if (conversationHistory.length() > MAX_HISTORY_CHARS) {
            int excess = conversationHistory.length() - MAX_HISTORY_CHARS;
            conversationHistory.delete(0, excess);
        }
        isGenerating = true;
        btn.setEnabled(false);
        inp.setText("");

        // 1) Add user message
        messages.add(new ChatMessage(ChatMessage.USER, prompt));
        adapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();

        // 2) Add an empty bot message placeholder that we'll stream into
        ChatMessage botMsg = new ChatMessage(ChatMessage.BOT, "");
        messages.add(botMsg);
        int botIndex = messages.size() - 1;
        adapter.notifyItemInserted(botIndex);
        scrollToBottom();

        // 3) Streaming listeners
        Consumer<String> tokenListener = token -> runOnUiThread(() -> {
            botMsg.appendText(token);
            adapter.notifyItemChanged(botIndex);
            scrollToBottom();
        });

        Consumer<String> onComplete = response -> runOnUiThread(() -> {
            // ensure a newline (optional)
            if (!botMsg.getText().endsWith("\n")) {
                botMsg.appendText("\n");
                conversationHistory.append("").append(prompt).append("\n");
                conversationHistory.append("").append(botMsg.getText()).append("\n");
                adapter.notifyItemChanged(botIndex);
            }
            btn.setEnabled(true);
            isGenerating = false;
            scrollToBottom();
        });

        // 4) Generate
        modelRunner.generateResponse(prompt, maxLength, lengthPenalty, tokenListener, onComplete, conversationHistory);
    }

    private void scrollToBottom() {
        rv.scrollToPosition(Math.max(0, messages.size() - 1));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (modelRunner != null) modelRunner.close();
    }
    private void openSettingsDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Model Settings");

        // Inflate the dialog layout
        final android.view.View view = getLayoutInflater().inflate(R.layout.dialogbox, null);
        builder.setView(view);

        EditText etMaxLength = view.findViewById(R.id.length);
        EditText etPenalty = view.findViewById(R.id.penalty);

        // Pre-fill current values
        etMaxLength.setText(String.valueOf(maxLength));
        etPenalty.setText(String.valueOf(lengthPenalty));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String maxLenStr = etMaxLength.getText().toString().trim();
            String penaltyStr = etPenalty.getText().toString().trim();

            if (!maxLenStr.isEmpty()) {
                maxLength = Integer.parseInt(maxLenStr);
            }

            if (!penaltyStr.isEmpty()) {
                lengthPenalty = Float.parseFloat(penaltyStr);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

}
