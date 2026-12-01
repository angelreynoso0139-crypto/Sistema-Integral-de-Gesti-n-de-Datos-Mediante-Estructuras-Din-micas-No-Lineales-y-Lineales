package cine.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

/** Estilo compartido, sin dependencias externas ni cambios en el modelo. */
final class TemaAzul {
    static final Color AZUL=new Color(32,105,180), TEXTO=new Color(27,46,70);
    static final Color FONDO=new Color(243,245,248), BORDE=new Color(203,212,222);
    static final Color SUAVE=new Color(231,240,251);
    static final Font NORMAL=new Font("SansSerif",Font.PLAIN,13);
    static final Font NEGRITA=new Font("SansSerif",Font.BOLD,13);
    private TemaAzul() { }
    static Border borde() { return BorderFactory.createLineBorder(BORDE); }
    static Border seccion(String titulo) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(borde(),titulo,0,0,new Font("SansSerif",Font.BOLD,15),TEXTO),
            BorderFactory.createEmptyBorder(6,8,8,8));
    }
    static void aplicar(Component c) {
        c.setFont(NORMAL); c.setForeground(TEXTO);
        if(c instanceof JLabel && ((JLabel)c).getLabelFor()!=null) {
            Dimension d=c.getPreferredSize();c.setPreferredSize(new Dimension(d.width+12,Math.max(24,d.height)));
        }
        if(c instanceof JPanel) c.setBackground(FONDO);
        if(c instanceof JTextField) {
            JTextField t=(JTextField)c; t.setBackground(Color.WHITE);
            t.setBorder(BorderFactory.createCompoundBorder(borde(),BorderFactory.createEmptyBorder(5,8,5,8)));
        }
        if(c instanceof JTextArea) { c.setBackground(Color.WHITE); }
        if(c instanceof JComboBox) { c.setBackground(Color.WHITE); ((JComponent)c).setPreferredSize(new Dimension(180,30)); }
        if(c instanceof JCheckBox) c.setBackground(FONDO);
        if(c instanceof JButton) {
            JButton b=(JButton)c;
            b.setUI(new BasicButtonUI()); b.setFont(NEGRITA); b.setOpaque(true);
            boolean principal=Boolean.TRUE.equals(b.getClientProperty("principal"));
            b.setBackground(principal?AZUL:Color.WHITE); b.setForeground(principal?Color.WHITE:TEXTO);
            b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(principal?AZUL:BORDE),BorderFactory.createEmptyBorder(7,12,7,12)));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        if(c instanceof JSplitPane) { ((JSplitPane)c).setBorder(null); ((JSplitPane)c).setDividerSize(7); }
        if(c instanceof JScrollPane) ((JScrollPane)c).getViewport().setBackground(Color.WHITE);
        // Los lienzos y vistas configuran sus componentes internos por separado.
        if(c instanceof Container && !(c instanceof VistaRegistros) && !(c instanceof JComboBox))
            for(Component hijo:((Container)c).getComponents()) aplicar(hijo);
        if(c instanceof LienzoEstructura) c.setBackground(Color.WHITE);
    }
    static void pestanas(JTabbedPane tabs) {
        tabs.setFont(new Font("SansSerif",Font.BOLD,14));
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected int calculateTabHeight(int placement,int index,int height) { return 40; }
            @Override protected Insets getTabInsets(int placement,int index) { return new Insets(8,18,8,18); }
            @Override protected void paintTabBackground(Graphics g,int placement,int index,int x,int y,int w,int h,boolean selected) {
                g.setColor(selected?AZUL:Color.WHITE); g.fillRect(x,y,w,h);
            }
            @Override protected void paintTabBorder(Graphics g,int p,int i,int x,int y,int w,int h,boolean selected) {
                g.setColor(BORDE); g.drawRect(x,y,w-1,h-1);
            }
            @Override protected void paintFocusIndicator(Graphics g,int p,Rectangle[] rects,int i,Rectangle icon,Rectangle text,boolean selected) { }
        });
        tabs.addChangeListener(e->colorearPestanas(tabs)); colorearPestanas(tabs);
    }
    private static void colorearPestanas(JTabbedPane t) {
        for(int i=0;i<t.getTabCount();i++)t.setForegroundAt(i,i==t.getSelectedIndex()?Color.WHITE:TEXTO);
    }
}
