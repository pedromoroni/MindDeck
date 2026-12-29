
package pt.minddeck.app;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class DeckViewModel extends AndroidViewModel {

    private final FlashcardRepository repository;
    private final LiveData<List<Deck>> allDecks;

    public DeckViewModel(@NonNull Application application) {
        super(application);

        repository = new FlashcardRepository(application);
        allDecks = repository.getAllDecks();
    }

    public LiveData<List<Deck>> getAllDecks() {
        return allDecks;
    }

    public void insertDeck(Deck deck) {
        repository.insertDeck(deck);
    }
}
