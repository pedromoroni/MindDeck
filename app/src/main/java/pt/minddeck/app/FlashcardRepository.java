
package pt.minddeck.app;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FlashcardRepository {

    private final MindDeckDatabase database;
    private final FlashcardDao flashcardDao;
    private final DeckDao deckDao;
    private final ReviewLogDao reviewLogDao;

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    public FlashcardRepository(Context context) {

        database = MindDeckDatabase.getDatabase(context);

        flashcardDao = database.flashcardDao();
        deckDao = database.deckDao();
        reviewLogDao = database.reviewLogDao();
    }

    // LIVROS / BARALHOS

    public LiveData<List<Deck>> getAllDecks() {
        return deckDao.getAllDecks();
    }

    public LiveData<Integer> getDeckCount() {
        return deckDao.getDeckCount();
    }

    public void insertDeck(Deck deck) {
        executorService.execute(() -> deckDao.insert(deck));
    }

    public void updateDeck(Deck deck) {
        executorService.execute(() -> deckDao.update(deck));
    }

    public void deleteDeck(Deck deck) {
        executorService.execute(() -> deckDao.delete(deck));
    }

    // FLASHCARDS

    public LiveData<List<Flashcard>> getAllFlashcards() {
        return flashcardDao.getAllFlashcards();
    }

    public LiveData<Integer> getTotalCards() {
        return flashcardDao.getTotalCards();
    }

    public LiveData<Integer> getDueCards(long currentTime) {
        return flashcardDao.getDueCards(currentTime);
    }

    public LiveData<List<Flashcard>> getCardsByDeck(long deckId) {
        return flashcardDao.getCardsByDeck(deckId);
    }

    public LiveData<Integer> getCardCountByDeck(long deckId) {
        return flashcardDao.getCardCountByDeck(deckId);
    }

    public void insert(Flashcard flashcard) {
        executorService.execute(() ->
                flashcardDao.insert(flashcard));
    }

    public void update(Flashcard flashcard) {
        executorService.execute(() ->
                flashcardDao.update(flashcard));
    }

    public void delete(Flashcard flashcard) {
        executorService.execute(() ->
                flashcardDao.delete(flashcard));
    }

    // ESTUDO E REPETIÇÃO ESPAÇADA

    public void reviewCard(
            Flashcard card,
            boolean wasCorrect
    ) {

        executorService.execute(() -> {

            database.runInTransaction(() -> {

                ReviewLog log =
                        LeitnerScheduler.processAnswer(
                                card,
                                wasCorrect
                        );

                flashcardDao.update(card);
                reviewLogDao.insert(log);
            });
        });
    }

    // HISTÓRICO DE REVISÕES

    public void insertReviewLog(ReviewLog log) {
        executorService.execute(() ->
                reviewLogDao.insert(log));
    }

    public LiveData<List<ReviewLog>> getReviewHistory(
            long flashcardId
    ) {
        return reviewLogDao.getHistory(flashcardId);
    }

    public LiveData<Integer> getTotalReviews() {
        return reviewLogDao.getTotalReviews();
    }

    public LiveData<Integer> getCorrectReviews() {
        return reviewLogDao.getCorrectReviews();
    }

    public LiveData<Integer> getIncorrectReviews() {
        return reviewLogDao.getIncorrectReviews();
    }

    public LiveData<Integer> getReviewsSince(long startTime) {
        return reviewLogDao.getReviewsSince(startTime);
    }

    
    public List<Flashcard> getCardsToReview(long currentTime) {
        return flashcardDao.getCardsToReview(currentTime);
    }


    public void getCardsToReviewAsync(
            long currentTime,
            java.util.function.Consumer<List<Flashcard>> callback
    ) {
        executorService.execute(() -> {
            List<Flashcard> cards =
                    flashcardDao.getCardsToReview(currentTime);

            callback.accept(cards);
        });
    }


    public void getCardsToReviewByDecks(
            List<Long> deckIds,
            long currentTime,
            java.util.function.Consumer<List<Flashcard>> callback
    ) {
        executorService.execute(() -> {

            List<Flashcard> cards =
                    flashcardDao.getCardsToReviewByDecks(
                            deckIds,
                            currentTime
                    );

            callback.accept(cards);
        });
    }

}
