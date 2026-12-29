
package pt.minddeck.app;

public class LeitnerScheduler {

    private static final long DAY_IN_MILLIS =
            24L * 60 * 60 * 1000;

    private static final int[] INTERVALS = {
            1, 3, 7, 14, 30, 60
    };

    private LeitnerScheduler() {
        // Evita criar instâncias desta classe.
    }

    public static ReviewLog processAnswer(
            Flashcard card,
            boolean wasCorrect
    ) {

        long now = System.currentTimeMillis();

        // Intervalo anterior
        int oldLevel = Math.max(1,
                Math.min(card.boxLevel, 6));

        long intervalBefore =
                INTERVALS[oldLevel - 1] * DAY_IN_MILLIS;

        // Actualizar nível e dificuldade
        if (wasCorrect) {

            card.boxLevel = Math.min(6,
                    card.boxLevel + 1);

            card.difficultyScore = Math.max(0,
                    card.difficultyScore - 1);

        } else {

            card.boxLevel = 1;
            card.lapses++;
            card.difficultyScore++;
        }

        // Calcular novo intervalo
        long intervalAfter =
                INTERVALS[card.boxLevel - 1] * DAY_IN_MILLIS;

        // Actualizar datas do cartão
        card.lastReviewedAt = now;
        card.updatedAt = now;
        card.nextReviewAt = now + intervalAfter;

        // Registar revisão
        return new ReviewLog(
                card.id,
                wasCorrect,
                intervalBefore,
                intervalAfter
        );
    }

    public static int calculatePriority(
            Flashcard card,
            long currentTime
    ) {

        long overdueMillis =
                Math.max(0, currentTime - card.nextReviewAt);

        int overdueDays =
                (int) (overdueMillis / DAY_IN_MILLIS);

        return 1
                + (2 * card.difficultyScore)
                + Math.min(7, overdueDays);
    }
}
