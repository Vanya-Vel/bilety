package ua.edu.study.questions;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(24, 48, 66);
    private static final int TEAL = Color.rgb(14, 138, 120);
    private static final int MUTED = Color.rgb(101, 121, 132);
    private static final int PAPER = Color.rgb(244, 247, 245);
    private final List<Question> questions = new ArrayList<>();
    private EditText searchInput;
    private TextView questionTitle, answerText, positionText, statusText;
    private int currentIndex = 0;

    private static class Question {
        int variant, number;
        String title, answer;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(16, 42, 67));
        getWindow().setNavigationBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        loadQuestions();
        buildScreen();
        showQuestion(0);
    }

    private void loadQuestions() {
        try (InputStream in = getAssets().open("questions.json"); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            JSONArray data = new JSONArray(out.toString("UTF-8"));
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i); Question q = new Question();
                q.variant = item.getInt("variant"); q.number = item.getInt("number");
                q.title = item.getString("title"); q.answer = item.getString("answer"); questions.add(q);
            }
        } catch (Exception e) { throw new IllegalStateException("Не вдалося відкрити базу питань", e); }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(PAPER);
        root.setPadding(dp(20), dp(18), dp(20), dp(12));
        setContentView(root);

        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(18), dp(20), dp(18));
        hero.setBackground(round(Color.rgb(16, 42, 67), dp(22)));
        TextView eyebrow = label("ПІДГОТОВКА ДО ІСПИТУ", 11, Color.rgb(143, 220, 203), true);
        TextView heading = label("Білети", 29, Color.WHITE, true); heading.setPadding(0, dp(5), 0, dp(3));
        TextView subtitle = label("Програмні платформи інфокомунікацій", 14, Color.rgb(214, 228, 235), false);
        hero.addView(eyebrow); hero.addView(heading); hero.addView(subtitle);
        root.addView(hero, new LinearLayout.LayoutParams(-1, -2));

        TextView searchLabel = label("Знайти питання", 15, INK, true); searchLabel.setPadding(dp(2), dp(20), 0, dp(8)); root.addView(searchLabel);
        searchInput = new EditText(this); searchInput.setSingleLine(true); searchInput.setTextSize(16); searchInput.setTextColor(INK);
        searchInput.setHint("Номер білета й питання · 30.2"); searchInput.setHintTextColor(Color.rgb(144, 159, 165));
        searchInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH); searchInput.setPadding(dp(15), 0, dp(15), 0);
        searchInput.setBackground(round(Color.WHITE, dp(14)));
        root.addView(searchInput, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout controls = new LinearLayout(this); controls.setGravity(Gravity.CENTER_VERTICAL); controls.setPadding(0, dp(11), 0, dp(7));
        Button find = button("Шукати", TEAL, Color.WHITE); controls.addView(find, new LinearLayout.LayoutParams(0, dp(48), 1.0f));
        View gap = new View(this); controls.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        Button prev = button("‹", Color.WHITE, INK); controls.addView(prev, new LinearLayout.LayoutParams(dp(52), dp(48)));
        View gap2 = new View(this); controls.addView(gap2, new LinearLayout.LayoutParams(dp(8), 1));
        Button next = button("›", Color.WHITE, INK); controls.addView(next, new LinearLayout.LayoutParams(dp(52), dp(48)));
        root.addView(controls);
        statusText = label("", 12, MUTED, false); statusText.setPadding(dp(3), 0, 0, dp(8)); root.addView(statusText);

        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(19), dp(18), dp(19), dp(18));
        card.setBackground(round(Color.WHITE, dp(20)));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, 0, 1f); cardParams.topMargin = dp(3); root.addView(card, cardParams);
        LinearLayout meta = new LinearLayout(this); meta.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = label("ВІДПОВІДЬ", 10, TEAL, true); badge.setPadding(dp(10), dp(6), dp(10), dp(6)); badge.setBackground(round(Color.rgb(225, 244, 239), dp(20)));
        positionText = label("", 13, MUTED, true); positionText.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        meta.addView(badge, new LinearLayout.LayoutParams(0, -2, 1)); meta.addView(positionText, new LinearLayout.LayoutParams(-2, -2)); card.addView(meta);
        questionTitle = label("", 19, INK, true); questionTitle.setPadding(0, dp(16), 0, dp(12)); card.addView(questionTitle);
        View divider = new View(this); divider.setBackgroundColor(Color.rgb(231, 237, 234)); card.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        answerText = label("", 15, Color.rgb(57, 76, 87), false); answerText.setLineSpacing(dp(3), 1.0f); answerText.setPadding(0, dp(13), dp(2), dp(8));
        scroll.addView(answerText); card.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        find.setOnClickListener(v -> findQuestion());
        searchInput.setOnEditorActionListener((v, action, event) -> { if (action == EditorInfo.IME_ACTION_SEARCH) { findQuestion(); return true; } return false; });
        prev.setOnClickListener(v -> move(-1)); next.setOnClickListener(v -> move(1));
    }

    private void findQuestion() {
        String raw = searchInput.getText().toString().trim().replace(',', '.');
        if (!raw.matches("\\d+\\.\\d+")) { statusText.setText("Введіть номер у форматі 30.2"); return; }
        String[] parts = raw.split("\\."); int variant = Integer.parseInt(parts[0]), number = Integer.parseInt(parts[1]);
        int found = findIndex(variant, number);
        if (found < 0) { statusText.setText("Такого питання немає. Діапазон: 1.1–30.7"); return; }
        hideKeyboard(); showQuestion(found); statusText.setText("");
    }

    private int findIndex(int variant, int number) {
        for (int i = 0; i < questions.size(); i++) if (questions.get(i).variant == variant && questions.get(i).number == number) return i;
        return -1;
    }

    private void move(int direction) {
        if (questions.isEmpty()) return;
        currentIndex = (currentIndex + direction + questions.size()) % questions.size(); showQuestion(currentIndex);
        statusText.setText("");
        if (searchInput.length() == 0) return;
        searchInput.setText(questions.get(currentIndex).variant + "." + questions.get(currentIndex).number);
    }

    private void showQuestion(int index) {
        if (index < 0 || index >= questions.size()) return;
        currentIndex = index; Question q = questions.get(index);
        positionText.setText(q.variant + "." + q.number + "  ·  " + (index + 1) + "/" + questions.size());
        questionTitle.setText(q.title); answerText.setText(q.answer);
    }

    private void hideKeyboard() { ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(searchInput.getWindowToken(), 0); searchInput.clearFocus(); }
    private TextView label(String text, int size, int color, boolean bold) { TextView v = new TextView(this); v.setText(text); v.setTextSize(size); v.setTextColor(color); if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return v; }
    private Button button(String text, int color, int textColor) { Button b = new Button(this); b.setText(text); b.setTextColor(textColor); b.setTextSize(text.length() == 1 ? 26 : 14); b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setPadding(dp(5), 0, dp(5), 0); b.setBackground(round(color, dp(14))); return b; }
    private GradientDrawable round(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d; }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
