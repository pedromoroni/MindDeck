
package pt.minddeck.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.annotation.Nullable;

@Entity(
    tableName = "flashcards",
    foreignKeys = @ForeignKey(
        entity = Deck.class,
        parentColumns = "id",
        childColumns = "deckId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index("deckId"),
        @Index("nextReviewAt")
    }
)
public class Flashcard {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long deckId;

    public String front;
    public String back;
    @Nullable
    public String sourceReference;

    public long createdAt;
    public long updatedAt;
    public long nextReviewAt;
    public long lastReviewedAt;

    public int boxLevel;
    public int lapses;
    public int difficultyScore;

    public boolean isArchived;

    public Flashcard(
            long deckId,
            String front,
            String back,
            String sourceReference
    ) {
        this.deckId = deckId;
        this.front = front;
        this.back = back;
        this.sourceReference = sourceReference;

        long now = System.currentTimeMillis();

        this.createdAt = now;
        this.updatedAt = now;
        this.nextReviewAt = now;
        this.lastReviewedAt = 0;

        this.boxLevel = 1;
        this.lapses = 0;
        this.difficultyScore = 0;

        this.isArchived = false;
    }
}
