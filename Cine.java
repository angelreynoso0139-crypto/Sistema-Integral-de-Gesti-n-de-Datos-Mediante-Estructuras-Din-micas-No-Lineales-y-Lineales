package cine.servicio;

import cine.estructuras.*;
import cine.modelo.Modelo.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Única capa de operaciones: valida primero, muta después. */
public final class Cine implements Serializable {
    private static final long serialVersionUID = 1L;
    public final ListaCircular<EmpleadoCine> empleados = new ListaCircular<EmpleadoCine>((a,b) -> a.rfc.compareTo(b.rfc));
    public final ListaCircular<ClienteCine> clientes = new ListaCircular<ClienteCine>((a,b) -> a.curp.compareTo(b.curp));
    public final ListaCircular<BoletoCine> boletos = new ListaCircular<BoletoCine>((a,b) -> a.folio10Digitos.compareTo(b.folio10Digitos));
    public final ListaCircular<MovimientoCine> movimientos = new ListaCircular<MovimientoCine>((a,b) -> {
        int c = a.fechaHora.compareTo(b.fechaHora); return c == 0 ? Long.compare(a.idMovimiento,b.idMovimiento) : c;
    });
    public final ColaPrioridad<String> fila = new ColaPrioridad<String>();
    public final PilaLimitada<MovimientoCine> pila = new PilaLimitada<MovimientoCine>(10);
    private long siguienteFolio = 1000000000L, siguienteMovimiento = 1;
    public long contadorFolio(){return siguienteFolio;}
    public long contadorMovimiento(){return siguienteMovimiento;}
    public void restaurarContadores(long folio,long movimiento) {
        exigir(folio>=1000000000L&&folio<=10000000000L&&movimiento>0,"Contadores inválidos");
        for(int i=0;i<boletos.size();i++)exigir(Long.parseLong(boletos.get(i).folio10Digitos)<folio,"Contador de folios inconsistente");
        for(int i=0;i<movimientos.size();i++)exigir(movimientos.get(i).idMovimiento<movimiento,"Contador de movimientos inconsistente");
        siguienteFolio=folio;siguienteMovimiento=movimiento;
    }
    public static void exigir(boolean condicion, String mensaje) { if (!condicion) throw new IllegalArgumentException(mensaje); }
    public static String texto(String s, String campo) { exigir(s != null && !s.trim().isEmpty(), campo + " es obligatorio"); return s.trim(); }
    public static String clave(String s) { return texto(s,"Clave").toUpperCase(); }
    public static long importe(String s) {
        exigir(s != null && s.trim().matches("[0-9]{1,9}(\\.[0-9]{1,2})?"), "Importe inválido: use hasta 9 enteros y 2 decimales, sin comas");
        return new java.math.BigDecimal(s.trim()).movePointRight(2).longValueExact();
    }
    private static void persona(Persona p) {
        texto(p.nombre,"Nombre"); texto(p.apellidos,"Apellidos");
        exigir(p.telefono != null && p.telefono.matches("[+0-9 ()-]{7,20}"), "Teléfono inválido (7 a 20 caracteres)");
        exigir(p.correo != null && p.correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Correo inválido");
    }
    private static void fechaIdentidad(String clave, int inicio) {
        try {
            int anio = Integer.parseInt(clave.substring(inicio,inicio+2));
            int actual = LocalDate.now().getYear() % 100;
            LocalDate.of(anio <= actual ? 2000+anio : 1900+anio, Integer.parseInt(clave.substring(inicio+2,inicio+4)), Integer.parseInt(clave.substring(inicio+4,inicio+6)));
        } catch (RuntimeException e) { throw new IllegalArgumentException("Fecha inválida dentro de RFC/CURP"); }
    }
    public EmpleadoCine empleado(String r) {
        for(int i=0;i<empleados.size();i++) if(empleados.get(i).rfc.equals(r)) return empleados.get(i);
        throw new IllegalArgumentException("RFC no registrado");
    }
    public ClienteCine cliente(String c) {
        for(int i=0;i<clientes.size();i++) if(clientes.get(i).curp.equals(c)) return clientes.get(i);
        throw new IllegalArgumentException("CURP no registrada");
    }
    public BoletoCine boleto(String f) {
        for(int i=0;i<boletos.size();i++) if(boletos.get(i).folio10Digitos.equals(f)) return boletos.get(i);
        throw new IllegalArgumentException("Folio no registrado");
    }
    public MovimientoCine movimiento(long id) {
        for(int i=0;i<movimientos.size();i++) if(movimientos.get(i).idMovimiento==id) return movimientos.get(i);
        throw new IllegalArgumentException("Movimiento no encontrado");
    }
    public void guardarEmpleado(EmpleadoCine e, boolean editar) {
        persona(e); exigir(e.rfc.matches("[A-ZÑ&]{4}[0-9]{6}[A-Z0-9]{3}"),"RFC de persona física: 13 caracteres"); fechaIdentidad(e.rfc,4);
        texto(e.puesto,"Puesto"); texto(e.salaOTaquillaAsignada,"Asignación"); exigir(e.salario>=0,"Salario negativo");
        if(editar) {
            EmpleadoCine a=empleado(e.rfc); a.nombre=e.nombre; a.apellidos=e.apellidos; a.telefono=e.telefono; a.correo=e.correo;
            a.puesto=e.puesto; a.salaOTaquillaAsignada=e.salaOTaquillaAsignada; a.salario=e.salario;
        } else empleados.insertar(e);
    }
    public void guardarCliente(ClienteCine c, boolean editar) {
        persona(c); exigir(c.curp.matches("[A-Z][AEIOUX][A-Z]{2}[0-9]{6}[HM](AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)[B-DF-HJ-NP-TV-Z]{3}[A-Z0-9][0-9]"),"CURP: formato de 18 caracteres inválido"); fechaIdentidad(c.curp,4);
        exigir(c.tipoCliente>=1 && c.tipoCliente<=3,"Prioridad fuera de rango");
        if(c.tipoCliente==2) texto(c.numeroMembresia,"Membresía VIP");
        if(!c.numeroMembresia.isEmpty()) for(int i=0;i<clientes.size();i++) {
            ClienteCine otro=clientes.get(i); exigir(otro.curp.equals(c.curp)||!otro.numeroMembresia.equals(c.numeroMembresia),"Membresía duplicada");
        }
        if(editar) {
            ClienteCine a=cliente(c.curp); exigir(a.tipoCliente==c.tipoCliente || !enFila(c.curp),"Atienda el turno antes de cambiar la prioridad");
            a.nombre=c.nombre; a.apellidos=c.apellidos; a.telefono=c.telefono; a.correo=c.correo; a.tipoCliente=c.tipoCliente; a.numeroMembresia=c.numeroMembresia;
        } else clientes.insertar(c);
    }
    public boolean enFila(String c) { for(int i=0;i<fila.size();i++) if(fila.get(i).equals(c)) return true; return false; }
    public void eliminarEmpleado(String r) {
        EmpleadoCine e=empleado(r);
        for(int i=0;i<boletos.size();i++) exigir(!boletos.get(i).rfc.equals(r),"Empleado referenciado por un boleto");
        empleados.eliminar(e);
    }
    public void eliminarCliente(String c) {
        ClienteCine a=cliente(c); exigir(!enFila(c),"Cliente con turno pendiente");
        for(int i=0;i<boletos.size();i++) exigir(!boletos.get(i).curp.equals(c),"Cliente con boletos: conserve su referencia histórica");
        clientes.eliminar(a);
    }
    public String proximoFolio() {
        while(siguienteFolio<=9999999999L) {
            String f=Long.toString(siguienteFolio); boolean existe=false;
            for(int i=0;i<boletos.size();i++) if(boletos.get(i).folio10Digitos.equals(f)) existe=true;
            if(!existe) return f; siguienteFolio++;
        }
        throw new IllegalStateException("Se agotaron los folios de diez dígitos");
    }
    private void asientoLibre(BoletoCine candidato, String asiento) {
        for(int i=0;i<boletos.size();i++) {
            BoletoCine b=boletos.get(i);
            exigir(b==candidato || !b.activo() || !b.sala.equals(candidato.sala) || !b.horarioFuncion.equals(candidato.horarioFuncion) || !b.asiento.equalsIgnoreCase(asiento),"Asiento ocupado en esa sala y horario");
        }
    }
    public BoletoCine crearBoleto(String curp, String rfc, String pelicula, String horario, String sala, String asiento, long tarifa, boolean vip, String tipoSala, boolean lentes, long cargo) {
        cliente(curp); empleado(rfc); texto(pelicula,"Película"); texto(sala,"Sala"); texto(asiento,"Asiento");
        exigir(tarifa>0 && tarifa<=99999999999L && cargo>=0 && cargo<=99999999999L,"Tarifa/cargo fuera de rango");
        LocalDateTime h;
        try { h=LocalDateTime.parse(horario); } catch(RuntimeException e) { throw new IllegalArgumentException("Horario: AAAA-MM-DDTHH:MM"); }
        exigir(h.isAfter(LocalDateTime.now()),"La función debe ser futura");
        exigir(!vip || "VIP".equals(tipoSala) || "IMAX".equals(tipoSala),"Sala VIP/IMAX inválida");
        String f=proximoFolio();
        BoletoCine b=vip ? new BoletoVIP3D(f,curp,rfc,pelicula,h,sala,asiento,tarifa,tipoSala,lentes,cargo) : new BoletoTradicional(f,curp,rfc,pelicula,h,sala,asiento,tarifa);
        asientoLibre(b,asiento); boletos.insertar(b); siguienteFolio++; return b;
    }
    public void editarBoleto(String f, String asiento, String estado) {
        BoletoCine b=boleto(f); texto(asiento,"Asiento");
        exigir("ACTIVO".equals(estado)||"FINALIZADO".equals(estado)||"CANCELADO".equals(estado),"Estado inválido");
        if("ACTIVO".equals(estado)) { exigir(b.horarioFuncion.isAfter(LocalDateTime.now()),"La función ya pasó"); asientoLibre(b,asiento); }
        if("CANCELADO".equals(estado)) exigir(b.pagado==0,"Reembolse el saldo pagado antes de cancelar");
        if("FINALIZADO".equals(estado)) exigir(b.saldoPrecio()==0,"Liquide el boleto antes de finalizar");
        if(!b.asiento.equals(asiento)||!b.estado.equals(estado)) { b.asiento=asiento; b.estado=estado; b.version++; }
    }
    public void eliminarBoleto(String f) {
        BoletoCine b=boleto(f); exigir(!b.activo() && b.saldoPrecio()==0,"No se puede eliminar: boleto activo o con saldo pendiente");
        for(int i=0;i<movimientos.size();i++) { MovimientoCine m=movimientos.get(i); exigir(!m.folioBoletoOrigen.equals(f)&&!m.destino().equals(f),"Boleto con historial: se conserva por integridad"); }
        boletos.eliminar(b);
    }
    public void encolar(String c) { ClienteCine a=cliente(c); exigir(!enFila(c),"El cliente ya tiene turno"); fila.encolar(c,a.tipoCliente); }
    public String atender() { return fila.desencolar(); }
    private void vigente(BoletoCine b) { exigir(b.activo() && b.horarioFuncion.isAfter(LocalDateTime.now()),"El boleto debe estar activo y su función vigente"); }
    public MovimientoCine registrar(int tipo, String origen, String destino, long monto) {
        exigir(tipo>=0 && tipo<=3,"Tipo de movimiento inválido");
        BoletoCine o=boleto(origen), d=null;
        if(tipo!=1) { exigir(monto>0,"El monto debe ser positivo"); vigente(o); }
        if(tipo==0) exigir(monto<=o.saldoPrecio(),"El abono excede el saldo pendiente");
        if(tipo==2 || tipo==3) exigir(monto<=o.pagado,"No hay saldo pagado suficiente");
        if(tipo==3) {
            exigir(!origen.equals(destino),"Origen y destino deben ser distintos"); d=boleto(destino); vigente(d);
            exigir(o.curp.equals(d.curp),"El cambio requiere boletos del mismo cliente");
            exigir(monto<=d.saldoPrecio(),"El destino no admite ese monto");
        }
        LocalDateTime fecha=LocalDateTime.now();
        if(!movimientos.vacia() && fecha.isBefore(movimientos.get(movimientos.size()-1).fechaHora)) fecha=movimientos.get(movimientos.size()-1).fechaHora;
        MovimientoCine m;
        if(tipo==0) m=new CompraAbonoBoleto(siguienteMovimiento,fecha,monto,origen);
        else if(tipo==1) m=new ConsultaFuncionAsiento(siguienteMovimiento,fecha,origen);
        else if(tipo==2) m=new ReembolsoBoleto(siguienteMovimiento,fecha,monto,origen);
        else m=new TransferenciaCambioFuncion(siguienteMovimiento,fecha,monto,origen,destino);
        m.antesOrigen=new EstadoBoleto(o); if(d!=null) m.antesDestino=new EstadoBoleto(d);
        if(tipo==0) o.pagado+=monto;
        if(tipo==2 || tipo==3) { o.pagado-=monto; if(o.pagado==0) o.estado="CANCELADO"; }
        if(d!=null) { d.pagado+=monto; d.version++; }
        o.version++; m.despuesOrigen=new EstadoBoleto(o); if(d!=null) m.despuesDestino=new EstadoBoleto(d);
        movimientos.insertar(m); pila.push(m); siguienteMovimiento++; return m;
    }
    public void revertir() {
        MovimientoCine m=pila.peek(); BoletoCine o=boleto(m.folioBoletoOrigen), d=m.destino().isEmpty()?null:boleto(m.destino());
        exigir(m.despuesOrigen.coincide(o) && (d==null || m.despuesDestino.coincide(d)),"No es viable revertir: el boleto fue editado después del movimiento");
        if(!(m instanceof ConsultaFuncionAsiento)) {
            exigir(o.horarioFuncion.isAfter(LocalDateTime.now()) && (d==null || d.horarioFuncion.isAfter(LocalDateTime.now())),"No se revierte una operación económica de una función pasada");
        }
        if("ACTIVO".equals(m.antesOrigen.estado)) asientoLibre(o,o.asiento);
        if(d!=null && "ACTIVO".equals(m.antesDestino.estado)) asientoLibre(d,d.asiento);
        movimiento(m.idMovimiento); // Comprueba existencia antes de mutar cualquier estructura.
        movimientos.eliminar(m); pila.pop(); m.antesOrigen.restaurar(o); if(d!=null) m.antesDestino.restaurar(d);
    }
    public void eliminarMovimiento(long id) {
        exigir(!pila.vacia() && pila.peek().idMovimiento==id,"Solo se elimina el movimiento de la cima mediante reversión segura"); revertir();
    }
    public String filtrarMovimientos(String folio) {
        StringBuilder b=new StringBuilder();
        for(int i=0;i<movimientos.size();i++) { MovimientoCine m=movimientos.get(i); if(folio.isEmpty()||m.folioBoletoOrigen.equals(folio)||m.destino().equals(folio)) b.append(m).append('\n'); }
        return b.length()==0?"Sin movimientos":b.toString();
    }
    public ArbolBST<BoletoCine> arbol(String curp) {
        ArbolBST<BoletoCine> a=new ArbolBST<BoletoCine>((x,y)->x.folio10Digitos.compareTo(y.folio10Digitos));
        // Inserción por medianas para que el árbol derivado de una lista ordenada sea legible.
        ListaCircular<BoletoCine> l=new ListaCircular<BoletoCine>((x,y)->x.folio10Digitos.compareTo(y.folio10Digitos));
        for(int i=0;i<boletos.size();i++) if(boletos.get(i).curp.equals(curp)) l.insertar(boletos.get(i));
        medianas(l,a,0,l.size()-1); return a;
    }
    private void medianas(ListaCircular<BoletoCine> l,ArbolBST<BoletoCine> a,int ini,int fin) {
        if(ini>fin)return; int m=(ini+fin)/2; a.insertar(l.get(m)); medianas(l,a,ini,m-1); medianas(l,a,m+1,fin);
    }
    public GrafoDirigido<String> grafo(String curp) {
        GrafoDirigido<String> g=new GrafoDirigido<String>();
        for(int i=0;i<boletos.size();i++) if(curp.isEmpty()||boletos.get(i).curp.equals(curp)) g.agregarVertice(boletos.get(i).folio10Digitos);
        for(int i=0;i<movimientos.size();i++) {
            MovimientoCine m=movimientos.get(i);
            if(m instanceof TransferenciaCambioFuncion && (curp.isEmpty()||boleto(m.folioBoletoOrigen).curp.equals(curp))) g.conectar(m.folioBoletoOrigen,m.destino(),m.monto);
        }
        return g;
    }
    public void verificar() {
        empleados.verificar(); clientes.verificar(); boletos.verificar(); movimientos.verificar(); fila.verificar(); pila.verificar();
        for(int i=0;i<boletos.size();i++) { BoletoCine b=boletos.get(i); cliente(b.curp); empleado(b.rfc); exigir(b.pagado>=0&&b.pagado<=b.precio(),"Saldo corrupto"); }
        for(int i=0;i<fila.size();i++) { cliente(fila.get(i)); for(int j=i+1;j<fila.size();j++) exigir(!fila.get(i).equals(fila.get(j)),"Turno duplicado"); }
        for(int i=0;i<movimientos.size();i++) { MovimientoCine m=movimientos.get(i); boleto(m.folioBoletoOrigen); if(!m.destino().isEmpty()) boleto(m.destino()); }
        for(int i=0;i<pila.size();i++) exigir(movimiento(pila.get(i).idMovimiento)==pila.get(i),"Pila desincronizada");
    }
}
