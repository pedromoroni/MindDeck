
package pt.minddeck.app;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DeckDetailActivity extends AppCompatActivity {

    private FlashcardViewModel viewModel;
    private FlashcardAdapter adapter;

    private long deckId;
    private TextView textDeckTitle;
    private TextView textFlashcardCount;
    private TextView textNoFlashcards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_detail);

        deckId = getIntent().getLongExtra("deck_id", -1);

        String deckName = getIntent().getStringExtra("deck_name");

        if (deckId == -1) {
            finish();
            return;
        }

        textDeckTitle = findViewById(R.id.textDeckTitle);
        textFlashcardCount = findViewById(R.id.textFlashcardCount);
        textNoFlashcards = findViewById(R.id.textNoFlashcards);

        textDeckTitle.setText(
                deckName == null ? "Livro" : deckName
        );

        Button buttonAdd = findViewById(
                R.id.buttonAddFlashcard
        );

        RecyclerView recycler = findViewById(
                R.id.recyclerFlashcards
        );

        recycler.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new FlashcardAdapter();
        recycler.setAdapter(adapter);

        viewModel = new ViewModelProvider(this)
                .get(FlashcardViewModel.class);

        viewModel.getCardsByDeck(deckId).observe(
                this,
                this::showCards
        );

        viewModel.getCardCountByDeck(deckId).observe(
                this,
                count -> {
                    int total = count == null ? 0 : count;
                    textFlashcardCount.setText(
                            total + (total == 1
                                    ? " cartão"
                                    : " cartões")
                    );
                }
        );

        buttonAdd.setOnClickListener(
                v -> showAddFlashcardDialog()
        );
    }

    private void showCards(List<Flashcard> cards) {

        adapter.setCards(cards);

        boolean empty = cards == null || cards.isEmpty();

        textNoFlashcards.setVisibility(
                empty ? View.VISIBLE : View.GONE
        );
    }

    private void showAddFlashcardDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 16, 48, 8);

        EditText inputFront = new EditText(this);
        inputFront.setHint("Pergunta / Frente");
        inputFront.setMinLines(2);
        inputFront.setGravity(
                android.view.Gravity.TOP
        );
        inputFront.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        EditText inputBack = new EditText(this);
        inputBack.setHint("Resposta / Verso");
        inputBack.setMinLines(3);
        inputBack.setGravity(
                android.view.Gravity.TOP
        );
        inputBack.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        EditText inputReference = new EditText(this);
        inputReference.setHint("Página ou capítulo (opcional)");
        inputReference.setSingleLine(true);

        layout.addView(inputFront);
        layout.addView(inputBack);
        layout.addView(inputReference);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Criar flashcard")
                .setView(layout)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Adicionar", null)
                .create();

        dialog.setOnShowListener(unused -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String front = inputFront.getText()
                                .toString().trim();

                        String back = inputBack.getText()
                                .toString().trim();

                        String reference = inputReference.getText()
                                .toString().trim();

                        if (front.isEmpty()) {
                            inputFront.setError(
                                    "Escreve a pergunta."
                            );
                            return;
                        }

                        if (back.isEmpty()) {
                            inputBack.setError(
                                    "Escreve a resposta."
                            );
                            return;
                        }

                        Flashcard card = new Flashcard(
                                deckId,
                                front,
                                back,
                                reference.isEmpty() ? null : reference
                        );

                        viewModel.insert(card);

                        Toast.makeText(
                                this,
                                "Flashcard adicionado.",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }
}
