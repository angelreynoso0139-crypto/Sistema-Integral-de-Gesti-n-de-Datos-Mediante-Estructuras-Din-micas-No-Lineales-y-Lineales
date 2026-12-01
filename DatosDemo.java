package cine.servicio;

import cine.modelo.Modelo.*;
import java.time.LocalDateTime;

/** Datos sintéticos de presentación; cada ejecución demo usa un archivo nuevo. */
public final class DatosDemo {
    private DatosDemo() { }
    public static Cine crear() {
        Cine c=new Cine();String r="GOPA900101AB1",a="GOPA900101HDFRRL01",b="LOPE850202MDFPRL02",d="MARA700303HDFRRL03";
        c.guardarEmpleado(new EmpleadoCine(r,"Ana","Gómez","5551234567","ana@example.test","Taquillera","Taquilla 1",1250000),false);
        c.guardarEmpleado(new EmpleadoCine("LOPE850202CD2","Luis","López","5559876543","luis@example.test","Supervisor","Sala 2",1600000),false);
        c.guardarCliente(new ClienteCine(a,"Pedro","Gómez","5551112233","pedro@example.test",3,""),false);
        c.guardarCliente(new ClienteCine(b,"Elena","López","5552223344","elena@example.test",2,"VIP-001"),false);
        c.guardarCliente(new ClienteCine(d,"Raúl","Márquez","5553334455","raul@example.test",1,""),false);
        String h=LocalDateTime.now().plusDays(7).withSecond(0).withNano(0).toString();
        BoletoCine x=c.crearBoleto(a,r,"Viaje a las estrellas",h,"1","A1",10000,false,"VIP",false,0);
        BoletoCine y=c.crearBoleto(a,r,"Viaje a las estrellas",h,"IMAX","B2",15000,true,"IMAX",true,2500);
        c.crearBoleto(a,r,"El último tren",h,"3","C3",9000,false,"VIP",false,0);
        c.crearBoleto(b,r,"El último tren",h,"3","C4",9000,false,"VIP",false,0);
        c.registrar(0,x.folio10Digitos,"",10000);c.registrar(3,x.folio10Digitos,y.folio10Digitos,4000);
        c.encolar(a);c.encolar(b);c.encolar(d);c.verificar();return c;
    }
}
