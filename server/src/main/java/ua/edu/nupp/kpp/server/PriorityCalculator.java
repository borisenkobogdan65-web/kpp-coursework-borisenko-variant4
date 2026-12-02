package ua.edu.nupp.kpp.server;

/**
 * Розрахунок факторів та інтегрального показника пріоритету бронювання.
 * I = 0,40·F1 + 0,35·F2 + 0,25·F3, усі фактори в діапазоні 0..100.
 */
public final class PriorityCalculator {

    /** Нормативна тривалість очікування, діб: 10 діб і більше дають F1 = 100. */
    public static final int WAITING_LIMIT_DAYS = 10;

    private PriorityCalculator() {
    }

    /** F1 — тривалість очікування. */
    public static double factor1(int waitingDays) {
        if (waitingDays < 0) {
            throw new IllegalArgumentException(
                    "Кількість діб очікування не може бути від'ємною");
        }
        return Math.min(100.0, waitingDays * 100.0 / WAITING_LIMIT_DAYS);
    }

    /** F3 — дефіцит доступних примірників. */
    public static double factor3(int totalCopies, int availableCopies) {
        if (totalCopies <= 0 || availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException(
                    "Некоректна кількість примірників для розрахунку F3");
        }
        return (totalCopies - availableCopies) * 100.0 / totalCopies;
    }

    /** Інтегральний показник (індекс пріоритету), округлений до двох знаків. */
    public static double calculate(double f1, double f2, double f3) {
        check(f1);
        check(f2);
        check(f3);
        double result = 0.40 * f1 + 0.35 * f2 + 0.25 * f3;
        return Math.round(result * 100.0) / 100.0;
    }

    private static void check(double factor) {
        if (factor < 0 || factor > 100) {
            throw new IllegalArgumentException("Фактори мають бути в діапазоні 0..100");
        }
    }
}
