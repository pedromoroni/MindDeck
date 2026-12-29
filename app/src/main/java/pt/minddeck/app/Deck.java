
package pt.minddeck.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.Nullable;

@Entity(tableName = "decks")
public class Deck {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;

    @Nullable
    public String author;

    @Nullable
    public String description;
    public long createdAt;

    public Deck(String name, String author, String description) {
        this.name = name;
        this.author = author;
        this.description = description;
        this.createdAt = System.currentTimeMillis();
    }
}
