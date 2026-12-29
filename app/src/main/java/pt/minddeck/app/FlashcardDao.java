
package pt.minddeck.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FlashcardDao {

    @Insert
    void insert(Flashcard flashcard);

    @Update
    void update(Flashcard flashcard);

    @Delete
    void delete(Flashcard flashcard);

    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    LiveData<List<Flashcard>> getAllFlashcards();

    @Query("SELECT COUNT(*) FROM flashcards")
    LiveData<Integer> getTotalCards();

    @Query("SELECT COUNT(*) FROM flashcards WHERE nextReviewAt <= :currentTime AND isArchived = 0")
    LiveData<Integer> getDueCards(long currentTime);

    
    @Query("SELECT * FROM flashcards " +
           "WHERE nextReviewAt <= :currentTime " +
           "AND isArchived = 0 " +
           "ORDER BY difficultyScore DESC, " +
           "lapses DESC, nextReviewAt ASC")
    List<Flashcard> getCardsToReview(long currentTime);


    @Query("SELECT * FROM flashcards WHERE deckId = :deckId AND isArchived = 0 ORDER BY createdAt DESC")
    LiveData<List<Flashcard>> getCardsByDeck(long deckId);

    @Query("SELECT COUNT(*) FROM flashcards WHERE deckId = :deckId AND isArchived = 0")
    LiveData<Integer> getCardCountByDeck(long deckId);

    
    @Query("SELECT * FROM flashcards " +
           "WHERE deckId IN (:deckIds) " +
           "AND nextReviewAt <= :currentTime " +
           "AND isArchived = 0 " +
           "ORDER BY difficultyScore DESC, " +
           "lapses DESC, nextReviewAt ASC")
    List<Flashcard> getCardsToReviewByDecks(
            List<Long> deckIds,
            long currentTime
    );

}
