package cine.servicio;

import cine.estructuras.ListaCircular;
import cine.modelo.Modelo.BoletoCine;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/** Cartelera académica: películas y funciones almacenadas en listas genéricas propias. */
public final class Cartelera {
    public static final class Pelicula {
        public final long id;
        public final String titulo;
        public boolean activa=true;
        public String imagen="";
        Pelicula(long id,String titulo){this.id=id;this.titulo=titulo;}
    }
    public static final class Funcion {
        public final String id, pelicula, sala, tipoSala;
        public final LocalDateTime horario;
        public final boolean vip, lentes;
        public final long tarifa, cargo;
        private Funcion(String pelicula,String sala,LocalDateTime horario,boolean vip) {
            this.pelicula=pelicula;this.sala=sala;this.horario=horario;this.vip=vip;
            tipoSala=vip?"IMAX":"2D";lentes=vip;tarifa=vip?15000:10000;cargo=vip?2500:0;
            id=horario+"/"+sala;
        }
        public long precio(){return tarifa+cargo;}
    }
    public final ListaCircular<String> peliculas=new ListaCircular<String>((a,b)->a.compareTo(b));
    public final ListaCircular<Funcion> funciones=new ListaCircular<Funcion>((a,b)->a.id.compareTo(b.id));
    public final ListaCircular<Pelicula> registros=new ListaCircular<Pelicula>((a,b)->Long.compare(a.id,b.id));
    private final LocalDate inicio;
    private File archivo;
    public Cartelera() { this(LocalDate.now()); }
    public Cartelera(LocalDate inicio) {
        this.inicio=inicio;
        peliculas.insertar("Uma Musume");peliculas.insertar("Avengers: Doomsday");peliculas.insertar("Coco");
        peliculas.insertar("Intensamente 2");peliculas.insertar("Super Mario Bros.");peliculas.insertar("Minecraft");
        peliculas.insertar("El Rey León");peliculas.insertar("Frozen");peliculas.insertar("Toy Story");peliculas.insertar("Spider-Man: Un nuevo universo");
        for(int i=0;i<peliculas.size();i++)registros.insertar(new Pelicula(i+1,peliculas.get(i)));
        reconstruir();
    }
    private void reconstruir(){
        while(!peliculas.vacia())peliculas.eliminar(peliculas.get(0));
        while(!funciones.vacia())funciones.eliminar(funciones.get(0));
        for(int i=0;i<registros.size();i++){
            Pelicula peli=registros.get(i);if(!peli.activa)continue;peliculas.insertar(peli.titulo);int p=(int)peli.id-1;
            for(int dia=0;dia<7;dia++)for(int hora=p%10<5?12:15;hora<=21;hora+=6) {
            LocalDateTime fecha=inicio.plusDays(dia).atTime(hora,0);
            funciones.insertar(new Funcion(peli.titulo,"Sala "+(p/10*10+p%5+1),fecha,false));
            funciones.insertar(new Funcion(peli.titulo,"Sala "+(p/10*10+p%5+6)+" IMAX",fecha,true));
            }
        }
    }
    public Pelicula pelicula(String titulo){
        for(int i=0;i<registros.size();i++)if(registros.get(i).titulo.equalsIgnoreCase(titulo))return registros.get(i);
        throw new IllegalArgumentException("Película no registrada");
    }
    public void agregar(String titulo){
        titulo=Cine.texto(titulo,"Título");Cine.exigir(titulo.length()<=120&&!titulo.contains("\n")&&!titulo.contains("\t"),"Título inválido");
        Pelicula anterior=null;for(int i=0;i<registros.size();i++)if(registros.get(i).titulo.equalsIgnoreCase(titulo))anterior=registros.get(i);
        Cine.exigir(anterior==null||!anterior.activa,"Película duplicada");
        boolean nueva=anterior==null;Pelicula p=nueva?new Pelicula(registros.vacia()?1:registros.get(registros.size()-1).id+1,titulo):anterior;
        if(nueva)registros.insertar(p);else p.activa=true;
        try{guardar();}catch(IOException e){if(nueva)registros.eliminar(p);else p.activa=false;throw new UncheckedIOException(e);}reconstruir();
    }
    public void retirar(String titulo){
        Pelicula p=pelicula(titulo);Cine.exigir(p.activa,"La película ya está retirada");p.activa=false;
        try{guardar();}catch(IOException e){p.activa=true;throw new UncheckedIOException(e);}reconstruir();
    }
    public File carpetaImagenes(){Cine.exigir(archivo!=null,"Cartelera sin archivo asociado");return new File(archivo.getParentFile(),archivo.getName().replace(".txt","")+"-imagenes");}
    public File imagen(String titulo){String n=pelicula(titulo).imagen;return n.isEmpty()?null:new File(carpetaImagenes(),n);}
    public void asignarImagen(String titulo,File origen)throws IOException{
        Pelicula p=pelicula(titulo);if(origen.length()>12000000)throw new IOException("Imagen demasiado grande (máximo 12 MB)");
        // El lector valida dimensiones antes de decodificar para limitar memoria.
        BufferedImage imagen;
        try(ImageInputStream entrada=ImageIO.createImageInputStream(origen)){
            if(entrada==null)throw new IOException("No se pudo abrir la imagen");
            // ImageIO devuelve un Iterator del JDK; evitamos declararlo o usar colecciones propias del JDK.
            ImageReader lector=ImageIO.getImageReaders(entrada).hasNext()?ImageIO.getImageReaders(entrada).next():null;
            if(lector==null)throw new IOException("Seleccione un archivo PNG o JPG válido");
            try{lector.setInput(entrada);int w=lector.getWidth(0),h=lector.getHeight(0);if(w<1||h<1||(long)w*h>16000000)throw new IOException("Imagen demasiado grande (máximo 16 megapíxeles)");imagen=lector.read(0);}finally{lector.dispose();}
        }
        File carpeta=carpetaImagenes();if(!carpeta.isDirectory()&&!carpeta.mkdirs())throw new IOException("No se pudo crear la carpeta de imágenes");
        File copia=File.createTempFile("pelicula-"+p.id+"-",".png",carpeta);
        if(!ImageIO.write(imagen,"png",copia))throw new IOException("No se pudo guardar la imagen");
        String previa=p.imagen;p.imagen=copia.getName();try{guardar();}catch(IOException e){p.imagen=previa;throw e;}
    }
    public void guardar()throws IOException{
        if(archivo==null)return;
        StringBuilder s=new StringBuilder("PELICULAS-TXT-1\n# ID, título, activa, archivo de imagen. No se reutilizan IDs.\n");
        for(int i=0;i<registros.size();i++){Pelicula p=registros.get(i);s.append(TextoPlano.fila("PELICULA",""+p.id,p.titulo,""+p.activa,p.imagen));}
        s.append(TextoPlano.fila("FIN",""+registros.size()));TextoPlano.guardar(archivo,s.toString());
    }
    public static Cartelera abrir(File archivo)throws IOException{
        Cartelera c=new Cartelera();c.archivo=archivo.getAbsoluteFile();
        if(!archivo.exists()){
            if(new File(archivo+".bak").exists())throw new IOException("Falta la cartelera; restaure su respaldo .bak");
            c.guardar();return c;
        }
        while(!c.registros.vacia())c.registros.eliminar(c.registros.get(0));boolean fin=false;
        try(BufferedReader r=TextoPlano.lector(archivo)){
            if(!"PELICULAS-TXT-1".equals(r.readLine()))throw new IOException("Formato de cartelera inválido");String linea;
            while((linea=r.readLine())!=null){if(linea.isBlank()||linea.startsWith("#"))continue;Cine.exigir(!fin,"Datos después de FIN");String[] p=TextoPlano.campos(linea);
                if(p[0].equals("FIN")){Cine.exigir(p.length==2&&Integer.parseInt(p[1])==c.registros.size(),"Cartelera incompleta");fin=true;continue;}
                Cine.exigir(p.length==5&&p[0].equals("PELICULA"),"Fila de película inválida");long id=Long.parseLong(p[1]);Cine.exigir(id>0&&id<=10000,"ID inválido");Cine.texto(p[2],"Título");
                for(int i=0;i<c.registros.size();i++)Cine.exigir(!c.registros.get(i).titulo.equalsIgnoreCase(p[2]),"Título duplicado");
                Cine.exigir(p[3].equals("true")||p[3].equals("false"),"Estado inválido");Cine.exigir(p[4].isEmpty()||p[4].matches("pelicula-[0-9-]+\\.png"),"Nombre de imagen inválido");
                Pelicula peli=new Pelicula(id,p[2]);peli.activa=p[3].equals("true");peli.imagen=p[4];c.registros.insertar(peli);
            }Cine.exigir(fin,"Falta FIN en cartelera");
        }catch(RuntimeException e){throw new IOException("Cartelera dañada: "+e.getMessage(),e);}c.reconstruir();return c;
    }
    public Funcion funcion(String id) {
        for(int i=0;i<funciones.size();i++)if(funciones.get(i).id.equals(id))return funciones.get(i);
        throw new IllegalArgumentException("Función no incluida en cartelera");
    }
    public static boolean asientoValido(String asiento) { return asiento!=null&&asiento.matches("[A-E]([1-9]|10)"); }
    public static boolean disponible(Cine cine,String sala,LocalDateTime horario,String asiento,String excluirFolio) {
        for(int i=0;i<cine.boletos.size();i++) {
            BoletoCine b=cine.boletos.get(i);
            if(b.activo()&&!b.folio10Digitos.equals(excluirFolio)&&b.sala.equals(sala)&&b.horarioFuncion.equals(horario)&&b.asiento.equalsIgnoreCase(asiento))return false;
        }
        return true;
    }
    public BoletoCine registrar(Cine cine,String id,String curp,String rfc,String asiento) {
        Funcion f=funcion(id);Cine.exigir(asientoValido(asiento),"Elija un asiento de A1 a E10");
        return cine.crearBoleto(curp,rfc,f.pelicula,f.horario.toString(),f.sala,asiento,f.tarifa,f.vip,f.tipoSala,f.lentes,f.cargo);
    }
}
