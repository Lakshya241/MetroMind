import java.util.*;
import java.util.function.Consumer;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.canvas.*;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.*;

final class NetworkMap extends Region {
    static final Map<MetroLine,String> COLORS = Map.of(
        MetroLine.PURPLE,"#8152e5", MetroLine.GREEN,"#009c75", MetroLine.PINK,"#ea4788",
        MetroLine.BLUE,"#2186ea", MetroLine.YELLOW,"#e99b04");
    private final Map<String,Point2D> points = new LinkedHashMap<>();
    private final List<Connection> tracks = new ArrayList<>();
    private final List<Station> stations;
    private final Canvas canvas = new Canvas();
    private final GraphicsContext g = canvas.getGraphicsContext2D();
    private RouteResult route;
    private double zoom = 1, panX, panY, startX, startY, scale, ox, oy, progress = -1;
    private boolean moved;
    private final Tooltip tip = new Tooltip();
    private final List<Rectangle2D> occupied = new ArrayList<>();

    NetworkMap(MetroGraph graph, Consumer<Station> pick) {
        // Logical coordinates, grouped by the station identifiers in NetworkDataInitializer.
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
        stations = List.copyOf(graph.getAllStations());
        for (Station s : stations) {
            Objects.requireNonNull(point(s), s.getId());
            for (Connection edge : graph.getConnections(s))
                if (s.getId().compareTo(edge.getTo().getId()) < 0) tracks.add(edge);
        }
        getChildren().add(canvas);
        setMinSize(0,0);
        Tooltip.install(canvas, tip);
        tip.setShowDelay(javafx.util.Duration.millis(160));
        canvas.setOnMouseMoved(e -> {
            Station s = hit(e.getX(), e.getY());
            canvas.setCursor(s == null ? Cursor.OPEN_HAND : Cursor.HAND);
            tip.setText(s == null ? "" : s.getName() + "  ·  " + s.getLinesString());
        });
        canvas.setOnMousePressed(e -> {
            startX = e.getX() - panX;
            startY = e.getY() - panY;
            moved = false;
        });
        canvas.setOnMouseDragged(e -> {
            moved = true;
            panX = e.getX() - startX;
            panY = e.getY() - startY;
            draw();
        });
        canvas.setOnMouseClicked(e -> {
            Station s = hit(e.getX(), e.getY());
            if (!moved && s != null) pick.accept(s);
        });
        canvas.setOnScroll(e -> zoom(e.getDeltaY() > 0 ? 1.18 : 1/1.18, e.getX(), e.getY()));
    }

    private void place(String prefix, int... coords) {
        int first = prefix.equals("YL") || prefix.equals("BL") ? 2 : 1;
        for (int i=0; i<coords.length; i+=2) {
            int id = first + i/2;
            if (prefix.equals("BL") && id >= 7) id++;
            points.put(prefix + (id<10 ? "0" : "") + id, new Point2D(coords[i], coords[i+1]));
        }
    }

    private Point2D point(Station s) { return points.get(s.getId()); }

    private Station hit(double x, double y) {
        for (Station s : stations)
            if (point(s).distance((x-ox)/scale, (y-oy)/scale) <= Math.max(9, 11/scale)) return s;
        return null;
    }

    void zoom(double factor) { zoom(factor,getWidth()/2,getHeight()/2); }
    private void zoom(double factor,double x,double y) {
        double next = Math.max(1,Math.min(4, zoom*factor));
        panX = (x-getWidth()/2)*(1-next/zoom) + panX*next/zoom;
        panY = (y-getHeight()/2)*(1-next/zoom) + panY*next/zoom;
        zoom = next;
        if (zoom == 1) panX = panY = 0;
        draw();
    }

    void show(RouteResult r) { route = r; progress = -1; zoom(0); }
    void animate(double value) { progress = value; draw(); }

