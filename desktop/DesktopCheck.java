import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.web.WebView;
import javafx.util.Duration;

/** Smoke test the same local page under JavaFX WebKit. */
final class DesktopCheck {
    static void capture(javafx.scene.Node node,String name) {
        var image=node.snapshot(null,null);
        int w=(int)image.getWidth(), h=(int)image.getHeight();
        BufferedImage png=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        try {
            ImageIO.write(png,"png",new File("bin/"+name+".png"));
        } catch(java.io.IOException error) {
            throw new IllegalStateException(error);
        }
    }

    static void run(WebView view) {
        PauseTransition delay=new PauseTransition(Duration.millis(700));
        delay.setOnFinished(event->{
            try {
                var engine=view.getEngine();
                capture(view,"javafx");
                String[] checks={
                    "document.querySelectorAll('.route').length===2 && trips.length===3969",
                    "$('pay').click(); $('confirm').click(); balance===0 && $('feedback').textContent.includes('refused')",
                    "document.querySelector('[data-add=\"100\"]').click(); $('confirm').click(); balance===6400",
                    "$('reset').click(); $('play').click(); frame>0",
                    "$('options').lastChild.click(); !frame && route.lines.length===10",
                    "$('hour').value='8'; $('hour').onchange(); fare(route)===5000",
                    "$('swap').click(); label(from)==='Indiranagar'",
                    "$('stops').click(); document.querySelectorAll('.stop').length===9",
                    "$('close').click(); $('from').click(); $('query').value='majestic'; $('query').oninput(); $('found').firstChild.click(); label(from)==='Majestic'",
                    "$('theme').click(); $('plus').click(); zoom>1"
                };
                for (String test:checks) if (!Boolean.TRUE.equals(engine.executeScript(test))) throw new AssertionError(test);
                System.out.println("PASS: "+checks.length+" JavaFX journey checks");
                Platform.exit();
            } catch(Throwable error) {
                error.printStackTrace();
                System.exit(1);
            }
        });
        delay.play();
    }
}
