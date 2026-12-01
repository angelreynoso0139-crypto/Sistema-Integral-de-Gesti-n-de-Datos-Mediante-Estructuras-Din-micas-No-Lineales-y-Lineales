package cine.servicio;

import java.io.*;

/** Texto legible para nuevos guardados; lector binario solo para migrar versiones previas. */
public final class ArchivoCine {
    private ArchivoCine() { }
    public static Cine cargar(File archivo) throws IOException {
        if(!archivo.exists()) {
            if(new File(archivo+".bak").exists())throw new IOException("Falta el archivo principal; restaure su .bak antes de iniciar");
            return new Cine();
        }
        try(InputStream prueba=new FileInputStream(archivo)){
            if(prueba.read()!=0xac||prueba.read()!=0xed)return ArchivoTextoCine.cargar(archivo);
        }
        try(ObjectInputStream in=new ObjectInputStream(new BufferedInputStream(new FileInputStream(archivo)))) {
            in.setObjectInputFilter(info -> {
                if(info.depth()>400 || info.references()>200000 || info.streamBytes()>20000000) return ObjectInputFilter.Status.REJECTED;
                Class<?> c=info.serialClass();
                if(c==null) return ObjectInputFilter.Status.UNDECIDED;
                while(c.isArray()) c=c.getComponentType();
                String n=c.getName();
                return c.isPrimitive() || n.startsWith("cine.") || n.startsWith("java.lang.") || n.startsWith("java.time.")
                    ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
            });
            if(!"CINE-1".equals(in.readUTF())) throw new IOException("Versión del archivo no compatible");
            Object o=in.readObject();
            if(!(o instanceof Cine)) throw new IOException("Archivo de cine inválido");
            Cine c=(Cine)o; c.verificar(); return c;
        } catch(ClassNotFoundException | RuntimeException e) { throw new IOException("No se puede leer el archivo: " + e.getMessage(),e); }
    }
    public static void guardar(Cine cine, File archivo) throws IOException {
        ArchivoTextoCine.guardar(cine,archivo);
    }
}
