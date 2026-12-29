/** Session-only simulation. Monetary amounts are integer paise. */
final class TravelCard {
    private long paise;

    long balance() { return paise; }

    void topUp(int rupees) {
        if (rupees < 1 || rupees > 5000) throw new IllegalArgumentException("Invalid top-up");
        paise = Math.addExact(paise, rupees * 100L);
    }

    static long quote(RouteResult route, int hour) {
        if (!route.isFound() || hour < 0 || hour > 23) throw new IllegalArgumentException("Invalid trip");
        boolean peak = (hour >= 8 && hour < 10) || (hour >= 17 && hour < 20);
        return route.getConnections().size() * (peak ? 500L : 450L);
    }

    boolean pay(RouteResult route, int hour) {
        long fare = quote(route, hour);
        if (fare == 0 || fare > paise) return false;
        paise -= fare;
        return true;
    }
}
