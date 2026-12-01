package cine.gui;

import cine.estructuras.*;
import cine.modelo.Modelo;
import cine.modelo.Modelo.BoletoCine;
import java.awt.*;
import javax.swing.JPanel;

/** Visualización vectorial, sin colecciones auxiliares para almacenar el grafo. */
public final class LienzoEstructura extends JPanel {
    private ArbolBST<BoletoCine> arbol;
    private GrafoDirigido<String> grafo;
    public LienzoEstructura() { setBackground(Color.WHITE); setPreferredSize(new Dimension(850,350)); }
    public void mostrar(ArbolBST<BoletoCine> a) { arbol=a; grafo=null; repaint(); }
    public void mostrar(GrafoDirigido<String> g) {
        grafo=g; arbol=null;
        int lado=Math.max(850,g.size()*70); setPreferredSize(new Dimension(lado,Math.max(350,lado/2))); revalidate(); repaint();
    }
    @Override protected void paintComponent(Graphics original) {
        super.paintComponent(original); Graphics2D g=(Graphics2D)original.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,12));
        if(arbol!=null && arbol.raiz()!=null) dibujarArbol(g,arbol.raiz(),20,getWidth()-20,35);
        else if(grafo!=null && grafo.size()>0) dibujarGrafo(g);
        else { g.setColor(Color.GRAY); g.drawString("Sin nodos para el cliente seleccionado",25,30); }
        g.dispose();
    }
    private void nodo(Graphics2D g,String texto,int x,int y) {
        g.setColor(new Color(226,239,255)); g.fillRoundRect(x-58,y-15,116,30,12,12);
        g.setColor(new Color(30,65,105)); g.drawRoundRect(x-58,y-15,116,30,12,12);
        g.drawString(texto,x-g.getFontMetrics().stringWidth(texto)/2,y+4);
    }
    private void dibujarArbol(Graphics2D g,ArbolBST.Nodo<BoletoCine> n,int iz,int de,int y) {
        int x=(iz+de)/2;
        g.setColor(new Color(105,120,140));
        if(n.izquierda!=null) { g.drawLine(x,y,(iz+x)/2,y+65); dibujarArbol(g,n.izquierda,iz,x,y+65); }
        if(n.derecha!=null) { g.drawLine(x,y,(x+de)/2,y+65); dibujarArbol(g,n.derecha,x,de,y+65); }
        nodo(g,n.dato.folio10Digitos,x,y);
    }
    private int indice(GrafoDirigido.Vertice<String> buscado) {
        int i=0; for(GrafoDirigido.Vertice<String> v=grafo.primero();v!=null;v=v.siguiente,i++) if(v==buscado)return i; return 0;
    }
    private Point punto(int i) {
        double ang=2*Math.PI*i/grafo.size()-Math.PI/2;
        return new Point(getWidth()/2+(int)((getWidth()/2-95)*Math.cos(ang)),getHeight()/2+(int)((getHeight()/2-65)*Math.sin(ang)));
    }
    private void dibujarGrafo(Graphics2D g) {
        int i=0;
        for(GrafoDirigido.Vertice<String> v=grafo.primero();v!=null;v=v.siguiente,i++) {
            Point p=punto(i); int paralelo=0;
            for(GrafoDirigido.Arista<String> a=v.aristas;a!=null;a=a.siguiente) {
                Point q=punto(indice(a.destino)); double dx=q.x-p.x,dy=q.y-p.y,dist=Math.sqrt(dx*dx+dy*dy);
                if(dist<1)continue;
                double ux=dx/dist,uy=dy/dist;
                // Desplaza las líneas para distinguir aristas opuestas/paralelas.
                double offset=8+(paralelo++%4)*8;
                int x1=(int)(p.x+ux*55-uy*offset), y1=(int)(p.y+uy*22+ux*offset);
                int x2=(int)(q.x-ux*60-uy*offset), y2=(int)(q.y-uy*24+ux*offset);
                g.setColor(TemaAzul.AZUL); g.drawLine(x1,y1,x2,y2);
                g.drawLine(x2,y2,(int)(x2-ux*12-uy*6),(int)(y2-uy*12+ux*6));
                g.drawLine(x2,y2,(int)(x2-ux*12+uy*6),(int)(y2-uy*12-ux*6));
                g.drawString("$"+Modelo.dinero(a.peso),(x1+x2)/2,(y1+y2)/2-4);
            }
        }
        i=0; for(GrafoDirigido.Vertice<String> v=grafo.primero();v!=null;v=v.siguiente,i++) { Point p=punto(i); nodo(g,v.dato,p.x,p.y); }
    }
}
