
package pt.minddeck.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StudyActivity extends AppCompatActivity {

    private FlashcardViewModel viewModel;

    private TextView textProgress;
    private TextView textCardSide;
    private TextView textCardContent;
    private TextView textEmpty;

    private ProgressBar studyProgress;

    private Button buttonShowAnswer;
    private Button buttonWrong;
    private Button buttonCorrect;

    private View answerButtons;

    private final List<Flashcard> cards = new ArrayList<>();
    private final Set<Flashcard> completedCards = new HashSet<>();
    private final Set<Flashcard> repeatedCards = new HashSet<>();

    private int currentIndex = 0;
    private int initialTotal = 0;
    private boolean answerRevealed = false;
    private boolean answerSubmitted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study);

        textProgress = findViewById(R.id.textProgress);
        textCardSide = findViewById(R.id.textCardSide);
        textCardContent = findViewById(R.id.textCardContent);
        textEmpty = findViewById(R.id.textEmpty);

        studyProgress = findViewById(R.id.studyProgress);

        buttonShowAnswer = findViewById(R.id.buttonShowAnswer);
        buttonWrong = findViewById(R.id.buttonWrong);
        buttonCorrect = findViewById(R.id.buttonCorrect);

        answerButtons = findViewById(R.id.answerButtons);

        viewModel = new ViewModelProvider(this)
                .get(FlashcardViewModel.class);

        buttonShowAnswer.setOnClickListener(v -> showAnswer());

        buttonWrong.setOnClickListener(v -> submitAnswer(false));

        buttonCorrect.setOnClickListener(v -> submitAnswer(true));

        loadCards();
    }

    private void loadCards() {

        long[] receivedDeckIds =
        getIntent().getLongArrayExtra("deck_ids");

        ArrayList<Long> deckIds = new ArrayList<>();

        if (receivedDeckIds != null) {
            for (long id : receivedDeckIds) {
                deckIds.add(id);
            }
        }

        if (deckIds == null || deckIds.isEmpty()) {
            showEmptyState();
            return;
        }

        viewModel.getCardsToReviewByDecks(
                deckIds,
                result -> runOnUiThread(() -> {

                    cards.clear();
                    cards.addAll(result);

                    initialTotal = cards.size();
                    currentIndex = 0;

                    if (cards.isEmpty()) {
                        showEmptyState();
                    } else {
                        showCurrentCard();
                    }
                })
        );
    }

    private void showCurrentCard() {

        if (currentIndex >= cards.size()) {
            showFinishedState();
            return;
        }

        Flashcard card = cards.get(currentIndex);

        answerRevealed = false;
        answerSubmitted = false;

        textCardSide.setText("PERGUNTA");
        textCardContent.setText(card.front);

        buttonShowAnswer.setVisibility(View.VISIBLE);
        buttonShowAnswer.setEnabled(true);

        answerButtons.setVisibility(View.GONE);

        buttonWrong.setEnabled(true);
        buttonCorrect.setEnabled(true);

        updateProgress();
    }

    private void showAnswer() {

        if (answerRevealed || currentIndex >= cards.size()) {
            return;
        }

        answerRevealed = true;

        Flashcard card = cards.get(currentIndex);

        textCardSide.setText("RESPOSTA");
        textCardContent.setText(card.back);

        buttonShowAnswer.setVisibility(View.GONE);
        answerButtons.setVisibility(View.VISIBLE);
    }

    private void submitAnswer(boolean wasCorrect) {

        if (!answerRevealed || answerSubmitted
                || currentIndex >= cards.size()) {
            return;
        }

        answerSubmitted = true;

        buttonWrong.setEnabled(false);
        buttonCorrect.setEnabled(false);

        Flashcard card = cards.get(currentIndex);

        viewModel.reviewCard(card, wasCorrect);

        if (wasCorrect) {
            completedCards.add(card);
        } else if (repeatedCards.add(card)) {
            // Cada cartão errado volta a aparecer uma vez.
            cards.add(card);
        }

        currentIndex++;

        showCurrentCard();
    }

    private void updateProgress() {

        int completed = completedCards.size();

        int percentage = initialTotal == 0
                ? 0
                : (completed * 100) / initialTotal;

        studyProgress.setProgress(percentage);

        textProgress.setText(
                "Concluídos: " + completed
                        + " de " + initialTotal
        );
    }

    private void showEmptyState() {

        textProgress.setVisibility(View.GONE);
        studyProgress.setVisibility(View.GONE);
        textCardSide.setVisibility(View.GONE);
        textCardContent.setVisibility(View.GONE);
        buttonShowAnswer.setVisibility(View.GONE);
        answerButtons.setVisibility(View.GONE);

        textEmpty.setVisibility(View.VISIBLE);
        textEmpty.setText(
                "Não existem cartões pendentes para estudar."
        );
    }

    private void showFinishedState() {

        textCardSide.setVisibility(View.GONE);
        textCardContent.setVisibility(View.GONE);
        buttonShowAnswer.setVisibility(View.GONE);
        answerButtons.setVisibility(View.GONE);

        textEmpty.setVisibility(View.VISIBLE);
        textEmpty.setText(
                "Sessão concluída! Excelente trabalho."
        );

        textProgress.setText(
                "Concluídos: " + completedCards.size()
                        + " de " + initialTotal
        );

        studyProgress.setProgress(100);
    }
}
