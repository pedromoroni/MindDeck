
package pt.minddeck.app;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LibraryActivity extends AppCompatActivity {

    private DeckViewModel deckViewModel;

    private DeckAdapter deckAdapter;

    private RecyclerView recyclerDecks;
    private TextView textNoDecks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library);

        Button buttonAddDeck = findViewById(R.id.buttonAddDeck);
        recyclerDecks = findViewById(R.id.recyclerDecks);
        textNoDecks = findViewById(R.id.textNoDecks);

        recyclerDecks.setLayoutManager(
                new LinearLayoutManager(this)
        );

        deckAdapter = new DeckAdapter(deck -> {

            android.content.Intent intent = new android.content.Intent(
                    LibraryActivity.this,
                    DeckDetailActivity.class
            );

            intent.putExtra("deck_id", deck.id);
            intent.putExtra("deck_name", deck.name);

            startActivity(intent);
        });
        recyclerDecks.setAdapter(deckAdapter);

        deckViewModel = new ViewModelProvider(this)
                .get(DeckViewModel.class);

        deckViewModel.getAllDecks().observe(this, this::showDecks);

        buttonAddDeck.setOnClickListener(v -> showAddDeckDialog());
    }

    private void showDecks(List<Deck> decks) {

        deckAdapter.setDecks(decks);

        boolean empty = decks == null || decks.isEmpty();

        textNoDecks.setVisibility(
                empty ? View.VISIBLE : View.GONE
        );

        recyclerDecks.setVisibility(
                empty ? View.GONE : View.VISIBLE
        );
    }


    private void showAddDeckDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 16, 48, 8);

        EditText inputName = new EditText(this);
        inputName.setHint("Nome do livro *");
        inputName.setSingleLine(true);

        EditText inputAuthor = new EditText(this);
        inputAuthor.setHint("Autor (opcional)");
        inputAuthor.setSingleLine(true);

        EditText inputDescription = new EditText(this);
        inputDescription.setHint("Descrição (opcional)");
        inputDescription.setMinLines(2);
        inputDescription.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        layout.addView(inputName);
        layout.addView(inputAuthor);
        layout.addView(inputDescription);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Adicionar livro")
                .setView(layout)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Adicionar", null)
                .create();

        dialog.setOnShowListener(unused -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name = inputName.getText()
                                .toString().trim();

                        String author = inputAuthor.getText()
                                .toString().trim();

                        String description = inputDescription.getText()
                                .toString().trim();

                        if (name.isEmpty()) {
                            inputName.setError(
                                    "Introduz o nome do livro."
                            );
                            return;
                        }

                        Deck deck = new Deck(
                                name,
                                author.isEmpty() ? null : author,
                                description.isEmpty() ? null : description
                        );

                        deckViewModel.insertDeck(deck);

                        Toast.makeText(
                                this,
                                "Livro adicionado à Biblioteca.",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }
}
