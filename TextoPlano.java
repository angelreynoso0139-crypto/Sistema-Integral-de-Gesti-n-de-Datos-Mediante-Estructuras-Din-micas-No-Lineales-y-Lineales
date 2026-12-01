package cine.servicio;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** TSV UTF-8 legible, con escapes de tabulación, salto y barra. */
public final class TextoPlano {
    private TextoPlano(){}
    public static String fila(String... valores){
        StringBuilder b=new StringBuilder();
        for(int i=0;i<valores.length;i++){if(i>0)b.append('\t');b.append(valores[i].replace("\\","\\\\").replace("\t","\\t").replace("\n","\\n").replace("\r","\\r"));}
        return b.append('\n').toString();
    }
    public static String[] campos(String linea){
        String[] partes=linea.split("\t",-1);
        for(int i=0;i<partes.length;i++){
            StringBuilder b=new StringBuilder();String p=partes[i];
            for(int j=0;j<p.length();j++){
                char c=p.charAt(j);if(c=='\\'){
                    if(++j>=p.length())throw new IllegalArgumentException("Escape incompleto");
                    c=p.charAt(j);switch(c){case 't':b.append('\t');break;case 'n':b.append('\n');break;case 'r':b.append('\r');break;case '\\':b.append('\\');break;default:throw new IllegalArgumentException("Escape inválido");}
                }else b.append(c);
            }partes[i]=b.toString();
        }return partes;
    }
    public static BufferedReader lector(File f)throws IOException{return new BufferedReader(new InputStreamReader(new FileInputStream(f),StandardCharsets.UTF_8));}
    public static void guardar(File f,String texto)throws IOException{
        File destino=f.getAbsoluteFile(),carpeta=destino.getParentFile();
        if(!carpeta.isDirectory()&&!carpeta.mkdirs())throw new IOException("No se pudo crear "+carpeta);
        File temporal=new File(destino+".tmp"),respaldo=new File(destino+".bak");
        try(FileOutputStream out=new FileOutputStream(temporal)){out.write(texto.getBytes(StandardCharsets.UTF_8));out.getFD().sync();}
        if(destino.exists())Files.copy(destino.toPath(),respaldo.toPath(),StandardCopyOption.REPLACE_EXISTING);
        try{Files.move(temporal.toPath(),destino.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        catch(java.nio.file.AtomicMoveNotSupportedException e){Files.move(temporal.toPath(),destino.toPath(),StandardCopyOption.REPLACE_EXISTING);}
    }
}
