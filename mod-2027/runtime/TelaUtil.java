package brasil2027;
import java.awt.*;

public final class TelaUtil {
    public static Rectangle getUsableBounds(GraphicsDevice monitor){
        GraphicsConfiguration tela=monitor.getDefaultConfiguration();
        Rectangle area=tela.getBounds();
        Insets margem=Toolkit.getDefaultToolkit().getScreenInsets(tela);
        return new Rectangle(area.x+margem.left,area.y+margem.top,
                area.width-margem.left-margem.right,area.height-margem.top-margem.bottom);
    }
}
