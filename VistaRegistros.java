package cine.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** JTable como vista directa de nodos propios; no almacena ni ordena registros. */
final class VistaRegistros<T> extends JPanel {
    interface Fuente<T> { int size(); T get(int i); }
    interface Celda<T> { String valor(T dato,int columna); }
    interface Clave<T> { String valor(T dato); }
    interface Seleccion<T> { void elegir(T dato); }
    private final Fuente<T> fuente;
    private final Celda<T> celda;
    private final Clave<T> clave;
    private final String[] columnas;
    private final boolean circular;
    private final JTable tabla;
    private final ModeloTabla modelo=new ModeloTabla();
    private final Cadena cadena=new Cadena();
    private final JLabel contador=new JLabel();
    private boolean refrescando;
    private String etiquetaInicio="Cabeza", descripcion="último nodo → primero";

    VistaRegistros(Fuente<T> fuente,String[] columnas,Celda<T> celda,Clave<T> clave,boolean circular) {
        super(new BorderLayout(0,8)); this.fuente=fuente;this.columnas=columnas;this.celda=celda;this.clave=clave;this.circular=circular;
        setOpaque(false);
        tabla=new JTable(modelo); tabla.setName("tabla-"+columnas[0]); tabla.setRowHeight(31);
        tabla.setFont(TemaAzul.NORMAL);tabla.setForeground(TemaAzul.TEXTO);tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(TemaAzul.SUAVE);tabla.setSelectionForeground(TemaAzul.TEXTO);
        tabla.setShowVerticalLines(false);tabla.setGridColor(TemaAzul.BORDE);tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(TemaAzul.NEGRITA);tabla.getTableHeader().setBackground(TemaAzul.SUAVE);
        tabla.getTableHeader().setForeground(TemaAzul.TEXTO);tabla.getTableHeader().setPreferredSize(new Dimension(100,32));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class,new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int col) {
                super.getTableCellRendererComponent(t,v,s,f,r,col);
                setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                if(!s)setBackground(r%2==0?Color.WHITE:new Color(248,250,253));
                setToolTipText(String.valueOf(v));return this;
            }
        });
        JScrollPane datos=new JScrollPane(tabla);datos.setBorder(TemaAzul.borde());datos.getViewport().setBackground(Color.WHITE);
        datos.setPreferredSize(new Dimension(500,150)); add(datos,BorderLayout.CENTER);
        JPanel inferior=new JPanel(new BorderLayout(0,4));inferior.setOpaque(false);
        JScrollPane dibujo=new JScrollPane(cadena,JScrollPane.VERTICAL_SCROLLBAR_NEVER,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        dibujo.setBorder(TemaAzul.borde());dibujo.setPreferredSize(new Dimension(300,125));
        inferior.add(dibujo,BorderLayout.CENTER);contador.setFont(TemaAzul.NORMAL);contador.setForeground(TemaAzul.TEXTO);inferior.add(contador,BorderLayout.SOUTH);
        add(inferior,BorderLayout.SOUTH);setMinimumSize(new Dimension(200,180));
    }
    void alSeleccionar(Seleccion<T> accion) {
        tabla.getSelectionModel().addListSelectionListener(e->{
            int i=tabla.getSelectedRow();if(!refrescando&&!e.getValueIsAdjusting()&&i>=0&&i<fuente.size())accion.elegir(fuente.get(i));
        });
    }
    void etiquetas(String inicio,String detalle) { etiquetaInicio=inicio;descripcion=detalle; }
    void actualizar() {
        refrescando=true;int seleccion=tabla.getSelectedRow();modelo.fireTableDataChanged();
        if(seleccion>=0&&seleccion<fuente.size())tabla.setRowSelectionInterval(seleccion,seleccion);
        refrescando=false;contador.setText(fuente.size()+" registros · "+descripcion);
        cadena.setPreferredSize(new Dimension(Math.max(300,fuente.size()*210+40),100));cadena.revalidate();cadena.repaint();
    }
    private final class ModeloTabla extends AbstractTableModel {
        @Override public int getRowCount() { return fuente.size(); }
        @Override public int getColumnCount() { return columnas.length; }
        @Override public String getColumnName(int i) { return columnas[i]; }
        @Override public Object getValueAt(int fila,int col) { return celda.valor(fuente.get(fila),col); }
        @Override public boolean isCellEditable(int fila,int col) { return false; }
    }
    private final class Cadena extends JPanel {
        Cadena() { setBackground(Color.WHITE); }
        @Override protected void paintComponent(Graphics original) {
            super.paintComponent(original);Graphics2D g=(Graphics2D)original.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(TemaAzul.NEGRITA);g.setColor(TemaAzul.AZUL);
            int n=fuente.size();if(n==0){g.drawString("Sin registros · estructura vacía",20,45);g.dispose();return;}
            g.setStroke(new BasicStroke(1.6f));
            for(int i=0;i<n;i++) {
                int x=20+i*210;g.setColor(TemaAzul.SUAVE);g.fillRect(x,25,180,34);g.setColor(TemaAzul.AZUL);g.drawRect(x,25,180,34);
                String texto=clave.valor(fuente.get(i));
                while(texto.length()>1&&g.getFontMetrics().stringWidth(texto)>164)texto=texto.substring(0,texto.length()-2)+"…";
                g.drawString(texto,x+90-g.getFontMetrics().stringWidth(texto)/2,47);
                if(i<n-1){g.drawLine(x+180,42,x+204,42);g.drawLine(x+198,37,x+204,42);g.drawLine(x+198,47,x+204,42);}
            }
            if(circular) {
                int fin=110+(n-1)*210;g.drawLine(fin,60,fin,82);g.drawLine(fin,82,110,82);g.drawLine(110,82,110,61);
                g.drawLine(105,67,110,61);g.drawLine(115,67,110,61);
            }
            g.setFont(TemaAzul.NORMAL);g.drawString(etiquetaInicio,20,17);g.dispose();
        }
    }
}
