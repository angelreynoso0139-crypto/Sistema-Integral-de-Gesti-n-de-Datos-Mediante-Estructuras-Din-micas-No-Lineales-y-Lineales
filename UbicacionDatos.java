package cine.servicio;

import java.io.File;

/** Carpeta de datos independiente del código y de la carpeta de ejecución. */
public final class UbicacionDatos {
    private UbicacionDatos() { }
    public static File carpeta() {
        String personalizada=System.getProperty("cine.datos");
        if(personalizada!=null&&!personalizada.isBlank())return new File(personalizada).getAbsoluteFile();
        return new File(System.getProperty("user.home"),"Desktop/Proyecto Estructura de datos");
    }
    public static File archivo(boolean demo) {
        return new File(carpeta(),demo?"demo-"+System.currentTimeMillis()+".txt":"cine.txt");
    }
}
