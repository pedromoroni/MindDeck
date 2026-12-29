
package pt.minddeck.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
    entities = {
        Deck.class,
        Flashcard.class,
        ReviewLog.class
    },
    version = 3,
    exportSchema = false
)
public abstract class MindDeckDatabase extends RoomDatabase {

    private static volatile MindDeckDatabase INSTANCE;

    public abstract FlashcardDao flashcardDao();
    public abstract DeckDao deckDao();
    public abstract ReviewLogDao reviewLogDao();

    // Migração da estrutura antiga para livros e cartas.
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS decks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "author TEXT, " +
                "description TEXT, " +
                "createdAt INTEGER NOT NULL)"
            );

            db.execSQL(
                "INSERT INTO decks (name, createdAt) " +
                "SELECT COALESCE(NULLIF(bookTitle, ''), 'Sem livro'), " +
                "MIN(createdAt) " +
                "FROM flashcards " +
                "GROUP BY COALESCE(NULLIF(bookTitle, ''), 'Sem livro')"
            );

            db.execSQL(
                "CREATE TABLE flashcards_new (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "deckId INTEGER NOT NULL, " +
                "front TEXT NOT NULL, " +
                "back TEXT NOT NULL, " +
                "sourceReference TEXT, " +
                "createdAt INTEGER NOT NULL, " +
                "updatedAt INTEGER NOT NULL, " +
                "nextReviewAt INTEGER NOT NULL, " +
                "lastReviewedAt INTEGER NOT NULL, " +
                "boxLevel INTEGER NOT NULL, " +
                "lapses INTEGER NOT NULL, " +
                "difficultyScore INTEGER NOT NULL, " +
                "isArchived INTEGER NOT NULL, " +
                "FOREIGN KEY(deckId) REFERENCES decks(id) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE)"
            );

            db.execSQL(
                "INSERT INTO flashcards_new (" +
                "id, deckId, front, back, sourceReference, " +
                "createdAt, updatedAt, nextReviewAt, lastReviewedAt, " +
                "boxLevel, lapses, difficultyScore, isArchived) " +
                "SELECT f.id, d.id, f.question, f.answer, NULL, " +
                "f.createdAt, f.createdAt, f.nextReviewDate, 0, " +
                "f.level, f.lapses, 0, 0 " +
                "FROM flashcards AS f " +
                "INNER JOIN decks AS d ON d.name = " +
                "COALESCE(NULLIF(f.bookTitle, ''), 'Sem livro')"
            );

            db.execSQL("DROP TABLE flashcards");
            db.execSQL(
                "ALTER TABLE flashcards_new RENAME TO flashcards"
            );

            db.execSQL(
                "CREATE INDEX index_flashcards_deckId " +
                "ON flashcards(deckId)"
            );

            db.execSQL(
                "CREATE INDEX index_flashcards_nextReviewAt " +
                "ON flashcards(nextReviewAt)"
            );
        }
    };

    // Criação do histórico de revisões.
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS review_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "flashcardId INTEGER NOT NULL, " +
                "reviewedAt INTEGER NOT NULL, " +
                "wasCorrect INTEGER NOT NULL, " +
                "intervalBefore INTEGER NOT NULL, " +
                "intervalAfter INTEGER NOT NULL, " +
                "FOREIGN KEY(flashcardId) REFERENCES flashcards(id) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE)"
            );

            db.execSQL(
                "CREATE INDEX index_review_logs_flashcardId " +
                "ON review_logs(flashcardId)"
            );

            db.execSQL(
                "CREATE INDEX index_review_logs_reviewedAt " +
                "ON review_logs(reviewedAt)"
            );
        }
    };

    public static MindDeckDatabase getDatabase(Context context) {

        if (INSTANCE == null) {
            synchronized (MindDeckDatabase.class) {

                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        MindDeckDatabase.class,
                        "minddeck_database"
                    )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .build();
                }
            }
        }

        return INSTANCE;
    }
}
