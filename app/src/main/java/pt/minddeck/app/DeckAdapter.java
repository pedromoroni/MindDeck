
package pt.minddeck.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DeckAdapter extends RecyclerView.Adapter<DeckAdapter.DeckViewHolder> {

    public interface OnDeckClickListener {
        void onDeckClick(Deck deck);
    }

    private final List<Deck> decks = new ArrayList<>();
    private final OnDeckClickListener listener;

    public DeckAdapter(OnDeckClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public DeckViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_deck, parent, false);

        return new DeckViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DeckViewHolder holder,
            int position
    ) {
        Deck deck = decks.get(position);

        holder.textDeckName.setText(deck.name);

        holder.textDeckAuthor.setText(
                deck.author == null || deck.author.isEmpty()
                        ? "Autor não indicado"
                        : deck.author
        );

        holder.textDeckDescription.setText(
                deck.description == null || deck.description.isEmpty()
                        ? "Sem descrição"
                        : deck.description
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeckClick(deck);
            }
        });
    }

    @Override
    public int getItemCount() {
        return decks.size();
    }

    public void setDecks(List<Deck> newDecks) {
        decks.clear();

        if (newDecks != null) {
            decks.addAll(newDecks);
        }

        notifyDataSetChanged();
    }

    static class DeckViewHolder extends RecyclerView.ViewHolder {

        TextView textDeckName;
        TextView textDeckAuthor;
        TextView textDeckDescription;

        DeckViewHolder(@NonNull View itemView) {
            super(itemView);

            textDeckName = itemView.findViewById(R.id.textDeckName);
            textDeckAuthor = itemView.findViewById(R.id.textDeckAuthor);
            textDeckDescription = itemView.findViewById(R.id.textDeckDescription);
        }
    }
}
