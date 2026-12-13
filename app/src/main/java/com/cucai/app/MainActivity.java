package com.cucai.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String VIP_CODE = "CUCVIP2026";
    private boolean isVipUnlocked = false;

    private EditText etVipCode, etMessage;
    private Button btnUnlock, btnSend;
    private TextView tvChatLog;
    private ScrollView scrollChat;

    private final Map<String, String> spellingFixes = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etVipCode = findViewById(R.id.etVipCode);
        btnUnlock = findViewById(R.id.btnUnlock);
        tvChatLog = findViewById(R.id.tvChatLog);
        scrollChat = findViewById(R.id.scrollChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        setupSpellDictionary();

        btnUnlock.setOnClickListener(v -> {
            String entered = etVipCode.getText().toString().trim();
            if (VIP_CODE.equals(entered)) {
                isVipUnlocked = true;
                appendLine("CUC AI (Good Bro): VIP unlocked! Full access ready, bro.");
                etVipCode.setText("");
            } else {
                appendLine("CUC AI (Good Bro): Invalid VIP code, bro. Try again!");
            }
        });

        btnSend.setOnClickListener(v -> {
            String userText = etMessage.getText().toString().trim();
            if (userText.isEmpty()) return;

            appendLine("You: " + userText);
            etMessage.setText("");

            String corrected = spellCheck(userText);
            if (!corrected.equalsIgnoreCase(userText)) {
                appendLine("Spell Check: Did you mean \"" + corrected + "\"?");
            }

            String reply = generateReply(corrected);
            appendLine("CUC AI: " + reply);
        });
    }

    private void setupSpellDictionary() {
        spellingFixes.put("physisc", "physics");
        spellingFixes.put("physic", "physics");
        spellingFixes.put("chemitry", "chemistry");
        spellingFixes.put("chemestry", "chemistry");
        spellingFixes.put("geograpy", "geography");
        spellingFixes.put("geogaphy", "geography");
        spellingFixes.put("calculater", "calculator");
        spellingFixes.put("unlok", "unlock");
    }

    private String spellCheck(String input) {
        String[] words = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String lower = words[i].toLowerCase().replaceAll("[^a-z0-9]", "");
            if (spellingFixes.containsKey(lower)) {
                sb.append(spellingFixes.get(lower));
            } else {
                sb.append(words[i]);
            }
            if (i < words.length - 1) sb.append(" ");
        }
        return sb.toString();
    }

    private String generateReply(String query) {
        String q = query.toLowerCase();

        if (q.contains("vip") || q.contains("status")) {
            return isVipUnlocked
                    ? "VIP status is ACTIVE, good bro. All features unlocked!"
                    : "VIP is locked right now. Enter VIP code above to unlock full bro perks.";
        }

        if (q.startsWith("math ") || q.startsWith("calc ") || q.matches(".*\\d+\\s*[+\\-*/]\\s*\\d+.*")) {
            String expr = q.replaceAll("^(math|calc)\\s*", "").trim();
            return solveSimpleMath(expr);
        }

        if (q.contains("force") || q.contains("f=ma") || q.contains("velocity") || q.contains("physics")) {
            return "Physics (Good Bro): Force F = m * a, and v = u + a * t. Share mass, acceleration, or time and I will calculate it for you!";
        }

        if (q.contains("water") || q.contains("h2o") || q.contains("ph") || q.contains("chemistry")) {
            return "Chemistry (Good Bro): Water is H2O (2 Hydrogen + 1 Oxygen). Neutral pH at 25°C is 7.";
        }

        if (q.contains("capital") || q.contains("earth") || q.contains("river") || q.contains("geography")) {
            return "Geography (Good Bro): Earth has 7 continents and 5 oceans. Ask any country, river, or map question!";
        }

        if (!isVipUnlocked) {
            return "Good Bro here! Basic mode active. Ask physics, chemistry, geography, or simple math (like 12 * 4)—or unlock VIP for full access.";
        }

        return "Good Bro here! Got your message: \"" + query + "\". Ask me math, physics, chemistry, geography, or spell checks anytime!";
    }

    private String solveSimpleMath(String expr) {
        try {
            String clean = expr.replaceAll("[^0-9.+\\-*/]", "");
            if (clean.contains("+")) {
                String[] p = clean.split("\\+");
                return "Result = " + (Double.parseDouble(p[0]) + Double.parseDouble(p[1]));
            } else if (clean.contains("-")) {
                String[] p = clean.split("-");
                return "Result = " + (Double.parseDouble(p[0]) - Double.parseDouble(p[1]));
            } else if (clean.contains("*")) {
                String[] p = clean.split("\\*");
                return "Result = " + (Double.parseDouble(p[0]) * Double.parseDouble(p[1]));
            } else if (clean.contains("/")) {
                String[] p = clean.split("/");
                double b = Double.parseDouble(p[1]);
                if (b == 0) return "Cannot divide by zero, bro!";
                return "Result = " + (Double.parseDouble(p[0]) / b);
            }
        } catch (Exception ignored) {
        }
        return "Try typing a simple expression like 25 * 4 or 100 / 5.";
    }

    private void appendLine(String line) {
        tvChatLog.append("\n\n" + line);
        scrollChat.post(() -> scrollChat.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
