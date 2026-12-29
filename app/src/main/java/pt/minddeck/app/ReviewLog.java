
package pt.minddeck.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "review_logs",
    foreignKeys = @ForeignKey(
        entity = Flashcard.class,
        parentColumns = "id",
        childColumns = "flashcardId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index("flashcardId"),
        @Index("reviewedAt")
    }
)
public class ReviewLog {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long flashcardId;
    public long reviewedAt;

    public boolean wasCorrect;

    public long intervalBefore;
    public long intervalAfter;

    public ReviewLog(
            long flashcardId,
            boolean wasCorrect,
            long intervalBefore,
            long intervalAfter
    ) {
        this.flashcardId = flashcardId;
        this.wasCorrect = wasCorrect;
        this.intervalBefore = intervalBefore;
        this.intervalAfter = intervalAfter;
        this.reviewedAt = System.currentTimeMillis();
    }
}
