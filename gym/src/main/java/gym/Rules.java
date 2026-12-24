package gym;

/** Pure business rules: the easiest target for partition and boundary tests. */
public final class Rules {
    public static final double MONTHLY = 30, NO_SHOW_FEE = 5;
    public static final int MAX_FAILS = 3, MAX_WAITLIST = 10, CANCEL_HOURS = 2;

    private Rules() {}

    public static void range(long v, long min, long max, String what) {
        if (v < min || v > max) throw new IllegalArgumentException(what + " must be " + min + "-" + max);
    }
    public static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
    public static void password(String p) {
        range(p.length(), 8, 20, "Password length");
    }
    public static double price(int months) {
        range(months, 1, 12, "Months");
        double discount = months == 12 ? 0.20 : months >= 6 ? 0.10 : months >= 3 ? 0.05 : 0;
        return months * MONTHLY * (1 - discount);
    }
    public static double promo(double price, String code) {
        if (code.isBlank()) return price;
        if (code.equals("SAVE10")) return price * 0.90;
        if (code.equals("STUDENT20")) return price * 0.80;
        throw new IllegalArgumentException("Invalid promo code");
    }
    public static double refund(double paid, long daysLeft, long totalDays) {
        return Math.max(0, Math.min(daysLeft, totalDays)) * paid * 0.8 / totalDays;
    }
}