    @Override protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        draw();
    }

    private void track(Connection edge, double width, Color color) {
        Point2D a = point(edge.getFrom()), b = point(edge.getTo());
        g.setStroke(color);
        g.setLineWidth(width);
        g.strokeLine(a.getX(),a.getY(),b.getX(),b.getY());
    }

    private void dot(Point2D p, double radius, Color color) {
        g.setFill(color);
        g.fillOval(p.getX()-radius,p.getY()-radius,2*radius,2*radius);
    }

    private void draw() {
        if (getWidth() < 1 || getHeight() < 1) return;
        g.setTransform(1,0,0,1,0,0);
        g.clearRect(0,0,getWidth(),getHeight());
        scale = zoom*Math.min(getWidth()/890, getHeight()/565);
        ox = getWidth()/2 - scale*445 + panX;
        oy = getHeight()/2 - scale*282 + panY;
        g.translate(ox,oy);
        g.scale(scale,scale);
        g.setLineCap(StrokeLineCap.ROUND);
        for (Connection e : tracks) track(e,5,Color.web(COLORS.get(e.getLine()),route == null ? 1 : .42));
        if (route != null) {
            for (Connection e : route.getConnections()) track(e,13,Color.WHITE);
            for (Connection e : route.getConnections()) track(e,8,Color.web(COLORS.get(e.getLine())));
        }
        for (Station s : stations) {
            boolean active = route == null || route.getPath().contains(s);
            boolean hub = s.isInterchange();
            Color rim = hub ? Color.web("#23304b") : Color.web(COLORS.get(s.getLines().iterator().next()),active ? 1 : .65);
            dot(point(s),hub ? 8 : active ? 5.5 : 4.5,rim);
            dot(point(s),hub ? 5 : 2.8,Color.WHITE);
        }
        occupied.clear();
        if (route != null) {
            label(route.getOrigin());
            label(route.getDestination());
        }
        for (Station s : stations)
            if (s.isInterchange() && !endpoint(s)) label(s);
        for (Station s : stations)
            if (!s.isInterchange() && !endpoint(s)) label(s);
        if (route == null) return;
        pin(route.getOrigin(),"A");
        pin(route.getDestination(),"B");
        if (progress >= 0) {
            int i = Math.min((int)progress,route.getConnections().size()-1);
            Point2D a = point(route.getPath().get(i)), b = point(route.getPath().get(i+1));
            Point2D p = a.add(b.subtract(a).multiply(progress-i));
            dot(p,18,Color.web("#5042df",.20));
            dot(p,11,Color.WHITE);
            dot(p,8,Color.web("#201d56"));
        }
    }

    private void pin(Station s,String letter) {
        Point2D p = point(s);
        dot(p,16,Color.WHITE);
        dot(p,13,Color.web("#232444"));
        g.setFont(Font.font("Segoe UI",FontWeight.BOLD,14));
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.WHITE);
        g.fillText(letter,p.getX(),p.getY()+5);
    }

    private boolean endpoint(Station s) {
        return route != null && (route.getOrigin()==s || route.getDestination()==s);
    }

    private void label(Station s) {
        boolean endpoint = endpoint(s);
        String id = s.getId();
        boolean major = s.isInterchange() || endpoint;
        if (!major && zoom < 1.8 && !Set.of("GL01","GL17","PL01","PL16","BL12","YL11","PK01","BL09",
            "GL06","GL10","GL12","PL09","PL03","BL05","YL09","PK05","GL14","BL08","PK08").contains(id)) return;
        Point2D p = point(s);
        String name = switch(id) {
            case "PL06" -> "Majestic";
            case "GL13" -> "RV Road";
            case "YL03" -> "Jayadeva";
            case "PL16" -> "Whitefield";
            case "GL01" -> "Madavara";
            case "BL12" -> "KIAL Airport";
            case "PK08" -> "Cantonment";
            default -> s.getName().split(" \\(")[0];
        };
        double x = p.getX(), y = p.getY();
        double offset = endpoint ? 22 : 14;
        TextAlignment align = TextAlignment.CENTER;
        if (id.startsWith("GL") && !id.equals("GL17") || id.equals("PL06") || id.equals("PK01")) {
            align = TextAlignment.RIGHT; x -= offset; y += id.equals("PL06") ? -15 : 5;
        } else if (id.startsWith("PK") || id.startsWith("BL") && !id.equals("BL09")) {
            align = TextAlignment.LEFT; x += offset; y += id.equals("PK10") ? -11 : 5;
        } else {
            boolean below = Set.of("PL01","PL09","PL12","YL11","GL17","BL09").contains(id);
            y += below ? offset+6 : -offset;
            if (id.equals("PL08") || id.equals("YL03")) { x -= 15; align = TextAlignment.RIGHT; }
            if (id.equals("PL12")) { x += 12; align = TextAlignment.LEFT; }
            if (id.equals("PL03")) { x -= 10; align = TextAlignment.RIGHT; }
            if (id.equals("YL05")) { x -= 10; align = TextAlignment.RIGHT; y += 38; }
        }
        g.setTextAlign(align);
        g.setFont(Font.font("Segoe UI",major ? FontWeight.BOLD : FontWeight.SEMI_BOLD,
                (major ? 14 : 13)/Math.sqrt(zoom)));
        double width = name.length()*g.getFont().getSize()*.56;
        double left = align==TextAlignment.RIGHT ? x-width : align==TextAlignment.CENTER ? x-width/2 : x;
        Rectangle2D box = new Rectangle2D(left-2,y-14,width+4,20);
        if (occupied.stream().anyMatch(box::intersects)) return;
        occupied.add(box);
        g.setStroke(Color.web("#f6f8fc"));
        g.setLineWidth(4/zoom);
        g.strokeText(name,x,y);
        g.setFill(Color.web(major ? "#192447" : "#52617b"));
        g.fillText(name,x,y);
    }
}
