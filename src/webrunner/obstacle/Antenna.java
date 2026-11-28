package webrunner.obstacle;

import java.awt.Color;
import java.awt.Graphics2D;

public class Antenna extends Obstacle {

    private static final Color METAL_COLOR = new Color(170, 185, 205);
    private static final Color LINE_COLOR = new Color(200, 200, 200);
    private static final Color[] CLOTH_COLORS = {
        new Color(230, 90, 90), new Color(90, 170, 230),
        new Color(240, 220, 110), new Color(120, 200, 130)
    };

    public Antenna(int x, int roofY) {
        super(x, roofY - 82, 110, 50);
    }

    @Override
    public void draw(Graphics2D g) {
        int x = getX();
        int lineY = getY();
        int roof = lineY + 82;

        g.setColor(METAL_COLOR);
        g.fillRect(x, lineY - 14, 4, roof - lineY + 14);
        g.fillRect(x + 106, lineY - 14, 4, roof - lineY + 14);
        g.fillRect(x - 8, lineY - 12, 20, 3);
        g.fillRect(x - 5, lineY - 5, 14, 3);
        g.fillRect(x + 98, lineY - 12, 20, 3);
        g.fillRect(x + 101, lineY - 5, 14, 3);

        g.setColor(LINE_COLOR);
        g.drawLine(x + 4, lineY, x + 106, lineY);

        for (int i = 0; i < 4; i++) {
            int clothX = x + 10 + i * 24;
            g.setColor(CLOTH_COLORS[i]);
            if (i % 2 == 0) {
                g.fillRect(clothX - 4, lineY, 26, 10);
                g.fillRect(clothX, lineY, 18, 48);
            } else {
                g.fillRect(clothX, lineY, 18, 38);
            }
            g.setColor(Color.DARK_GRAY);
            g.fillRect(clothX + 7, lineY - 2, 4, 5);
        }
    }
}
