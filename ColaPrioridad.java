package cine.estructuras;

public final class ColaPrioridad<T> implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private static final class Nodo<T> implements java.io.Serializable {
        T dato; int prioridad; Nodo<T> siguiente;
        Nodo(T d, int p) { dato = d; prioridad = p; }
    }
    private Nodo<T> frente;
    private int cantidad;
    public int size() { return cantidad; }
    public boolean vacia() { return frente == null; }
    public void encolar(T dato, int prioridad) {
        if (dato == null || prioridad < 1) throw new IllegalArgumentException("Turno inválido");
        Nodo<T> n = new Nodo<T>(dato, prioridad);
        if (frente == null || prioridad < frente.prioridad) { n.siguiente = frente; frente = n; }
        else {
            Nodo<T> a = frente;
            while (a.siguiente != null && a.siguiente.prioridad <= prioridad) a = a.siguiente;
            n.siguiente = a.siguiente; a.siguiente = n;
        }
        cantidad++;
    }
    public T peek() {
        if (vacia()) throw new IllegalStateException("La fila está vacía");
        return frente.dato;
    }
    public T desencolar() { T d = peek(); frente = frente.siguiente; cantidad--; return d; }
    public T get(int i) {
        if (i < 0 || i >= cantidad) throw new IndexOutOfBoundsException();
        Nodo<T> n = frente; while (i-- > 0) n = n.siguiente; return n.dato;
    }
    public int prioridad(int i) {
        if (i < 0 || i >= cantidad) throw new IndexOutOfBoundsException();
        Nodo<T> n = frente; while (i-- > 0) n = n.siguiente; return n.prioridad;
    }
    public void verificar() {
        Nodo<T> n = frente; int p = 0;
        for (int i = 0; i < cantidad; i++) {
            if (n == null || n.prioridad < p) throw new IllegalStateException("Fila inválida");
            p = n.prioridad; n = n.siguiente;
        }
        if (n != null) throw new IllegalStateException("Fila cíclica");
    }
}
