
package pt.minddeck.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DeckDao {

    @Insert
    long insert(Deck deck);

    @Update
    void update(Deck deck);

    @Delete
    void delete(Deck deck);

    @Query("SELECT * FROM decks ORDER BY name ASC")
    LiveData<List<Deck>> getAllDecks();

    @Query("SELECT * FROM decks WHERE id = :deckId LIMIT 1")
    Deck getDeckById(long deckId);

    @Query("SELECT COUNT(*) FROM decks")
    LiveData<Integer> getDeckCount();
}
