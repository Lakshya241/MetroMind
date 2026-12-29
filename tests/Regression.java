import java.util.Map;

public class Regression {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        MetroMindService app = new MetroMindService();
        RouteEngine engine = app.getRouteEngine();
        int pairs = 0;
        for (Station a : app.getAllStations()) {
            Map<Station, Integer> hops = Reachability.within(app.getGraph(), a, 63);
            check(hops.size() == 62, "Disconnected network");
            for (Station b : app.getAllStations()) {
                RouteResult r = engine.findRoute(a, b, RouteEngine.Criteria.FEWEST_STOPS);
                check(r.isFound() && r.getConnections().size() == hops.getOrDefault(b, 0),
                        a.getName() + " -> " + b.getName());
                pairs++;
            }
        }

        MetroMindService small = new MetroMindService(new MetroGraph());
        Station a = small.addStation("a", "Alpha");
        Station b = small.addStation("b", "Bravo");
        Station c = small.addStation("c", "Charlie");
        small.addTrackConnection(a, b, MetroLine.GREEN, 1, 1);
        small.addTrackConnection(b, c, MetroLine.PURPLE, 1, 1);
        small.addTrackConnection(a, c, MetroLine.GREEN, 12000, 20);
        engine = small.getRouteEngine();
        RouteResult direct = engine.findRoute(a, c, RouteEngine.Criteria.FEWEST_INTERCHANGES);
        check(direct.getConnections().size() == 1, "Transfers must outrank distance");
        check(engine.findRoute(a, c, RouteEngine.Criteria.FASTEST_TIME).getTotalTimeMinutes() == 6,
                "Include transfer delay");
        small.toggleTrackStatus("Alpha", "Charlie", false);
        check(Reachability.within(small.getGraph(), c, 1).size() == 1, "Reverse closure");
        RouteResult via = engine.findRoute(a, c, RouteEngine.Criteria.FEWEST_STOPS);
        check(via.getInterchanges().equals(java.util.List.of(b)), "Change at Bravo");
        TravelCard card = new TravelCard();
        for (int h : new int[]{7,10,16,20}) check(TravelCard.quote(via,h) == 900, "Off peak");
        for (int h : new int[]{8,9,17,19}) check(TravelCard.quote(via,h) == 1000, "Peak");
        card.topUp(9);
        check(!card.pay(via,8) && card.balance() == 900, "Refuse without debit");
        check(card.pay(via,10) && card.balance() == 0, "Exact debit");
        small.toggleStationStatus("Bravo", false);
        for (RouteEngine.Criteria goal : RouteEngine.Criteria.values()) {
            check(!engine.findRoute(a, c, goal).isFound(), "Closed interchange");
            check(!engine.findRoute(b, b, goal).isFound(), "Closed origin");
        }
        System.out.println("PASS: " + pairs + " ordered pairs, route priorities, closures and card boundaries");
    }
}
