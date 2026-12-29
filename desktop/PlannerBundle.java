import java.nio.file.*;
import java.util.*;

/** Compile the fixed network into one portable document. No server or Java bridge. */
final class PlannerBundle {
    private final MetroGraph graph = NetworkDataInitializer.buildDefaultNetwork();
    private final RouteEngine engine = new RouteEngine(graph);
    private final List<Station> stations = List.copyOf(graph.getAllStations());
    private final Map<String,String> points = new HashMap<>();

    PlannerBundle() {
        // Map coordinates in diagram units. Shared stations use their original line ID.
        place("PL", 54,365, 84,335, 114,305, 144,275, 188,275, 232,275, 320,275,
              412,275, 483,275, 532,275, 579,275, 626,275, 676,275, 726,275, 776,275, 826,275);
        place("GL", 92,39, 119,66, 146,93, 173,120, 201,148, 232,179, 232,227,
              232,304, 232,333, 232,362, 232,391, 232,420, 232,449, 202,479, 173,508, 133,508, 93,508);
        place("YL", 322,449, 412,449, 472,449, 532,449, 559,476, 586,503, 632,503,
              678,503, 724,503, 770,503, 816,503);
        place("PK", 331,530, 358,503, 385,476, 412,405, 412,362, 412,319, 412,233,
              412,191, 412,149, 441,120);
        place("BL", 556,425, 580,401, 604,377, 626,355, 626,315, 553,202, 318,120,
              349,89, 380,58, 411,27);
    }

    private void place(String prefix, int... coords) {
        int first = prefix.equals("YL") || prefix.equals("BL") ? 2 : 1;
        for (int i=0;i<coords.length;i+=2) {
            int id = first+i/2;
            if (prefix.equals("BL") && id>=7) id++;
            points.put(prefix+(id<10?"0":"")+id, coords[i]+","+coords[i+1]);
        }
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\","\\\\").replace("\"","\\\"").replace("<","\\u003c") + "\"";
    }

    private String network() {
        StringJoiner names = new StringJoiner(",", "[", "]");
        StringJoiner edges = new StringJoiner(",", "[", "]");
        for (Station s:stations) {
            String point = Objects.requireNonNull(points.get(s.getId()),s.getId());
            names.add("["+quote(s.getId())+","+quote(s.getName())+","+point+"]");
            for (Connection e:graph.getConnections(s)) {
                int a=stations.indexOf(s), b=stations.indexOf(e.getTo());
                if (a<b) edges.add("["+a+","+b+","+e.getLine().ordinal()+"]");
            }
        }
        return "const stations="+names+", tracks="+edges+";";
    }

    private String options(Station a, Station b) {
        Map<List<Connection>,RouteResult> routes = new LinkedHashMap<>();
        Map<List<Connection>,List<Integer>> goals = new HashMap<>();
        for (RouteEngine.Criteria goal:RouteEngine.Criteria.values()) {
            RouteResult r=engine.findRoute(a,b,goal);
            if (!r.isFound()) continue;
            List<Connection> edges=r.getConnections();
            routes.putIfAbsent(edges,r);
            goals.computeIfAbsent(edges,k->new ArrayList<>()).add(goal.ordinal());
        }
        StringJoiner options=new StringJoiner(",", "[", "]");
        routes.forEach((edges,r)->{
            var path=r.getPath().stream().map(stations::indexOf).toList();
            var lines=edges.stream().map(e->e.getLine().ordinal()).toList();
            options.add(String.format(Locale.ROOT,
                "{goals:%s,path:%s,lines:%s,km:%.1f,min:%.1f,peak:%d,off:%d}",
                goals.get(edges),path,lines,r.getTotalDistanceKm(),r.getTotalTimeMinutes(),
                TravelCard.quote(r,8),TravelCard.quote(r,10)));
        });
        return options.toString();
    }

    private static String fonts(Path folder) throws Exception {
        StringBuilder css=new StringBuilder();
        try (var entries=Files.list(folder)) {
            for(Path file:entries.sorted().toList()) {
                String name=file.getFileName().toString();
                if (name.endsWith("-LICENSE.txt")) {
                    css.append("/* ").append(Files.readString(file)).append(" */\n");
                } else if (name.endsWith(".woff2")) {
                    String[] parts=name.split("-latin-");
                    css.append("@font-face{font-family:'").append(parts[0])
                       .append("';font-weight:").append(parts[1],0,3)
                       .append(";src:url(data:font/woff2;base64,")
                       .append(Base64.getEncoder().encodeToString(Files.readAllBytes(file)))
                       .append(") format('woff2');font-display:swap}\n");
                }
            }
        }
        return css.toString();
    }

    Path build() throws Exception {
        Path source=Path.of("desktop");
        StringJoiner pairs=new StringJoiner(",\n","const trips=[","];");
        for (Station a:stations) for (Station b:stations)
            pairs.add(a==b ? "[]" : options(a,b));
        String page=Files.readString(source.resolve("index.html"))
            .replace("/*STYLE*/", fonts(source.resolve("fonts"))+Files.readString(source.resolve("style.css")))
            .replace("/*DATA*/", network()+pairs)
            .replace("/*APP*/", Files.readString(source.resolve("planner.js")));
        Files.createDirectories(Path.of("bin"));
        return Files.writeString(Path.of("bin","MetroMind.html"),page).toAbsolutePath();
    }

    public static void main(String[] args) throws Exception {
        System.out.println(new PlannerBundle().build());
    }
}

