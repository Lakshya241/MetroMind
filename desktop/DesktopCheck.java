import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Run on a graphical desktop with desktop.bat --check. */
public class DesktopCheck extends Application {
    private MetroDesktop app;
    private void click(String title) {
        Button target = app.root.lookupAll(".button").stream().filter(Button.class::isInstance)
                .map(Button.class::cast).filter(b->b.getText().startsWith(title) && !b.isDisabled())
                .findFirst().orElseThrow(()->new AssertionError(title));
        target.fire();
    }
    private void snapshot(String name) throws Exception {
        var image = app.root.snapshot(null,null);
        int w = (int)image.getWidth(), h = (int)image.getHeight();
        BufferedImage png = new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        for (int y=0;y<h;y++) for(int x=0;x<w;x++) png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        ImageIO.write(png,"png",new File("bin/"+name+".png"));
    }
    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }
    @Override public void start(Stage stage) {
        app = new MetroDesktop();
        app.start(stage);
        Platform.runLater(()->{
            try {
                check(app.options.getChildren().size()==2);
                snapshot("planner");
                app.pay.fire();
                click("Pay ");
                check(app.card.balance()==0 && app.root.getChildren().size()==2);
                click("+ ₹100");
                snapshot("wallet");
                click("Pay ");
                check(app.card.balance()==6400);
                app.timeline.jumpTo(Duration.seconds(4));
                app.play.fire();
                snapshot("playing");
                ((Button)app.options.getChildren().get(1)).fire();
                check(app.timeline==null && app.selected.getConnections().size()==10);
                app.hour.setValue(8);
                check(app.pay.getText().contains("40"));
                click("⇅");
                check(app.from.getName().equals("Indiranagar"));
                click("View stops");
                check(app.root.getChildren().size()==2);
                click("×");
                ((Button)app.root.lookup(".field")).fire();
                var search = (javafx.scene.control.TextField)app.root.lookup(".text-field");
                search.setText("majestic");
                click("Select station");
                check(app.from.getId().equals("PL06"));
                app.map.zoom(1.5);
                app.map.zoom(0);
                System.out.println("PASS: desktop routing, card refusal/debit, playback, changes, peak pricing and stops");
                Platform.exit();
            } catch(Throwable error) {
                error.printStackTrace();
                System.exit(1);
            }
        });
    }
}
