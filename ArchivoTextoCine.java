package cine.servicio;

import cine.modelo.Modelo.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Reconstruye los nodos y las referencias de reversión desde texto legible. */
final class ArchivoTextoCine {
    private ArchivoTextoCine(){}
    static void guardar(Cine c,File archivo)throws IOException{
        c.verificar();StringBuilder s=new StringBuilder("CINE-TXT-1\n# Importes en centavos. Campos separados por tabulaciones.\n");
        s.append(TextoPlano.fila("META",""+c.contadorFolio(),""+c.contadorMovimiento()));
        s.append("# EMPLEADO: RFC, nombre, apellidos, teléfono, correo, puesto, asignación, salario\n");
        for(int i=0;i<c.empleados.size();i++){EmpleadoCine e=c.empleados.get(i);s.append(TextoPlano.fila("EMPLEADO",e.rfc,e.nombre,e.apellidos,e.telefono,e.correo,e.puesto,e.salaOTaquillaAsignada,""+e.salario));}
        s.append("# CLIENTE: CURP, nombre, apellidos, teléfono, correo, prioridad, membresía, registro\n");
        for(int i=0;i<c.clientes.size();i++){ClienteCine a=c.clientes.get(i);s.append(TextoPlano.fila("CLIENTE",a.curp,a.nombre,a.apellidos,a.telefono,a.correo,""+a.tipoCliente,a.numeroMembresia,a.fechaRegistro.toString()));}
        s.append("# BOLETO: modalidad, folio, CURP, RFC, película, función, sala, asiento, tarifa, tipoSala, lentes, cargo, estado, pagado, versión\n");
        for(int i=0;i<c.boletos.size();i++){
            BoletoCine b=c.boletos.get(i);boolean vip=b instanceof BoletoVIP3D;
            s.append(TextoPlano.fila("BOLETO",vip?"VIP":"2D",b.folio10Digitos,b.curp,b.rfc,b.pelicula,b.horarioFuncion.toString(),b.sala,b.asiento,
                ""+(vip?((BoletoVIP3D)b).tarifaBase:((BoletoTradicional)b).tarifaBase),vip?((BoletoVIP3D)b).tipoSalaVIP_IMAX:"2D",
                ""+(vip&&((BoletoVIP3D)b).lentesIncluidos),""+(vip?((BoletoVIP3D)b).cargoServicio:0),b.estado,""+b.pagado,""+b.version));
        }
        s.append("# MOVIMIENTO: ID, fecha, tipo, monto, origen, destino. ESTADO: ID, posición AO/DO/AD/DD, pagado, estado, versión\n");
        for(int i=0;i<c.movimientos.size();i++){
            MovimientoCine m=c.movimientos.get(i);s.append(TextoPlano.fila("MOVIMIENTO",""+m.idMovimiento,m.fechaHora.toString(),m.tipo(),""+m.monto,m.folioBoletoOrigen,m.destino()));
            estado(s,m.idMovimiento,"AO",m.antesOrigen);estado(s,m.idMovimiento,"DO",m.despuesOrigen);estado(s,m.idMovimiento,"AD",m.antesDestino);estado(s,m.idMovimiento,"DD",m.despuesDestino);
        }
        s.append("# TURNO: prioridad, CURP, en orden de atención. PILA: IDs desde base hasta cima.\n");
        for(int i=0;i<c.fila.size();i++)s.append(TextoPlano.fila("TURNO",""+c.fila.prioridad(i),c.fila.get(i)));
        for(int i=c.pila.size()-1;i>=0;i--)s.append(TextoPlano.fila("PILA",""+c.pila.get(i).idMovimiento));
        s.append(TextoPlano.fila("FIN",""+c.empleados.size(),""+c.clientes.size(),""+c.boletos.size(),""+c.movimientos.size(),""+c.fila.size(),""+c.pila.size()));
        TextoPlano.guardar(archivo,s.toString());
    }
    private static void estado(StringBuilder s,long id,String lugar,EstadoBoleto e){if(e!=null)s.append(TextoPlano.fila("ESTADO",""+id,lugar,""+e.pagado,e.estado,""+e.version));}
    private static void columnas(String[] p,int n){Cine.exigir(p.length==n,"Cantidad de campos incorrecta");}
    static Cine cargar(File archivo)throws IOException{
        Cine c=new Cine();long folio=-1,mov=-1;boolean fin=false;int linea=1;
        if(archivo.length()>20000000)throw new IOException("Archivo de texto demasiado grande");
        try(BufferedReader r=TextoPlano.lector(archivo)){
            if(!"CINE-TXT-1".equals(r.readLine()))throw new IOException("Formato de texto no compatible");String l;
            while((l=r.readLine())!=null){linea++;if(l.isBlank()||l.startsWith("#"))continue;Cine.exigir(!fin,"Datos después de FIN");String[] p=TextoPlano.campos(l);
                switch(p[0]){
                    case "META":columnas(p,3);Cine.exigir(folio==-1,"META duplicada");folio=Long.parseLong(p[1]);mov=Long.parseLong(p[2]);break;
                    case "EMPLEADO":columnas(p,9);c.guardarEmpleado(new EmpleadoCine(p[1],p[2],p[3],p[4],p[5],p[6],p[7],Long.parseLong(p[8])),false);break;
                    case "CLIENTE":columnas(p,9);c.guardarCliente(new ClienteCine(p[1],p[2],p[3],p[4],p[5],Integer.parseInt(p[6]),p[7],LocalDate.parse(p[8])),false);break;
                    case "BOLETO":{
                        columnas(p,16);Cine.exigir(p[1].equals("VIP")||p[1].equals("2D"),"Modalidad inválida");Cine.exigir(p[2].matches("[0-9]{10}"),"Folio inválido");
                        BoletoCine b=p[1].equals("VIP")?new BoletoVIP3D(p[2],p[3],p[4],p[5],LocalDateTime.parse(p[6]),p[7],p[8],Long.parseLong(p[9]),p[10],booleano(p[11]),Long.parseLong(p[12])):new BoletoTradicional(p[2],p[3],p[4],p[5],LocalDateTime.parse(p[6]),p[7],p[8],Long.parseLong(p[9]));
                        Cine.exigir(b.precio()>0,"Precio inválido");validarEstado(p[13]);b.estado=p[13];b.pagado=Long.parseLong(p[14]);b.version=Long.parseLong(p[15]);Cine.exigir(b.version>=0,"Versión inválida");c.boletos.insertar(b);break;
                    }
                    case "MOVIMIENTO":{
                        columnas(p,7);long id=Long.parseLong(p[1]),m=Long.parseLong(p[4]);LocalDateTime f=LocalDateTime.parse(p[2]);MovimientoCine a;
                        Cine.exigir(id>0,"ID inválido");for(int i=0;i<c.movimientos.size();i++)Cine.exigir(c.movimientos.get(i).idMovimiento!=id,"ID repetido");
                        switch(p[3]){case "COMPRA/ABONO":a=new CompraAbonoBoleto(id,f,m,p[5]);break;case "CONSULTA":Cine.exigir(m==0,"Consulta con monto");a=new ConsultaFuncionAsiento(id,f,p[5]);break;case "REEMBOLSO":a=new ReembolsoBoleto(id,f,m,p[5]);break;case "TRANSFERENCIA/CAMBIO":a=new TransferenciaCambioFuncion(id,f,m,p[5],p[6]);break;default:throw new IllegalArgumentException("Movimiento inválido");}
                        Cine.exigir(a instanceof ConsultaFuncionAsiento||m>0,"Monto inválido");c.movimientos.insertar(a);break;
                    }
                    case "ESTADO":{
                        columnas(p,6);MovimientoCine a=c.movimiento(Long.parseLong(p[1]));validarEstado(p[4]);
                        BoletoCine temporal=new BoletoTradicional("","","","",LocalDateTime.MIN,"","",0);temporal.pagado=Long.parseLong(p[3]);temporal.estado=p[4];temporal.version=Long.parseLong(p[5]);Cine.exigir(temporal.pagado>=0&&temporal.version>=0,"Snapshot inválido");EstadoBoleto e=new EstadoBoleto(temporal);
                        switch(p[2]){case "AO":Cine.exigir(a.antesOrigen==null,"Estado duplicado");a.antesOrigen=e;break;case "DO":Cine.exigir(a.despuesOrigen==null,"Estado duplicado");a.despuesOrigen=e;break;case "AD":Cine.exigir(a.antesDestino==null,"Estado duplicado");a.antesDestino=e;break;case "DD":Cine.exigir(a.despuesDestino==null,"Estado duplicado");a.despuesDestino=e;break;default:throw new IllegalArgumentException("Posición de estado inválida");}break;
                    }
                    case "TURNO":columnas(p,3);Cine.exigir(Integer.parseInt(p[1])==c.cliente(p[2]).tipoCliente,"Prioridad inconsistente");c.encolar(p[2]);break;
                    case "PILA":columnas(p,2);Cine.exigir(c.pila.size()<10,"Pila mayor a diez");MovimientoCine a=c.movimiento(Long.parseLong(p[1]));for(int i=0;i<c.pila.size();i++)Cine.exigir(c.pila.get(i)!=a,"Pila duplicada");c.pila.push(a);break;
                    case "FIN":columnas(p,7);int[] cantidades={c.empleados.size(),c.clientes.size(),c.boletos.size(),c.movimientos.size(),c.fila.size(),c.pila.size()};for(int i=0;i<6;i++)Cine.exigir(Integer.parseInt(p[i+1])==cantidades[i],"Archivo incompleto");fin=true;break;
                    default:throw new IllegalArgumentException("Registro desconocido: "+p[0]);
                }
            }
            Cine.exigir(fin,"Falta FIN: archivo incompleto");c.restaurarContadores(folio,mov);c.verificar();
            for(int i=0;i<c.movimientos.size();i++){MovimientoCine a=c.movimientos.get(i);Cine.exigir(a.antesOrigen!=null&&a.despuesOrigen!=null,"Faltan estados de reversión");if(!a.destino().isEmpty())Cine.exigir(a.antesDestino!=null&&a.despuesDestino!=null,"Faltan estados del destino");}
            return c;
        }catch(RuntimeException e){throw new IOException("Texto inválido en línea "+linea+": "+e.getMessage(),e);}
    }
    private static boolean booleano(String s){Cine.exigir(s.equals("true")||s.equals("false"),"Booleano inválido");return s.equals("true");}
    private static void validarEstado(String s){Cine.exigir(s.equals("ACTIVO")||s.equals("CANCELADO")||s.equals("FINALIZADO"),"Estado inválido");}
}
