package cine.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entidades del dominio. Importes monetarios en centavos, sin redondeo binario. */
public final class Modelo {
    private Modelo() { }
    public abstract static class Persona implements Serializable {
        public String nombre, apellidos, telefono, correo;
        protected Persona(String n, String a, String t, String c) { nombre=n; apellidos=a; telefono=t; correo=c; }
        public String nombreCompleto() { return nombre + " " + apellidos; }
    }
    public static final class EmpleadoCine extends Persona {
        public final String rfc;
        public String puesto, salaOTaquillaAsignada;
        public long salario;
        public EmpleadoCine(String r, String n, String a, String t, String c, String p, String s, long salario) {
            super(n,a,t,c); rfc=r; puesto=p; salaOTaquillaAsignada=s; this.salario=salario;
        }
        @Override public String toString() { return rfc + " | " + nombreCompleto() + " | " + puesto + " | " + salaOTaquillaAsignada + " | $" + dinero(salario); }
    }
    public static final class ClienteCine extends Persona {
        private static final long serialVersionUID = -3297386532905434441L;
        public final String curp;
        public int tipoCliente;
        public String numeroMembresia;
        public final LocalDate fechaRegistro;
        public ClienteCine(String curp, String n, String a, String t, String c, int tipo, String membresia) {
            this(curp,n,a,t,c,tipo,membresia,LocalDate.now());
        }
        public ClienteCine(String curp,String n,String a,String t,String c,int tipo,String membresia,LocalDate registro) {
            super(n,a,t,c);this.curp=curp;tipoCliente=tipo;numeroMembresia=membresia;fechaRegistro=registro;
        }
        @Override public String toString() { return curp + " | " + nombreCompleto() + " | P" + tipoCliente + " | " + numeroMembresia + " | " + fechaRegistro; }
    }
    public abstract static class BoletoCine implements Serializable {
        public final String folio10Digitos, curp, rfc, pelicula;
        public final LocalDateTime horarioFuncion;
        public final String sala;
        public String asiento;
        public String estado = "ACTIVO";
        public long pagado;
        public long version;
        protected BoletoCine(String f, String c, String r, String p, LocalDateTime h, String s, String a) {
            folio10Digitos=f; curp=c; rfc=r; pelicula=p; horarioFuncion=h; sala=s; asiento=a;
        }
        public abstract long precio();
        public abstract String modalidad();
        public long saldoPrecio() { return "CANCELADO".equals(estado) ? 0 : precio() - pagado; }
        public boolean activo() { return "ACTIVO".equals(estado); }
        @Override public String toString() { return folio10Digitos + " | " + modalidad() + " | " + pelicula + " | " + horarioFuncion + " | " + sala + "/" + asiento + " | " + estado + " | pagado $" + dinero(pagado) + " / pendiente $" + dinero(saldoPrecio()) + " | " + curp; }
    }
    public static final class BoletoTradicional extends BoletoCine {
        public final String formato2D = "2D";
        public final long tarifaBase;
        public BoletoTradicional(String f, String c, String r, String p, LocalDateTime h, String s, String a, long tarifa) {
            super(f,c,r,p,h,s,a); tarifaBase=tarifa;
        }
        @Override public long precio() { return tarifaBase; }
        @Override public String modalidad() { return "Tradicional " + formato2D; }
    }
    public static final class BoletoVIP3D extends BoletoCine {
        public final String tipoSalaVIP_IMAX;
        public final boolean lentesIncluidos;
        public final long tarifaBase, cargoServicio;
        public BoletoVIP3D(String f, String c, String r, String p, LocalDateTime h, String s, String a, long tarifa, String tipo, boolean lentes, long cargo) {
            super(f,c,r,p,h,s,a); tarifaBase=tarifa; tipoSalaVIP_IMAX=tipo; lentesIncluidos=lentes; cargoServicio=cargo;
        }
        @Override public long precio() { return tarifaBase + cargoServicio; }
        @Override public String modalidad() { return tipoSalaVIP_IMAX + " 3D" + (lentesIncluidos ? " con lentes" : " sin lentes"); }
    }
    public static final class EstadoBoleto implements Serializable {
        public final long pagado, version;
        public final String estado;
        public EstadoBoleto(BoletoCine b) { pagado=b.pagado; version=b.version; estado=b.estado; }
        public boolean coincide(BoletoCine b) { return b.pagado==pagado && b.version==version && b.estado.equals(estado); }
        public void restaurar(BoletoCine b) { b.pagado=pagado; b.estado=estado; b.version=version; }
    }
    public abstract static class MovimientoCine implements Serializable {
        public final long idMovimiento;
        public final LocalDateTime fechaHora;
        public final long monto;
        public final String folioBoletoOrigen;
        public EstadoBoleto antesOrigen, despuesOrigen, antesDestino, despuesDestino;
        protected MovimientoCine(long id, LocalDateTime fecha, long monto, String origen) {
            idMovimiento=id; fechaHora=fecha; this.monto=monto; folioBoletoOrigen=origen;
        }
        public abstract String tipo();
        public String destino() { return ""; }
        @Override public String toString() { return idMovimiento + " | " + fechaHora + " | " + tipo() + " | " + folioBoletoOrigen + (destino().isEmpty() ? "" : " → " + destino()) + " | $" + dinero(monto); }
    }
    public static final class CompraAbonoBoleto extends MovimientoCine {
        public CompraAbonoBoleto(long id, LocalDateTime f, long m, String o) { super(id,f,m,o); }
        @Override public String tipo() { return "COMPRA/ABONO"; }
    }
    public static final class ConsultaFuncionAsiento extends MovimientoCine {
        public ConsultaFuncionAsiento(long id, LocalDateTime f, String o) { super(id,f,0,o); }
        @Override public String tipo() { return "CONSULTA"; }
    }
    public static final class ReembolsoBoleto extends MovimientoCine {
        public ReembolsoBoleto(long id, LocalDateTime f, long m, String o) { super(id,f,m,o); }
        @Override public String tipo() { return "REEMBOLSO"; }
    }
    public static final class TransferenciaCambioFuncion extends MovimientoCine {
        public final String folioBoletoDestino;
        public TransferenciaCambioFuncion(long id, LocalDateTime f, long m, String o, String d) { super(id,f,m,o); folioBoletoDestino=d; }
        @Override public String tipo() { return "TRANSFERENCIA/CAMBIO"; }
        @Override public String destino() { return folioBoletoDestino; }
    }
    public static String dinero(long centavos) { return (centavos / 100) + "." + (centavos % 100 < 10 ? "0" : "") + (centavos % 100); }
}
