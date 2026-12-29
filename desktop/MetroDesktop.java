import java.nio.file.Path;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

/** Local-only WebView with no JavaScript-to-Java bridge. */
public class MetroDesktop extends Application {
    private final StackPane root=new StackPane();
    private final WebView view=new WebView();
    private boolean check;

    @Override public void start(Stage stage) {
        check=getParameters().getRaw().contains("--check");
        stage.setTitle("MetroMind · Bengaluru");
        stage.setScene(new Scene(root,1280,860));
        stage.setMinWidth(336);
        stage.setMinHeight(480);
        stage.show();
        view.setContextMenuEnabled(false);
        view.getEngine().getLoadWorker().stateProperty().addListener((obs,old,state)->{
            if (state==Worker.State.FAILED) failed(view.getEngine().getLoadWorker().getException());
            if (state!=Worker.State.SUCCEEDED) return;
            if (!"true".equals(view.getEngine().executeScript("document.body.dataset.ready"))) {
                failed(new IllegalStateException(String.valueOf(view.getEngine().executeScript("document.body.dataset.error"))));
                return;
            }
            root.getChildren().setAll(view);
            view.requestFocus();
            if (check) DesktopCheck.run(view);
        });
        if (check) {
            status("Could not prepare the map. Check that the project folder is writable.",true);
            DesktopCheck.capture(root,"startup-error");
        }
        var packaged = MetroDesktop.class.getResource("/MetroMind.html");
        if (packaged == null) load();
        else view.getEngine().load(packaged.toExternalForm());
    }

    private void status(String message,boolean retry) {
        Label label=new Label(message);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: white; -fx-font-family: 'Segoe UI'; -fx-font-size: 18px;");
        Label brand=new Label("MetroMind   /   BLR");
        brand.setStyle("-fx-text-fill: #ffca48; -fx-font-size: 22px; -fx-font-weight: bold;");
        VBox box=new VBox(16,brand,label);
        box.setStyle("-fx-alignment: center; -fx-background-color: #073f35; -fx-padding: 24;");
        if (retry) {
            Button button=new Button("Retry");
            button.setStyle("-fx-background-color: #ffca48; -fx-text-fill: #122e28; -fx-padding: 12 24;");
            button.setOnAction(e->load());
            box.getChildren().add(button);
        }
        root.getChildren().setAll(box);
    }

    private void failed(Throwable error) {
        error.printStackTrace();
        if (check) System.exit(1);
        status("Could not prepare the map. Check that the project folder is writable.",true);
    }

    private void load() {
        status("Preparing Bengaluru routes…",false);
        if(check) DesktopCheck.capture(root,"startup-loading");
        Task<Path> task=new Task<>() {
            @Override protected Path call() throws Exception { return new PlannerBundle().build(); }
        };
        task.setOnFailed(e->failed(task.getException()));
        task.setOnSucceeded(e->view.getEngine().load(task.getValue().toUri().toString()));
        Thread worker=new Thread(task,"route-bundle");
        worker.setDaemon(true);
        worker.start();
    }
    public static void main(String[] args) { launch(args); }
}
