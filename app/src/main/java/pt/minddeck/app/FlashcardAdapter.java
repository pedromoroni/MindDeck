
package pt.minddeck.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FlashcardAdapter
        extends RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder> {

    private final List<Flashcard> cards = new ArrayList<>();

    @NonNull
    @Override
    public FlashcardViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_flashcard, parent, false);

        return new FlashcardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull FlashcardViewHolder holder,
            int position
    ) {
        Flashcard card = cards.get(position);

        holder.textFront.setText(card.front);
        holder.textBack.setText(card.back);

        holder.textReference.setText(
                card.sourceReference == null
                        || card.sourceReference.isEmpty()
                        ? "Sem referência"
                        : "Referência: " + card.sourceReference
        );
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    public void setCards(List<Flashcard> newCards) {
        cards.clear();

        if (newCards != null) {
            cards.addAll(newCards);
        }

        notifyDataSetChanged();
    }

    static class FlashcardViewHolder extends RecyclerView.ViewHolder {

        TextView textFront;
        TextView textBack;
        TextView textReference;

        FlashcardViewHolder(@NonNull View itemView) {
            super(itemView);

            textFront = itemView.findViewById(
                    R.id.textFlashcardFront
            );

            textBack = itemView.findViewById(
                    R.id.textFlashcardBack
            );

            textReference = itemView.findViewById(
                    R.id.textFlashcardReference
            );
        }
    }
}
