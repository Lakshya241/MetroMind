import java.util.*;
import javafx.animation.*;
import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class MetroDesktop extends Application {
    final MetroMindService service = new MetroMindService();
    final TravelCard card = new TravelCard();
    final StackPane root = new StackPane();
    final VBox options = new VBox(10);
    final ComboBox<Integer> hour = new ComboBox<>();
    final Label message = label("", "muted");
    final Label current = label("", "strong");
    final Label step = label("", "muted");
    final Label origin = label("", "strong"), destination = label("", "strong");
    final Button balance = button("", "wallet", () -> wallet(false));
    final Button pay = button("", "primary", () -> wallet(true));
    final Button play = button("", "play", this::togglePlay);
    final ProgressBar progress = new ProgressBar(0);
    final NetworkMap map = new NetworkMap(service.getGraph(), this::pick);
    Station from = service.getStation("Banashankari"), to = service.getStation("Indiranagar");
    RouteResult selected;
    Timeline timeline;

    static Label label(String text, String style) {
        Label l = new Label(text);
        l.getStyleClass().add(style);
        return l;
    }
    static Button button(String name, String style, Runnable run) {
        Button b = new Button(name);
        b.getStyleClass().add(style);
        b.setOnAction(e -> run.run());
        return b;
    }
    static Region gap() {
        Region space = new Region();
        HBox.setHgrow(space,Priority.ALWAYS);
        return space;
    }
    static HBox row(double spacing, Node... nodes) {
        HBox box = new HBox(spacing,nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
    static String money(long paise) {
        return String.format(Locale.ROOT,"₹%.2f",paise/100.0).replace(".00","");
    }
    static String name(Station station) {
        return switch(station.getId()) {
            case "PL06" -> "Majestic";
            case "GL13" -> "RV Road";
            default -> station.getName();
        };
    }
    static SVGPath icon(String path, String color) {
        SVGPath shape = new SVGPath();
        shape.setContent(path);
        shape.setFill(Color.web(color));
        return shape;
    }
    static StackPane logo() {
        StackPane logo = new StackPane(icon("M0 22 V1 H6 L13 12 L20 1 H26 V22 H20 V11 L13 21 L6 11 V22 Z","white"));
        logo.setMinSize(42,42);
        logo.setMaxSize(42,42);
        logo.getStyleClass().add("logo");
        return logo;
    }

    @Override public void start(Stage stage) {
        HBox header = row(12,logo(),label("MetroMind","brand"),label("BENGALURU","tag"),gap(),
                label("Demo network","muted"),balance);
        header.getStyleClass().add("header");
        balance.setGraphic(icon("M0 0 H20 V15 H0 Z M2 2 V4 H18 V2 Z M2 7 V13 H18 V7 Z","#5145cf"));
        BorderPane shell = new BorderPane();
        shell.setTop(header);
        shell.setLeft(planner());
        shell.setCenter(network());
        root.getChildren().add(shell);
        Scene scene = new Scene(root,1280,820);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode()==javafx.scene.input.KeyCode.ESCAPE) dismiss();
        });
        stage.setTitle("MetroMind  ·  Bengaluru");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.getIcons().add(logoImage());
        refresh();
        stage.show();
    }

    private javafx.scene.image.Image logoImage() {
        StackPane pane = logo();
        Scene scene = new Scene(pane,42,42);
        scene.getStylesheets().addAll(root.getScene().getStylesheets());
        pane.applyCss();
        pane.layout();
        return pane.snapshot(null,null);
    }

    private Node planner() {
        for (int i=0;i<24;i++) hour.getItems().add(i);
        hour.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Integer h) { return h==null ? "" : String.format("%02d:00",h); }
            public Integer fromString(String s) { return Integer.valueOf(s.substring(0,2)); }
        });
        hour.setValue(10);
        hour.setAccessibleText("Departure hour");
        hour.setOnAction(e -> refresh());
        Button swap = button("⇅","swap",()->{
            Station old=from; from=to; to=old; refresh();
        });
        swap.setTooltip(new Tooltip("Swap stations"));
        swap.setAccessibleText("Swap stations");
        VBox inputs = new VBox(6,stationField(true,origin),new Separator(),stationField(false,destination));
        HBox.setHgrow(inputs,Priority.ALWAYS);
        HBox pair = row(6,inputs,swap);
        pair.getStyleClass().add("pair");
        Button details = button("View stops  →","link",this::details);
        HBox titles = row(0,label("Route options","subtitle"),gap(),details);
        pay.setMaxWidth(Double.MAX_VALUE);
        message.setWrapText(true);
        VBox body = new VBox(14,label("Plan a journey","title"),pair,
                row(8,label("Departure hour","muted"),gap(),hour),titles,options,pay,message);
        body.setPadding(new Insets(24));
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(366);
        scroll.getStyleClass().add("sidebar");
        return scroll;
    }

    private Button stationField(boolean start,Label field) {
        Label mark = label(start ? "A" : "B",start ? "a" : "b");
        field.setMaxWidth(171);
        Button choose = button("","field",()->search(start));
        choose.setGraphic(row(10,mark,new VBox(1,label(start ? "FROM" : "TO","caption"),field)));
        choose.setMaxWidth(Double.MAX_VALUE);
        choose.setAccessibleText(start ? "Select origin" : "Select destination");
        return choose;
    }

    private Node network() {
        HBox legend = row(14);
        for (MetroLine line : MetroLine.values()) {
            String title = line.getDisplayName().split(" ")[0];
            legend.getChildren().add(row(5,new Circle(5,Color.web(NetworkMap.COLORS.get(line))),label(title,"legend")));
        }
        HBox top = row(10,label("Network map","subtitle"),gap(),legend);
        VBox tools = new VBox(4,button("+","tool",()->map.zoom(1.25)),
                button("−","tool",()->map.zoom(.8)),button("Fit","tool",()->map.zoom(0)));
        tools.setMaxSize(40,Region.USE_PREF_SIZE);
        StackPane.setAlignment(tools,Pos.TOP_RIGHT);
        StackPane holder = new StackPane(map,tools);
        VBox.setVgrow(holder,Priority.ALWAYS);
        progress.setMaxWidth(Double.MAX_VALUE);
        VBox readout = new VBox(8,row(12,current,gap(),step),progress);
        VBox.setVgrow(readout,Priority.NEVER);
        HBox.setHgrow(readout,Priority.ALWAYS);
        play.setAccessibleText("Play or pause journey");
        HBox control = row(15,play,readout,button("Restart","link",this::reset));
        control.getStyleClass().add("transport");
        VBox area = new VBox(12,top,holder,label("Select a station on the map   ·   Drag to pan   ·   Scroll to zoom","hint"),control);
        area.setPadding(new Insets(24,26,24,26));
        area.getStyleClass().add("network");
        return area;
    }

    private void refresh() {
        origin.setText(name(from));
        destination.setText(name(to));
        balance.setText("Travel card    " + money(card.balance()));
        options.getChildren().clear();
        Map<List<Connection>,List<String>> priorities = new LinkedHashMap<>();
        Map<List<Connection>,RouteResult> routes = new LinkedHashMap<>();
        String[] titles = {"Fewest stops","Shortest","Fastest","Fewest changes"};
        for (RouteEngine.Criteria goal : RouteEngine.Criteria.values()) {
            RouteResult r = service.getRouteEngine().findRoute(from,to,goal);
            if (!r.isFound() || r.getConnections().isEmpty()) continue;
            routes.putIfAbsent(r.getConnections(),r);
            priorities.computeIfAbsent(r.getConnections(),k->new ArrayList<>()).add(titles[goal.ordinal()]);
        }
        if (routes.isEmpty()) throw new IllegalStateException("No connected route in the demo network");
        routes.forEach((edges,r)-> {
            Button option = button("","option",()->select(r));
            option.setUserData(r);
            option.setMaxWidth(Double.MAX_VALUE);
            List<String> goals = priorities.get(edges);
            String headingText = goals.size()==4 ? "All four priorities" : String.join("  ·  ",goals);
            Label heading = label(headingText,"strong");
            heading.setTooltip(new Tooltip(String.join(", ",goals)));
            heading.setPrefWidth(216);
            heading.setWrapText(goals.size()==3);
            heading.setPrefHeight(goals.size()==3 ? 40 : 21);
            Label fare = label(money(TravelCard.quote(r,hour.getValue())),"price");
            fare.setMinWidth(Region.USE_PREF_SIZE);
            HBox lines = row(5);
            for (RouteSegment leg : r.getSegments()) {
                Rectangle stripe = new Rectangle(23,6,Color.web(NetworkMap.COLORS.get(leg.getLine())));
                stripe.setArcWidth(6); stripe.setArcHeight(6);
                lines.getChildren().add(stripe);
            }
            int changes = r.getInterchangeCount();
            String stats = String.format(Locale.ROOT,"%s min   ·   %d stops   ·   %d change%s",
                    String.valueOf(r.getTotalTimeMinutes()).replaceFirst("[.]0$",""),edges.size(),changes,changes==1?"":"s");
            VBox tile = new VBox(7,row(6,heading,gap(),fare),label(stats,"muted"),
                    row(5,lines,gap(),label(String.format(Locale.ROOT,"%.1f km",r.getTotalDistanceKm()),"legend")));
            tile.setPrefSize(268,goals.size()==3 ? 94 : 74);
            option.setPrefHeight(tile.getPrefHeight()+28);
            option.setGraphic(tile);
            option.setAccessibleText(heading.getText()+" "+stats+" "+fare.getText());
            options.getChildren().add(option);
        });
        select(routes.values().iterator().next());
    }

    private void select(RouteResult r) {
        selected = r;
        for (Node n : options.getChildren()) {
            n.getStyleClass().remove("chosen");
            if (n.getUserData()==r) n.getStyleClass().add("chosen");
        }
        long fare = TravelCard.quote(r,hour.getValue());
        pay.setText("Review ride    ·    " + money(fare));
        message.setText((fare == r.getConnections().size()*450L ? "10% off-peak discount applied" : "Peak fare   ·   ₹5 per stop") + "   ·   Simulation");
        map.show(r);
        reset();
    }

    private void reset() {
        if (timeline != null) timeline.stop();
        timeline = null;
        progress.setProgress(0);
        current.setText("Preview journey");
        step.setText(selected.getConnections().size()+" stops");
        map.animate(-1);
        playIcon(false);
    }
    private void playIcon(boolean playing) {
        play.setGraphic(icon(playing ? "M0 0H5V16H0Z M10 0H15V16H10Z" : "M2 0L16 9L2 18Z","white"));
    }
    private void togglePlay() {
        if (timeline != null && timeline.getStatus()==Animation.Status.RUNNING) {
            timeline.pause();
            playIcon(false);
            return;
        }
        if (timeline == null || timeline.getStatus()==Animation.Status.STOPPED) {
            reset();
            int count = selected.getConnections().size();
            javafx.beans.property.DoubleProperty value = new javafx.beans.property.SimpleDoubleProperty();
            value.addListener((obs,before,after)->{
                double position = after.doubleValue();
                int i = Math.min((int)position,count);
                map.animate(position);
                progress.setProgress(position/count);
                Station s = selected.getPath().get(i);
                current.setText((i==count ? "Arrived at " : selected.getInterchanges().contains(s) ? "Change at " : "") + name(s));
                step.setText(i+" / "+count);
            });
            timeline = new Timeline(new KeyFrame(Duration.seconds(count*1.15),new KeyValue(value,count)));
            timeline.setOnFinished(e->playIcon(false));
        }
        playIcon(true);
        timeline.play();
    }

    private void dismiss() {
        if (root.getChildren().size()>1) root.getChildren().remove(1);
        root.getChildren().get(0).setDisable(false);
    }
    private VBox dialog(String title) {
        dismiss();
        if (timeline!=null && timeline.getStatus()==Animation.Status.RUNNING) togglePlay();
        Button close = button("×","tool",this::dismiss);
        close.setAccessibleText("Close");
        VBox body = new VBox(15,row(10,label(title,"title"),gap(),close));
        body.setMaxSize(412,Region.USE_PREF_SIZE);
        body.getStyleClass().add("dialog");
        StackPane veil = new StackPane(body);
        veil.setStyle("-fx-background-color: rgba(22,29,62,.38);");
        veil.setOnMouseClicked(e->{if(e.getTarget()==veil) dismiss();});
        root.getChildren().get(0).setDisable(true);
        root.getChildren().add(veil);
        return body;
    }
    private void search(boolean start) {
        VBox body = dialog(start ? "Depart from" : "Travel to");
        TextField query = new TextField();
        query.setPromptText("Search stations");
        ListView<Station> list = new ListView<>();
        list.setPrefHeight(325);
        list.setPlaceholder(label("No matching stations","muted"));
        list.setCellFactory(v->new ListCell<>() {
            @Override protected void updateItem(Station s,boolean empty) {
                super.updateItem(s,empty);
                setText(empty ? null : s.getName());
            }
        });
        Runnable filter = () -> {
            String q = query.getText().trim().toLowerCase(Locale.ROOT);
            list.getItems().setAll(service.getAllStations().stream()
                    .filter(s->s!=(start?to:from) && s.getName().toLowerCase(Locale.ROOT).contains(q)).toList());
            list.getSelectionModel().selectFirst();
        };
        Runnable accept = () -> {
            Station s = list.getSelectionModel().getSelectedItem();
            if (s!=null) assign(s,start);
        };
        query.textProperty().addListener((o,a,b)->filter.run());
        query.setOnAction(e->accept.run());
        list.setOnKeyPressed(e->{if(e.getCode()==javafx.scene.input.KeyCode.ENTER) accept.run();});
        list.setOnMouseClicked(e->{if(e.getClickCount()==2) accept.run();});
        filter.run();
        body.getChildren().addAll(query,list,button("Select station","primary",accept));
        query.requestFocus();
    }
    private void assign(Station s,boolean start) {
        if (start) from=s; else to=s;
        dismiss();
        refresh();
    }
    private void pick(Station s) {
        VBox body = dialog("Station");
        Label title = label(s.getName(),"subtitle");
        title.setWrapText(true);
        Button a = button("Set as origin","primary",()->assign(s,true));
        Button b = button("Set as destination","primary",()->assign(s,false));
        a.setDisable(s==to); b.setDisable(s==from);
        body.getChildren().addAll(title,label(s.getLinesString(),"muted"),row(10,a,b));
    }
    private void details() {
        VBox body = dialog("Journey stops");
        VBox list = new VBox(10);
        for (RouteSegment leg : selected.getSegments()) {
            list.getChildren().add(row(9,new Circle(6,Color.web(NetworkMap.COLORS.get(leg.getLine()))),
                    label(leg.getLine().getDisplayName(),"strong")));
            for (Station s : leg.getStations()) list.getChildren().add(label("     "+name(s),"muted"));
        }
        ScrollPane scroll = new ScrollPane(list);
        scroll.setPrefHeight(370);
        scroll.setFitToWidth(true);
        body.getChildren().add(scroll);
    }

    private void wallet(boolean review) {
        VBox body = dialog(review ? "Review ride" : "Travel card");
        Label amount = label(money(card.balance()),"amount");
        VBox face = new VBox(8,row(8,logo(),label("MetroMind","white"),gap(),label("DEMO","white")),
                label("Available balance","white"),amount);
        face.getStyleClass().add("card");
        Label status = label("Simulated credit resets when you exit.","muted");
        status.setWrapText(true);
        HBox amounts = row(9);
        for (int value : new int[]{50,100,200}) amounts.getChildren().add(button("+ ₹"+value,"wallet",()->{
            card.topUp(value);
            amount.setText(money(card.balance()));
            balance.setText("Travel card    "+money(card.balance()));
            status.setText("Added ₹"+value+" in demo credit.");
        }));
        Pane pattern = new Pane();
        pattern.setMouseTransparent(true);
        for (int i=0;i<5;i++) {
            SVGPath wave = icon("M130 160 L210 80 Q220 70 230 70 H273 Q285 70 294 61 L358 -3","transparent");
            wave.setTranslateX(18*i);
            wave.setStroke(Color.web("#ffffff",.19));
            wave.setStrokeWidth(6);
            pattern.getChildren().add(wave);
        }
        pattern.setManaged(false);
        StackPane cardView = new StackPane(face,pattern);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(cardView.widthProperty());
        clip.heightProperty().bind(cardView.heightProperty());
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        cardView.setClip(clip);
        body.getChildren().addAll(cardView,amounts,status);
        if (!review) return;
        long fare = TravelCard.quote(selected,hour.getValue());
        Label trip = label(name(from)+"  →  "+name(to),"strong");
        trip.setWrapText(true);
        Button confirm = button("Pay "+money(fare)+" from card","primary",()->{
            if (!card.pay(selected,hour.getValue())) {
                status.setText("Insufficient credit. Add "+money(fare-card.balance())+" or more to ride.");
                return;
            }
            balance.setText("Travel card    "+money(card.balance()));
            dismiss();
            message.setText("Ride confirmed   ·   "+money(fare)+" paid   ·   "+money(card.balance())+" left");
            reset();
            togglePlay();
        });
        confirm.setMaxWidth(Double.MAX_VALUE);
        body.getChildren().addAll(new Separator(),trip,confirm);
        if (fare>card.balance()) status.setText("Add demo credit above to cover the "+money(fare)+" fare.");
    }
    public static void main(String[] args) { launch(args); }
}
