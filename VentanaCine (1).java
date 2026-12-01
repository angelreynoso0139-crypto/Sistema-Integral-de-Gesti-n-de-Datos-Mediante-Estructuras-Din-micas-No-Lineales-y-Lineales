package cine.gui;

import cine.estructuras.ListaCircular;
import cine.modelo.Modelo.*;
import cine.modelo.Modelo;
import cine.servicio.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDateTime;
import javax.swing.*;

/** JFrame con contenedores editables en Matisse; contenido dinámico fuera del bloque generado. */
public final class VentanaCine extends JFrame {
    private final Cine cine;
    private final File archivo;
    private VistaRegistros<EmpleadoCine> vistaEmpleados;
    private VistaRegistros<ClienteCine> vistaClientes;
    private VistaRegistros<BoletoCine> vistaBoletos;
    private VistaRegistros<String> vistaFila;
    private VistaRegistros<MovimientoCine> vistaMovimientos, vistaPila;
    private final JTextField eRfc=campo(), eNombre=campo(), eApellidos=campo(), eTel=campo(), eCorreo=campo(), ePuesto=campo(), eAsignacion=campo(), eSalario=campo();
    private final JTextField cCurp=campo(), cNombre=campo(), cApellidos=campo(), cTel=campo(), cCorreo=campo(), cMembresia=campo();
    private final JComboBox<String> cTipo=new JComboBox<String>(new String[]{"1 · Tercera edad / Discapacidad","2 · Socio Club / VIP","3 · Público general"});
    private final JComboBox<String> bCliente=new JComboBox<String>(), bEmpleado=new JComboBox<String>();
    private final JComboBox<String> bFolio=new JComboBox<String>(), bPelicula=new JComboBox<String>(), bHorario=new JComboBox<String>(), bSala=new JComboBox<String>(), bAsiento=new JComboBox<String>();
    private final JLabel bTarifa=new JLabel(), bCargo=new JLabel(), bTotal=new JLabel(), atencion=new JLabel("Seleccione un cliente o atienda el frente de la fila");
    private final Cartelera cartelera;
    private final JPanel panelPeliculas=new JPanel(new BorderLayout());
    private VistaRegistros<String> vistaPeliculas;
    private final JTextField pTitulo=campo();
    private final JLabel pImagen=new JLabel("Seleccione una película",SwingConstants.CENTER),bImagen=new JLabel("Sin imagen",SwingConstants.CENTER);
    private String peliculaSeleccionada;
    private static final String NUEVO="Nuevo boleto · folio automático";
    private BoletoCine boletoEdicion;
    private boolean ajustandoBoletos;
    private final JComboBox<String> bModalidad=new JComboBox<String>(new String[]{"Tradicional 2D","VIP / IMAX 3D"}), bTipoSala=new JComboBox<String>(new String[]{"VIP","IMAX"}), bEstado=new JComboBox<String>(new String[]{"ACTIVO","FINALIZADO","CANCELADO"});
    private final JCheckBox bLentes=new JCheckBox("Lentes incluidos");
    private final JComboBox<String> arbolCliente=new JComboBox<String>(), turnoCliente=new JComboBox<String>(), grafoCliente=new JComboBox<String>();
    private final JComboBox<String> mTipo=new JComboBox<String>(new String[]{"Compra / Abono","Consulta función / asiento","Reembolso / Cancelación","Transferencia / Cambio"}), mOrigen=new JComboBox<String>(), mDestino=new JComboBox<String>();
    private final JTextField mMonto=campo(), mId=campo(), mFiltro=campo();
    private final LienzoEstructura lienzoArbol=new LienzoEstructura(), lienzoGrafo=new LienzoEstructura();
    private int posicionEmpleado=-1, posicionCliente=-1, posicionBoleto=-1, posicionMovimiento=-1;
    private boolean actualizando;

