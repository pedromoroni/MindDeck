
package pt.minddeck.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ReviewLogDao {

    @Insert
    long insert(ReviewLog reviewLog);

    @Query(
        "SELECT * FROM review_logs " +
        "WHERE flashcardId = :flashcardId " +
        "ORDER BY reviewedAt DESC"
    )
    LiveData<List<ReviewLog>> getHistory(long flashcardId);

    @Query("SELECT COUNT(*) FROM review_logs")
    LiveData<Integer> getTotalReviews();

    @Query(
        "SELECT COUNT(*) FROM review_logs " +
        "WHERE wasCorrect = 1"
    )
    LiveData<Integer> getCorrectReviews();

    @Query(
        "SELECT COUNT(*) FROM review_logs " +
        "WHERE wasCorrect = 0"
    )
    LiveData<Integer> getIncorrectReviews();

    @Query(
        "SELECT COUNT(*) FROM review_logs " +
        "WHERE reviewedAt >= :startTime"
    )
    LiveData<Integer> getReviewsSince(long startTime);
}
