
package pt.minddeck.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeckSelectionActivity extends AppCompatActivity {

    private DeckViewModel deckViewModel;

    private LinearLayout deckCheckboxContainer;
    private TextView textNoDecks;
    private Button buttonStartStudy;

    private final Map<Long, CheckBox> deckCheckboxes = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_selection);

        deckCheckboxContainer = findViewById(R.id.deckCheckboxContainer);
        textNoDecks = findViewById(R.id.textNoDecks);
        buttonStartStudy = findViewById(R.id.buttonStartStudy);

        deckViewModel = new ViewModelProvider(this)
                .get(DeckViewModel.class);

        buttonStartStudy.setOnClickListener(v -> startStudy());

        deckViewModel.getAllDecks().observe(this, this::showDecks);
    }

    private void showDecks(List<Deck> decks) {

        deckCheckboxContainer.removeAllViews();
        deckCheckboxes.clear();

        if (decks == null || decks.isEmpty()) {
            textNoDecks.setVisibility(View.VISIBLE);
            buttonStartStudy.setEnabled(false);
            return;
        }

        textNoDecks.setVisibility(View.GONE);

        for (Deck deck : decks) {

            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(deck.name);
            checkBox.setTextSize(17);
            checkBox.setPadding(8, 12, 8, 12);

            deckCheckboxContainer.addView(checkBox);

            deckCheckboxes.put(deck.id, checkBox);

            checkBox.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> updateStartButton()
            );
        }

        updateStartButton();
    }

    private void updateStartButton() {

        boolean hasSelection = false;

        for (CheckBox checkBox : deckCheckboxes.values()) {
            if (checkBox.isChecked()) {
                hasSelection = true;
                break;
            }
        }

        buttonStartStudy.setEnabled(hasSelection);
    }

    private void startStudy() {

        ArrayList<Long> selectedDeckIds = new ArrayList<>();

        for (Map.Entry<Long, CheckBox> entry
                : deckCheckboxes.entrySet()) {

            if (entry.getValue().isChecked()) {
                selectedDeckIds.add(entry.getKey());
            }
        }

        if (selectedDeckIds.isEmpty()) {
            return;
        }

        long[] deckIds = new long[selectedDeckIds.size()];

        for (int i = 0; i < selectedDeckIds.size(); i++) {
            deckIds[i] = selectedDeckIds.get(i);
        }

        Intent intent = new Intent(
                this,
                StudyActivity.class
        );

        intent.putExtra("deck_ids", deckIds);

        startActivity(intent);
    }
}
