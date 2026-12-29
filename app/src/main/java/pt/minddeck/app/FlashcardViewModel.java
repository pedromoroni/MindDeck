
package pt.minddeck.app;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class FlashcardViewModel extends AndroidViewModel {

    private final FlashcardRepository repository;

    private final LiveData<Integer> totalCards;
    private final LiveData<Integer> dueCards;
    private final LiveData<List<Deck>> allDecks;
    private final LiveData<List<Flashcard>> allFlashcards;
    private final LiveData<Integer> deckCount;

    public FlashcardViewModel(@NonNull Application application) {
        super(application);

        repository = new FlashcardRepository(application);

        totalCards = repository.getTotalCards();

        dueCards = repository.getDueCards(
                System.currentTimeMillis()
        );

        allDecks = repository.getAllDecks();
        allFlashcards = repository.getAllFlashcards();
        deckCount = repository.getDeckCount();
    }

    // DASHBOARD

    public LiveData<Integer> getTotalCards() {
        return totalCards;
    }

    public LiveData<Integer> getDueCards() {
        return dueCards;
    }

    public LiveData<Integer> getDeckCount() {
        return deckCount;
    }

    // LIVROS

    public LiveData<List<Deck>> getAllDecks() {
        return allDecks;
    }

    public LiveData<List<Flashcard>> getCardsByDeck(long deckId) {
        return repository.getCardsByDeck(deckId);
    }

    public LiveData<Integer> getCardCountByDeck(long deckId) {
        return repository.getCardCountByDeck(deckId);
    }

    public void insertDeck(Deck deck) {
        repository.insertDeck(deck);
    }

    public void updateDeck(Deck deck) {
        repository.updateDeck(deck);
    }

    public void deleteDeck(Deck deck) {
        repository.deleteDeck(deck);
    }

    // FLASHCARDS

    public LiveData<List<Flashcard>> getAllFlashcards() {
        return allFlashcards;
    }

    public void insert(Flashcard flashcard) {
        repository.insert(flashcard);
    }

    public void update(Flashcard flashcard) {
        repository.update(flashcard);
    }

    public void delete(Flashcard flashcard) {
        repository.delete(flashcard);
    }

    // HISTÓRICO

    public void insertReviewLog(ReviewLog log) {
        repository.insertReviewLog(log);
    }

    public LiveData<List<ReviewLog>> getReviewHistory(long flashcardId) {
        return repository.getReviewHistory(flashcardId);
    }

    // ESTATÍSTICAS

    public LiveData<Integer> getTotalReviews() {
        return repository.getTotalReviews();
    }

    public LiveData<Integer> getCorrectReviews() {
        return repository.getCorrectReviews();
    }

    public LiveData<Integer> getIncorrectReviews() {
        return repository.getIncorrectReviews();
    }

    public LiveData<Integer> getReviewsSince(long startTime) {
        return repository.getReviewsSince(startTime);
    }

    // ESTUDO

    public void reviewCard(
            Flashcard card,
            boolean wasCorrect
    ) {
        repository.reviewCard(card, wasCorrect);
    }


    public void getCardsToReview(
            java.util.function.Consumer<List<Flashcard>> callback
    ) {
        repository.getCardsToReviewAsync(
                System.currentTimeMillis(),
                callback
        );
    }


    public void getCardsToReviewByDecks(
            List<Long> deckIds,
            java.util.function.Consumer<List<Flashcard>> callback
    ) {
        repository.getCardsToReviewByDecks(
                deckIds,
                System.currentTimeMillis(),
                callback
        );
    }

}