    public VentanaCine(Cine cine,File archivo) throws java.io.IOException {
        this.cine=cine; this.archivo=archivo;
        String nombre=archivo.getName();int punto=nombre.lastIndexOf('.');String base=punto<0?nombre:nombre.substring(0,punto);
        this.cartelera=Cartelera.abrir(new File(archivo.getAbsoluteFile().getParentFile(),base.equals("cine")?"peliculas.txt":base+"-peliculas.txt"));
        crearVistas(); initComponents();
        construirEmpleados(); construirClientes(); construirBoletos(); construirTaquilla(); construirMovimientos(); combinarTaquilla();construirPeliculas();
        aplicarDiseno();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                try { ArchivoCine.guardar(cine,archivo); dispose(); }
                catch(Exception ex) { error("No se cerró la aplicación: "+ex.getMessage()+". Use Guardar para reintentar."); }
            }
        });
        eSalario.setText("0.00"); mMonto.setText("0.00");
        cTipo.setSelectedIndex(2); actualizarTipoMovimiento(); actualizar(); nuevoBoleto();
        setMinimumSize(new Dimension(1024,720)); setSize(1260,860); setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        encabezado = new javax.swing.JLabel();
        pestanas = new javax.swing.JTabbedPane();
        panelEmpleados = new javax.swing.JPanel();
        panelClientes = new javax.swing.JPanel();
        panelBoletos = new javax.swing.JPanel();
        panelTaquilla = new javax.swing.JPanel();
        panelMovimientos = new javax.swing.JPanel();
        estadoGeneral = new javax.swing.JLabel();
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Cine · Gestión y estructuras dinámicas");
        encabezado.setFont(new java.awt.Font("SansSerif", 1, 23));
        encabezado.setText("CINE · Gestión de cine");
        encabezado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        encabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 8, 14, 8));
        getContentPane().add(encabezado, java.awt.BorderLayout.NORTH);
        panelEmpleados.setLayout(new java.awt.BorderLayout());
        pestanas.addTab("1. Empleados", panelEmpleados);
        panelClientes.setLayout(new java.awt.BorderLayout());
        pestanas.addTab("2. Clientes", panelClientes);
        panelBoletos.setLayout(new java.awt.BorderLayout());
        pestanas.addTab("3. Boletos y BST", panelBoletos);
        panelTaquilla.setLayout(new java.awt.BorderLayout());
        pestanas.addTab("4. Taquilla", panelTaquilla);
        panelMovimientos.setLayout(new java.awt.BorderLayout());
        pestanas.addTab("5. Movimientos y grafo", panelMovimientos);
        getContentPane().add(pestanas, java.awt.BorderLayout.CENTER);
        estadoGeneral.setText(" Listo");
        estadoGeneral.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        getContentPane().add(estadoGeneral, java.awt.BorderLayout.SOUTH);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private static JTextField campo() { return new JTextField(14); }
    private static JTextArea visor() {
        JTextArea v=new JTextArea(); v.setEditable(false); v.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12)); v.setMargin(new Insets(8,8,8,8)); return v;
    }
    private JPanel formulario() { JPanel p=new JPanel(new GridBagLayout()); p.setBorder(BorderFactory.createEmptyBorder(6,8,6,8)); return p; }
    private void par(JPanel p,String etiqueta,JComponent campo) {
        int par=p.getComponentCount()/2;GridBagConstraints c=new GridBagConstraints();
        c.gridy=par/2;c.gridx=(par%2)*2;c.anchor=GridBagConstraints.WEST;c.insets=new Insets(3,8,3,8);
        JLabel l=new JLabel(etiqueta);l.setLabelFor(campo);p.add(l,c);
        c.gridx++;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;p.add(campo,c);
    }
    private JPanel acciones() { JPanel p=new JPanel(new GridLayout(0,4,8,6));p.setBorder(BorderFactory.createEmptyBorder(4,16,8,16));return p; }
    private JButton boton(String texto,Runnable accion) {
        JButton b=new JButton(texto);b.putClientProperty("principal",texto.equals("Insertar")||texto.startsWith("Registrar")||texto.equals("Encolar")||texto.equals("Guardar archivo"));
        b.addActionListener(e->ejecutar(texto,accion)); return b;
    }
    private void ejecutar(String nombre,Runnable accion) {
        try { accion.run(); cine.verificar(); actualizar(); estadoGeneral.setText(" "+nombre+" · correcto · "+resumen()); }
        catch(Exception e) { error(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage()); }
    }
    private void error(String texto) { JOptionPane.showMessageDialog(this,texto,"No se pudo completar",JOptionPane.WARNING_MESSAGE); }
    private void mostrar(String titulo,Object texto) {
        JTextArea a=visor(); a.setText(String.valueOf(texto)); a.setCaretPosition(0); JScrollPane scroll=new JScrollPane(a); scroll.setPreferredSize(new Dimension(820,330));
        JOptionPane.showMessageDialog(this,scroll,titulo,JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean confirmar(String texto) { return JOptionPane.showConfirmDialog(this,texto,"Confirmar operación",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION; }
    private String valor(JTextField c) { return c.getText().trim(); }
    private String seleccion(JComboBox<String> c) { Object o=c.getSelectedItem(); Cine.exigir(o!=null,"No hay registros disponibles para seleccionar"); return o.toString(); }
    private String id(JTextField c) { return Cine.clave(valor(c)); }
    private JPanel cabecera(JPanel form,JPanel acciones) { JPanel p=new JPanel(new BorderLayout());p.setBorder(TemaAzul.seccion("Datos y operaciones")); p.add(form,BorderLayout.CENTER); p.add(acciones,BorderLayout.SOUTH); return p; }
    private JComponent scroll(JComponent c,String titulo) {
        if(c instanceof VistaRegistros) { JPanel p=new JPanel(new BorderLayout());p.setBorder(TemaAzul.seccion(titulo));p.add(c);return p; }
        JScrollPane s=new JScrollPane(c); s.setBorder(TemaAzul.seccion(titulo)); return s;
    }
    private JPanel dividir(JComponent arriba,JComponent abajo,double peso) {
        JPanel p=new JPanel(new BorderLayout(0,10));
        arriba.setPreferredSize(new Dimension(800,320));abajo.setPreferredSize(new Dimension(800,380));
        p.add(arriba,BorderLayout.NORTH);p.add(abajo,BorderLayout.CENTER);p.setPreferredSize(new Dimension(800,710));return p;
    }

    private void construirEmpleados() {
        JPanel f=formulario(); par(f,"RFC (clave inmutable)",eRfc); par(f,"Nombre",eNombre); par(f,"Apellidos",eApellidos); par(f,"Teléfono",eTel); par(f,"Correo",eCorreo); par(f,"Puesto",ePuesto); par(f,"Sala / taquilla",eAsignacion); par(f,"Salario ($)",eSalario);
        JPanel a=acciones();
        a.add(boton("Insertar",()->guardarEmpleado(false))); a.add(boton("Buscar / cargar",()->cargar(cine.empleado(id(eRfc))))); a.add(boton("Modificar",()->guardarEmpleado(true)));
        a.add(boton("Eliminar",()->{if(confirmar("¿Eliminar empleado "+valor(eRfc)+"?"))cine.eliminarEmpleado(id(eRfc));}));
        a.add(boton("← Anterior",()->{if(posicionEmpleado<0)posicionEmpleado=0; posicionEmpleado--; cargar(cine.empleados.ciclico(posicionEmpleado));}));
        a.add(boton("Siguiente →",()->{posicionEmpleado++; cargar(cine.empleados.ciclico(posicionEmpleado));}));
        a.add(boton("Recorrer una vuelta",()->mostrar("Lista circular de empleados",circular(cine.empleados))));
        panelEmpleados.add(cabecera(f,a),BorderLayout.NORTH); panelEmpleados.add(scroll(vistaEmpleados,"Lista circular · orden RFC · último → cabeza"),BorderLayout.CENTER);
    }
    private void guardarEmpleado(boolean editar) {
        cine.guardarEmpleado(new EmpleadoCine(id(eRfc),valor(eNombre),valor(eApellidos),valor(eTel),valor(eCorreo),valor(ePuesto),valor(eAsignacion),Cine.importe(valor(eSalario))),editar);
    }
    private void cargar(EmpleadoCine e) {
        eRfc.setText(e.rfc); eNombre.setText(e.nombre); eApellidos.setText(e.apellidos); eTel.setText(e.telefono); eCorreo.setText(e.correo); ePuesto.setText(e.puesto); eAsignacion.setText(e.salaOTaquillaAsignada); eSalario.setText(Modelo.dinero(e.salario));
        for(int i=0;i<cine.empleados.size();i++)if(cine.empleados.get(i)==e)posicionEmpleado=i;
    }
    private void construirClientes() {
        JPanel f=formulario(); par(f,"CURP (clave inmutable)",cCurp); par(f,"Nombre",cNombre); par(f,"Apellidos",cApellidos); par(f,"Teléfono",cTel); par(f,"Correo",cCorreo); par(f,"Tipo / prioridad",cTipo); par(f,"Membresía (obligatoria para VIP)",cMembresia);
        JPanel a=acciones(); a.add(boton("Insertar",()->guardarCliente(false))); a.add(boton("Buscar / cargar",()->cargar(cine.cliente(id(cCurp))))); a.add(boton("Modificar",()->guardarCliente(true)));
        a.add(boton("Eliminar",()->{if(confirmar("¿Eliminar cliente "+valor(cCurp)+"?"))cine.eliminarCliente(id(cCurp));}));
        a.add(boton("← Anterior",()->{if(posicionCliente<0)posicionCliente=0; posicionCliente--; cargar(cine.clientes.ciclico(posicionCliente));})); a.add(boton("Siguiente →",()->{posicionCliente++; cargar(cine.clientes.ciclico(posicionCliente));}));
        a.add(boton("Recorrer una vuelta",()->mostrar("Lista circular de clientes",circular(cine.clientes))));
        panelClientes.add(cabecera(f,a),BorderLayout.NORTH); panelClientes.add(scroll(vistaClientes,"Lista circular · orden CURP · último → cabeza"),BorderLayout.CENTER);
    }
    private void guardarCliente(boolean editar) {
        cine.guardarCliente(new ClienteCine(id(cCurp),valor(cNombre),valor(cApellidos),valor(cTel),valor(cCorreo),cTipo.getSelectedIndex()+1,valor(cMembresia)),editar);
    }
    private void cargar(ClienteCine c) {
        cCurp.setText(c.curp); cNombre.setText(c.nombre); cApellidos.setText(c.apellidos); cTel.setText(c.telefono); cCorreo.setText(c.correo); cTipo.setSelectedIndex(c.tipoCliente-1); cMembresia.setText(c.numeroMembresia);
        for(int i=0;i<cine.clientes.size();i++)if(cine.clientes.get(i)==c)posicionCliente=i;
    }
    private void construirBoletos() {
        JPanel f=formulario(); par(f,"Boleto / folio",bFolio); par(f,"Modalidad",bModalidad); par(f,"Cliente / CURP",bCliente); par(f,"Empleado / RFC",bEmpleado); par(f,"Película en cartelera",bPelicula); par(f,"Función (fecha y hora)",bHorario); par(f,"Sala",bSala); par(f,"Asiento disponible",bAsiento); par(f,"Tarifa base",bTarifa); par(f,"Estado (edición)",bEstado); par(f,"Sala especial",bTipoSala); par(f,"Cargo de servicio",bCargo); par(f,"Accesorios 3D",bLentes);par(f,"Precio total",bTotal);
        bFolio.addActionListener(e->{if(!actualizando&&!ajustandoBoletos){if(NUEVO.equals(bFolio.getSelectedItem()))nuevoBoleto();else if(bFolio.getSelectedItem()!=null)cargar(cine.boleto(seleccion(bFolio)));}});
        bPelicula.addActionListener(e->{if(!ajustandoBoletos&&boletoEdicion==null)actualizarHorarios();});
        bModalidad.addActionListener(e->{if(!ajustandoBoletos&&boletoEdicion==null)actualizarHorarios();});
        bHorario.addActionListener(e->{if(!ajustandoBoletos&&boletoEdicion==null)actualizarSalas();});
        bSala.addActionListener(e->{if(!ajustandoBoletos&&boletoEdicion==null)actualizarFuncion();});
        JPanel a=acciones(); a.add(boton("Nuevo boleto",()->nuevoBoleto()));
        a.add(boton("Registrar",()->{
            Cine.exigir(boletoEdicion==null,"Pulse Nuevo boleto antes de registrar otra entrada");
            Cartelera.Funcion funcion=funcionSeleccionada();Cine.exigir(funcion!=null,"Seleccione una función disponible");
            BoletoCine b=cartelera.registrar(cine,funcion.id,seleccion(bCliente),seleccion(bEmpleado),seleccion(bAsiento));
            cargar(b);
        }));
        a.add(boton("Cargar seleccionado",()->cargar(cine.boleto(seleccion(bFolio)))));
        a.add(boton("Modificar asiento / estado",()->{Cine.exigir(boletoEdicion!=null,"Seleccione un boleto existente");cine.editarBoleto(boletoEdicion.folio10Digitos,seleccion(bAsiento),seleccion(bEstado));}));
        a.add(boton("Eliminar",()->{Cine.exigir(boletoEdicion!=null,"Seleccione un boleto existente");if(confirmar("¿Eliminar boleto "+boletoEdicion.folio10Digitos+"?")){cine.eliminarBoleto(boletoEdicion.folio10Digitos);nuevoBoleto();}}));
        a.add(boton("←",()->{if(posicionBoleto<0)posicionBoleto=0; posicionBoleto--; cargar(cine.boletos.ciclico(posicionBoleto));})); a.add(boton("→",()->{posicionBoleto++; cargar(cine.boletos.ciclico(posicionBoleto));}));
        a.add(boton("Una vuelta",()->mostrar("Lista circular de boletos",circular(cine.boletos))));
        JPanel ficha=new JPanel(new BorderLayout(8,0));ficha.add(f,BorderLayout.CENTER);
        bImagen.setPreferredSize(new Dimension(130,180));bImagen.setBorder(TemaAzul.borde());ficha.add(bImagen,BorderLayout.EAST);
        panelBoletos.add(cabecera(ficha,a),BorderLayout.NORTH);
        JPanel arbol=new JPanel(new BorderLayout()); JPanel opciones=new JPanel(new FlowLayout(FlowLayout.LEFT)); opciones.add(new JLabel("BST del cliente:")); opciones.add(arbolCliente);
        opciones.add(boton("Inorden",()->mostrar("Inorden",cine.arbol(seleccion(arbolCliente)).recorrer(0)))); opciones.add(boton("Preorden",()->mostrar("Preorden",cine.arbol(seleccion(arbolCliente)).recorrer(1)))); opciones.add(boton("Postorden",()->mostrar("Postorden",cine.arbol(seleccion(arbolCliente)).recorrer(2))));
        arbolCliente.addActionListener(e->{if(!actualizando)actualizarDibujos();}); arbol.add(opciones,BorderLayout.NORTH); arbol.add(scroll(lienzoArbol,"BST · clave folio"),BorderLayout.CENTER);
        panelBoletos.add(dividir(scroll(vistaBoletos,"Lista circular global · orden numérico del folio"),arbol,0.35),BorderLayout.CENTER);
    }
    private void cargar(BoletoCine b) {
        ajustandoBoletos=true;boletoEdicion=b;
        if(!contiene(bFolio,b.folio10Digitos))bFolio.addItem(b.folio10Digitos);bFolio.setSelectedItem(b.folio10Digitos);
        bCliente.setSelectedItem(b.curp); bEmpleado.setSelectedItem(b.rfc); unico(bPelicula,b.pelicula); unico(bHorario,b.horarioFuncion.toString()); unico(bSala,b.sala);bEstado.setSelectedItem(b.estado);
        if(b instanceof BoletoVIP3D) { BoletoVIP3D v=(BoletoVIP3D)b; bModalidad.setSelectedIndex(1); bTarifa.setText("$"+Modelo.dinero(v.tarifaBase)); bCargo.setText("$"+Modelo.dinero(v.cargoServicio)); unico(bTipoSala,v.tipoSalaVIP_IMAX); bLentes.setSelected(v.lentesIncluidos); }
        else { bModalidad.setSelectedIndex(0); bTarifa.setText("$"+Modelo.dinero(((BoletoTradicional)b).tarifaBase));bCargo.setText("$0.00");unico(bTipoSala,"2D");bLentes.setSelected(false); }
        bTotal.setText("$"+Modelo.dinero(b.precio()));habilitarCaptura(false);ajustandoBoletos=false;actualizarAsientos();bAsiento.setSelectedItem(b.asiento);
        arbolCliente.setSelectedItem(b.curp);
        mostrarImagen(bImagen,b.pelicula,115,165);
        for(int i=0;i<cine.boletos.size();i++)if(cine.boletos.get(i)==b)posicionBoleto=i;
    }
    private void construirTaquilla() {
        JPanel f=formulario(); par(f,"Cliente registrado",turnoCliente); JPanel a=acciones();
        a.add(boton("Encolar",()->cine.encolar(seleccion(turnoCliente))));
        a.add(boton("Atender frente",()->{String curp=cine.atender();nuevoBoleto();bCliente.setSelectedItem(curp);arbolCliente.setSelectedItem(curp);atencion.setText("Último turno atendido: "+cine.cliente(curp).nombreCompleto()+" · "+curp);}));
        a.add(boton("Consultar siguiente (peek)",()->mostrar("Siguiente cliente",cine.cliente(cine.fila.peek()))));
        a.add(boton("Contar / vacía",()->mostrar("Estado de fila",cine.fila.size()+" clientes · vacía: "+cine.fila.vacia())));
        panelTaquilla.add(cabecera(f,a),BorderLayout.NORTH); panelTaquilla.add(scroll(vistaFila,"Frente → P1 → P2 → P3 · FIFO dentro de cada nivel"),BorderLayout.CENTER);
    }
    private void combinarTaquilla() {
        pestanas.removeTabAt(3);pestanas.setTitleAt(2,"3. Taquilla, boletos y BST");pestanas.setTitleAt(3,"4. Movimientos y grafo");
        JComponent captura=(JComponent)((BorderLayout)panelBoletos.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        JComponent turnos=(JComponent)((BorderLayout)panelTaquilla.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        turnos.setBorder(TemaAzul.seccion("Atención en taquilla"));
        JPanel norte=new JPanel(new BorderLayout(0,8));norte.add(turnos,BorderLayout.NORTH);norte.add(captura,BorderLayout.CENTER);norte.add(atencion,BorderLayout.SOUTH);
        panelBoletos.add(norte,BorderLayout.NORTH);
        JPanel cuerpo=(JPanel)((BorderLayout)panelBoletos.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        JComponent tabla=(JComponent)((BorderLayout)cuerpo.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        JComponent cola=(JComponent)((BorderLayout)panelTaquilla.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        JPanel tablas=new JPanel(new GridLayout(1,2,8,0));tablas.add(tabla);tablas.add(cola);tablas.setPreferredSize(new Dimension(800,320));cuerpo.add(tablas,BorderLayout.NORTH);
    }
    private void construirPeliculas(){
        pestanas.addTab("5. Películas",panelPeliculas);
        JPanel f=formulario();par(f,"Título de la película",pTitulo);
        JPanel a=acciones();
        a.add(boton("Agregar película",()->{cartelera.agregar(valor(pTitulo));peliculaSeleccionada=valor(pTitulo);refrescarCartelera();}));
        a.add(boton("Quitar de cartelera",()->{
            Cine.exigir(peliculaSeleccionada!=null,"Seleccione una película de la tabla");
            if(confirmar("¿Retirar "+peliculaSeleccionada+" de las ventas? Los boletos existentes se conservarán.")){
                cartelera.retirar(peliculaSeleccionada);peliculaSeleccionada=null;pTitulo.setText("");refrescarCartelera();
            }
        }));
        a.add(boton("Guardar imagen…",()->{
            Cine.exigir(peliculaSeleccionada!=null,"Seleccione una película de la tabla");JFileChooser elegir=new JFileChooser();
            elegir.setDialogTitle("Imagen de "+peliculaSeleccionada);elegir.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes PNG / JPG","png","jpg","jpeg"));
            if(elegir.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                try{cartelera.asignarImagen(peliculaSeleccionada,elegir.getSelectedFile());}catch(java.io.IOException e){throw new IllegalStateException(e.getMessage(),e);}refrescarCartelera();
            }
        }));
        a.add(boton("Ver ubicación de datos",()->mostrar("Archivos guardados","Datos del sistema: "+archivo.getAbsolutePath()+"\nCartelera e imágenes: "+cartelera.carpetaImagenes().getParent()+"\nLos cambios de cartelera se guardan automáticamente.")));
        panelPeliculas.add(cabecera(f,a),BorderLayout.NORTH);
        vistaPeliculas=vistaLista(cartelera.peliculas,new String[]{"Película disponible","Imagen"},(titulo,col)->col==0?titulo:cartelera.pelicula(titulo).imagen.isEmpty()?"Sin imagen":"Guardada",titulo->titulo);
        vistaPeliculas.alSeleccionar(titulo->{peliculaSeleccionada=titulo;pTitulo.setText(titulo);mostrarImagen(pImagen,titulo,220,300);});
        JPanel contenido=new JPanel(new BorderLayout(12,0));contenido.add(scroll(vistaPeliculas,"Películas disponibles · lista circular ordenada"),BorderLayout.CENTER);
        pImagen.setPreferredSize(new Dimension(250,350));pImagen.setBorder(TemaAzul.seccion("Imagen de la película"));contenido.add(pImagen,BorderLayout.EAST);
        panelPeliculas.add(contenido,BorderLayout.CENTER);
        JLabel ayuda=new JLabel("Retirar una película impide nuevas compras. Agregar el mismo título permite reactivarla.");panelPeliculas.add(ayuda,BorderLayout.SOUTH);
    }
    private void refrescarCartelera(){
        vistaPeliculas.actualizar();mostrarImagen(pImagen,peliculaSeleccionada,220,300);
        if(boletoEdicion==null)nuevoBoleto();else mostrarImagen(bImagen,boletoEdicion.pelicula,115,165);
    }
    private void mostrarImagen(JLabel destino,String titulo,int ancho,int alto){
        destino.setIcon(null);destino.setText("Sin imagen");if(titulo==null)return;
        try{
            File imagen=cartelera.imagen(titulo);if(imagen==null||!imagen.isFile())return;
            java.awt.image.BufferedImage original=javax.imageio.ImageIO.read(imagen);if(original==null)return;
            double escala=Math.min((double)ancho/original.getWidth(),(double)alto/original.getHeight());
            destino.setIcon(new ImageIcon(original.getScaledInstance(Math.max(1,(int)(original.getWidth()*escala)),Math.max(1,(int)(original.getHeight()*escala)),Image.SCALE_SMOOTH)));destino.setText("");
        }catch(java.io.IOException|IllegalArgumentException e){destino.setText("Imagen no disponible");}
    }
    private static boolean contiene(JComboBox<String> combo,String valor) {
        for(int i=0;i<combo.getItemCount();i++)if(combo.getItemAt(i).equals(valor))return true;return false;
    }
    private static void unico(JComboBox<String> combo,String valor) { combo.removeAllItems();combo.addItem(valor); }
    private void habilitarCaptura(boolean nuevo) {
        bCliente.setEnabled(nuevo);bEmpleado.setEnabled(nuevo);bPelicula.setEnabled(nuevo);bModalidad.setEnabled(nuevo);bHorario.setEnabled(nuevo);bSala.setEnabled(nuevo);
        bTipoSala.setEnabled(false);bLentes.setEnabled(false);bEstado.setEnabled(!nuevo);
    }
    private void nuevoBoleto() {
        ajustandoBoletos=true;boletoEdicion=null;
        bFolio.setSelectedItem(NUEVO);Object previa=bPelicula.getSelectedItem();bPelicula.removeAllItems();
        for(int i=0;i<cartelera.peliculas.size();i++)bPelicula.addItem(cartelera.peliculas.get(i));restaurarSeleccion(bPelicula,previa);
        bEstado.setSelectedItem("ACTIVO");habilitarCaptura(true);ajustandoBoletos=false;actualizarHorarios();
    }
    private boolean coincidePelicula(Cartelera.Funcion f) {
        return f.pelicula.equals(bPelicula.getSelectedItem())&&f.vip==(bModalidad.getSelectedIndex()==1)&&f.horario.isAfter(LocalDateTime.now());
    }
    private void actualizarHorarios() {
        ajustandoBoletos=true;Object anterior=bHorario.getSelectedItem();bHorario.removeAllItems();
        for(int i=0;i<cartelera.funciones.size();i++) {
            Cartelera.Funcion f=cartelera.funciones.get(i);
            if(coincidePelicula(f)&&!contiene(bHorario,f.horario.toString()))bHorario.addItem(f.horario.toString());
        }
        restaurarSeleccion(bHorario,anterior);ajustandoBoletos=false;actualizarSalas();
    }
    private void actualizarSalas() {
        ajustandoBoletos=true;Object anterior=bSala.getSelectedItem();bSala.removeAllItems();
        for(int i=0;i<cartelera.funciones.size();i++) {
            Cartelera.Funcion f=cartelera.funciones.get(i);
            if(coincidePelicula(f)&&f.horario.toString().equals(bHorario.getSelectedItem())&&!contiene(bSala,f.sala))bSala.addItem(f.sala);
        }
        restaurarSeleccion(bSala,anterior);ajustandoBoletos=false;actualizarFuncion();
    }
    private Cartelera.Funcion funcionSeleccionada() {
        for(int i=0;i<cartelera.funciones.size();i++) {
            Cartelera.Funcion f=cartelera.funciones.get(i);
            if(coincidePelicula(f)&&f.horario.toString().equals(bHorario.getSelectedItem())&&f.sala.equals(bSala.getSelectedItem()))return f;
        }
        return null;
    }
    private void actualizarFuncion() {
        Cartelera.Funcion f=funcionSeleccionada();
        bTarifa.setText(f==null?"Sin función":"$"+Modelo.dinero(f.tarifa));bCargo.setText(f==null?"—":"$"+Modelo.dinero(f.cargo));bTotal.setText(f==null?"—":"$"+Modelo.dinero(f.precio()));
        unico(bTipoSala,f==null?"—":f.tipoSala);bTipoSala.setEnabled(false);bLentes.setSelected(f!=null&&f.lentes);bLentes.setEnabled(false);actualizarAsientos();
        mostrarImagen(bImagen,f==null?null:f.pelicula,115,165);
    }
    private void actualizarAsientos() {
        Object anterior=bAsiento.getSelectedItem();bAsiento.removeAllItems();
        Cartelera.Funcion f=boletoEdicion==null?funcionSeleccionada():null;
        if(boletoEdicion==null&&f==null)return;
        String sala=boletoEdicion==null?f.sala:boletoEdicion.sala;
        LocalDateTime fecha=boletoEdicion==null?f.horario:boletoEdicion.horarioFuncion;
        String excluir=boletoEdicion==null?"":boletoEdicion.folio10Digitos;
        // Conservar el asiento histórico aunque su formato sea anterior a la cartelera.
        if(boletoEdicion!=null)bAsiento.addItem(boletoEdicion.asiento);
        for(char fila='A';fila<='E';fila++)for(int numero=1;numero<=10;numero++) {
            String asiento=""+fila+numero;
            if(!contiene(bAsiento,asiento)&&Cartelera.disponible(cine,sala,fecha,asiento,excluir))bAsiento.addItem(asiento);
        }
        restaurarSeleccion(bAsiento,anterior);
        bAsiento.setToolTipText(bAsiento.getItemCount()==0?"Función agotada: elija otra función":"Asientos disponibles; se conserva el asiento del boleto en edición");
    }
    private void construirMovimientos() {
        JPanel f=formulario(); par(f,"Operación",mTipo); par(f,"Folio origen",mOrigen); par(f,"Folio destino (cambio)",mDestino); par(f,"Monto ($)",mMonto); par(f,"ID para buscar / eliminar",mId); par(f,"Filtro por folio (vacío = todos)",mFiltro);
        mTipo.addActionListener(e->actualizarTipoMovimiento());
        JPanel a=acciones();
        a.add(boton("Registrar movimiento",()->{
            int tipo=mTipo.getSelectedIndex(); MovimientoCine m=cine.registrar(tipo,seleccion(mOrigen),tipo==3?seleccion(mDestino):"",tipo==1?0:Cine.importe(valor(mMonto))); mId.setText(Long.toString(m.idMovimiento));
            if(tipo==1)mostrar("Función / asiento",cine.boleto(m.folioBoletoOrigen));
        }));
        a.add(boton("Buscar ID",()->mostrar("Movimiento",cine.movimiento(Long.parseLong(valor(mId))))));
        a.add(boton("Filtrar / una vuelta",()->mostrar("Movimientos por folio",cine.filtrarMovimientos(valor(mFiltro)))));
        a.add(boton("←",()->navegarMovimiento(-1))); a.add(boton("→",()->navegarMovimiento(1)));
        a.add(boton("Ver cima",()->mostrar("Cima de pila",cine.pila.peek())));
        a.add(boton("Revertir último",()->{if(confirmar("¿Revertir el último movimiento y restaurar sus saldos/estados?"))cine.revertir();}));
        a.add(boton("Eliminar ID",()->{if(confirmar("Solo se elimina la cima mediante reversión. ¿Continuar?"))cine.eliminarMovimiento(Long.parseLong(valor(mId)));}));
        panelMovimientos.add(cabecera(f,a),BorderLayout.NORTH);
        JPanel listas=new JPanel(new GridLayout(1,2,10,0));listas.add(scroll(vistaMovimientos,"Lista circular cronológica · último → primero"));listas.add(scroll(vistaPila,"Pila LIFO · máximo 10 · cima arriba"));
        JPanel grafo=new JPanel(new BorderLayout()); JPanel opciones=new JPanel(new FlowLayout(FlowLayout.LEFT)); opciones.add(new JLabel("Grafo del cliente:")); opciones.add(grafoCliente);
        opciones.add(boton("BFS desde origen",()->mostrar("BFS",cine.grafo(clienteGrafo()).bfs(seleccion(mOrigen))))); opciones.add(boton("DFS desde origen",()->mostrar("DFS",cine.grafo(clienteGrafo()).dfs(seleccion(mOrigen)))));
        opciones.add(boton("Guardar archivo",()->{try{ArchivoCine.guardar(cine,archivo);}catch(java.io.IOException e){throw new IllegalStateException(e.getMessage(),e);}}));
        grafoCliente.addActionListener(e->{if(!actualizando)actualizarDibujos();}); grafo.add(opciones,BorderLayout.NORTH); grafo.add(scroll(lienzoGrafo,"Grafo dirigido · peso = importe transferido · flecha = origen → destino"),BorderLayout.CENTER);
        panelMovimientos.add(dividir(listas,grafo,0.45),BorderLayout.CENTER);
    }
    private void actualizarTipoMovimiento() { mDestino.setEnabled(mTipo.getSelectedIndex()==3); mMonto.setEnabled(mTipo.getSelectedIndex()!=1); }
    private void navegarMovimiento(int paso) { if(posicionMovimiento<0&&paso<0)posicionMovimiento=0; posicionMovimiento+=paso; MovimientoCine m=cine.movimientos.ciclico(posicionMovimiento); posicionMovimiento=Math.floorMod(posicionMovimiento,cine.movimientos.size()); mId.setText(Long.toString(m.idMovimiento)); mostrar("Navegación circular",m); }
    private String clienteGrafo() { return grafoCliente.getSelectedIndex()<=0?"":seleccion(grafoCliente); }
    private void llenarClientes(JComboBox<String> combo,boolean todos) {
        Object previo=combo.getSelectedItem(); combo.removeAllItems(); if(todos)combo.addItem("Todos los clientes");
        for(int i=0;i<cine.clientes.size();i++)combo.addItem(cine.clientes.get(i).curp);
        restaurarSeleccion(combo,previo);
    }
    private void restaurarSeleccion(JComboBox<String> combo,Object previo) {
        if(previo!=null)for(int i=0;i<combo.getItemCount();i++)if(previo.equals(combo.getItemAt(i))){combo.setSelectedIndex(i);return;}
        if(combo.getItemCount()>0)combo.setSelectedIndex(0);
    }
    private void llenarFolios(JComboBox<String> combo) {
        Object previo=combo.getSelectedItem(); combo.removeAllItems(); for(int i=0;i<cine.boletos.size();i++)combo.addItem(cine.boletos.get(i).folio10Digitos); restaurarSeleccion(combo,previo);
    }
    private String resumen() { return cine.empleados.size()+" empleados · "+cine.clientes.size()+" clientes · "+cine.boletos.size()+" boletos · "+cine.fila.size()+" en fila · "+cine.movimientos.size()+" movimientos"; }
    private void actualizar() {
        actualizando=true;
        if(vistaPeliculas!=null)vistaPeliculas.actualizar();
        vistaEmpleados.actualizar();vistaClientes.actualizar();vistaBoletos.actualizar();vistaMovimientos.actualizar();vistaFila.actualizar();vistaPila.actualizar();
        llenarClientes(bCliente,false); llenarClientes(arbolCliente,false); llenarClientes(turnoCliente,false); llenarClientes(grafoCliente,true);
        Object previo=bEmpleado.getSelectedItem(); bEmpleado.removeAllItems(); for(int i=0;i<cine.empleados.size();i++)bEmpleado.addItem(cine.empleados.get(i).rfc); restaurarSeleccion(bEmpleado,previo);
        llenarFolios(mOrigen); llenarFolios(mDestino);
        Object folioAnterior=bFolio.getSelectedItem();bFolio.removeAllItems();bFolio.addItem(NUEVO);
        for(int i=0;i<cine.boletos.size();i++)bFolio.addItem(cine.boletos.get(i).folio10Digitos);restaurarSeleccion(bFolio,folioAnterior);
        actualizando=false;actualizarAsientos(); actualizarDibujos(); estadoGeneral.setText(" "+resumen()+" · Guardado al cerrar");
    }
    private void actualizarDibujos() {
        lienzoArbol.mostrar(cine.arbol(arbolCliente.getSelectedItem()==null?"":seleccion(arbolCliente))); lienzoGrafo.mostrar(cine.grafo(clienteGrafo()));
    }
    private <T> VistaRegistros<T> vistaLista(ListaCircular<T> lista,String[] columnas,VistaRegistros.Celda<T> celda,VistaRegistros.Clave<T> clave) {
        return new VistaRegistros<T>(new VistaRegistros.Fuente<T>() {
            public int size(){return lista.size();}public T get(int i){return lista.get(i);}
        },columnas,celda,clave,true);
    }
    private void crearVistas() {
        vistaEmpleados=vistaLista(cine.empleados,new String[]{"RFC","Nombre","Puesto","Asignación","Salario"},
            (e,col)->switch(col){case 0->e.rfc;case 1->e.nombreCompleto();case 2->e.puesto;case 3->e.salaOTaquillaAsignada;default->"$"+Modelo.dinero(e.salario);},e->e.rfc);
        vistaClientes=vistaLista(cine.clientes,new String[]{"CURP","Nombre","Prioridad","Membresía","Registro"},
            (c,col)->switch(col){case 0->c.curp;case 1->c.nombreCompleto();case 2->"P"+c.tipoCliente;case 3->c.numeroMembresia;default->c.fechaRegistro.toString();},c->c.curp);
        vistaBoletos=vistaLista(cine.boletos,new String[]{"Folio","Película","Modalidad","Función","Sala / asiento","Estado","Pagado","Pendiente"},
            (b,col)->switch(col){case 0->b.folio10Digitos;case 1->b.pelicula;case 2->b.modalidad();case 3->b.horarioFuncion.toString();case 4->b.sala+" / "+b.asiento;case 5->b.estado;case 6->"$"+Modelo.dinero(b.pagado);default->"$"+Modelo.dinero(b.saldoPrecio());},b->b.folio10Digitos);
        String[] columnas={"ID","Fecha / hora","Tipo","Origen","Destino","Monto"};
        VistaRegistros.Celda<MovimientoCine> celda=(m,col)->switch(col){case 0->Long.toString(m.idMovimiento);case 1->m.fechaHora.withNano(0).toString();case 2->m.tipo();case 3->m.folioBoletoOrigen;case 4->m.destino();default->"$"+Modelo.dinero(m.monto);};
        vistaMovimientos=vistaLista(cine.movimientos,columnas,celda,m->"ID "+m.idMovimiento);
        vistaPila=new VistaRegistros<MovimientoCine>(new VistaRegistros.Fuente<MovimientoCine>(){
            public int size(){return cine.pila.size();}public MovimientoCine get(int i){return cine.pila.get(i);}
        },new String[]{"ID","Operación","Monto"},(m,col)->col==0?Long.toString(m.idMovimiento):col==1?m.tipo():"$"+Modelo.dinero(m.monto),m->"ID "+m.idMovimiento,false);
        vistaFila=new VistaRegistros<String>(new VistaRegistros.Fuente<String>(){
            public int size(){return cine.fila.size();}public String get(int i){return cine.fila.get(i);}
        },new String[]{"CURP","Cliente","Prioridad"},(curp,col)->col==0?curp:col==1?cine.cliente(curp).nombreCompleto():"P"+cine.cliente(curp).tipoCliente,curp->curp,false);
        vistaFila.etiquetas("Frente → final","prioridad P1 → P2 → P3 · FIFO por nivel");
        vistaPila.etiquetas("Cima → base","LIFO · máximo 10 movimientos");
        vistaEmpleados.alSeleccionar(e->{if(!actualizando)cargar(e);});vistaClientes.alSeleccionar(c->{if(!actualizando)cargar(c);});vistaBoletos.alSeleccionar(b->{if(!actualizando)cargar(b);});
        vistaMovimientos.alSeleccionar(m->mId.setText(Long.toString(m.idMovimiento)));
    }
    private void aplicarDiseno() {
        JPanel[] paneles={panelEmpleados,panelClientes,panelBoletos,panelMovimientos,panelPeliculas};
        String[] titulos={"Registro de empleados","Registro de clientes","Taquilla y selección de boletos","Movimientos de taquilla","Administración de películas"};
        for(int i=0;i<paneles.length;i++) {
            paneles[i].setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
            ((BorderLayout)paneles[i].getLayout()).setVgap(10);
            Component norte=((BorderLayout)paneles[i].getLayout()).getLayoutComponent(BorderLayout.NORTH);
            if(norte instanceof JPanel)((JPanel)norte).setBorder(TemaAzul.seccion(titulos[i]));
            pestanas.setComponentAt(i,new JPanel());
            JScrollPane pagina=new JScrollPane(new Pagina(paneles[i]));pagina.setBorder(null);
            paneles[i].setVisible(true);
            pagina.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);pagina.getVerticalScrollBar().setUnitIncrement(24);
            pestanas.setComponentAt(i,pagina);
        }
        TemaAzul.aplicar(getContentPane());TemaAzul.pestanas(pestanas);
        encabezado.setText("CINE · Gestión de cine");encabezado.setFont(new Font("SansSerif",Font.BOLD,27));
        encabezado.setHorizontalAlignment(SwingConstants.CENTER);encabezado.setVerticalAlignment(SwingConstants.CENTER);
        encabezado.setIcon(new IconoCine());encabezado.setIconTextGap(14);encabezado.setForeground(TemaAzul.TEXTO);
        encabezado.setOpaque(true);encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,3,0,TemaAzul.AZUL),BorderFactory.createEmptyBorder(15,20,15,20)));
        estadoGeneral.setOpaque(true);estadoGeneral.setBackground(TemaAzul.SUAVE);
    }
    /** Conserva el ancho de la ventana y permite recorrer las pantallas extensas. */
    private static final class Pagina extends JPanel implements Scrollable {
        Pagina(JPanel panel) { super(new BorderLayout());add(panel); }
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 24;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(24,r.height-48);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return getParent()!=null&&getParent().getHeight()>getPreferredSize().height;}
    }
    private static <T> String circular(ListaCircular<T> lista) {
        if(lista.vacia())return "Lista vacía · cabeza = null";
        StringBuilder b=new StringBuilder("CABEZA\n  ↓\n");
        for(int i=0;i<lista.size();i++)b.append('[').append(i).append("] ").append(lista.get(i)).append("\n  ↓\n");
        return b.append("↳ regreso a CABEZA (ciclo completo: ").append(lista.size()).append(" nodos)").toString();
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel encabezado;
    private javax.swing.JLabel estadoGeneral;
    private javax.swing.JPanel panelBoletos;
    private javax.swing.JPanel panelClientes;
    private javax.swing.JPanel panelEmpleados;
    private javax.swing.JPanel panelMovimientos;
    private javax.swing.JPanel panelTaquilla;
    private javax.swing.JTabbedPane pestanas;
    // End of variables declaration//GEN-END:variables
}

