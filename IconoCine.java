package cine.gui;

import java.awt.*;
import javax.swing.Icon;

/** Emblema vectorial del encabezado; conserva nitidez al escalar la ventana. */
final class IconoCine implements Icon {
    @Override public int getIconWidth() { return 46; }
    @Override public int getIconHeight() { return 46; }
    @Override public void paintIcon(Component c,Graphics original,int x,int y) {
        Graphics2D g=(Graphics2D)original.create();g.translate(x,y);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(TemaAzul.AZUL);g.fillRoundRect(1,1,44,44,12,12);
        g.setColor(Color.WHITE);g.setStroke(new BasicStroke(1.7f));
        g.drawRoundRect(9,12,28,23,3,3);
        g.drawLine(9,18,37,18);g.drawLine(9,29,37,29);
        for(int i=13;i<=33;i+=7){g.drawLine(i,12,i,18);g.drawLine(i,29,i,35);}
        g.fillPolygon(new int[]{20,20,28},new int[]{20,27,24},3);
        g.dispose();
    }
}
