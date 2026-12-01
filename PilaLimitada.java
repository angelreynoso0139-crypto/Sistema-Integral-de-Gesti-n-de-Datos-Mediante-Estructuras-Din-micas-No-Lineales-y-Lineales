package cine.estructuras;

public final class PilaLimitada<T> implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private static final class Nodo<T> implements java.io.Serializable {
        T dato; Nodo<T> siguiente;
        Nodo(T d, Nodo<T> s) { dato = d; siguiente = s; }
    }
    private Nodo<T> cima;
    private int cantidad;
    private final int limite;
    public PilaLimitada(int limite) {
        if (limite < 1) throw new IllegalArgumentException("Límite inválido");
        this.limite = limite;
    }
    public int size() { return cantidad; }
    public boolean vacia() { return cima == null; }
    public void push(T d) {
        cima = new Nodo<T>(d, cima); cantidad++;
        if (cantidad > limite) {
            Nodo<T> n = cima; for (int i = 1; i < limite; i++) n = n.siguiente;
            n.siguiente = null; cantidad = limite;
        }
    }
    public T peek() { if (vacia()) throw new IllegalStateException("No hay movimientos reversibles"); return cima.dato; }
    public T pop() { T d = peek(); cima = cima.siguiente; cantidad--; return d; }
    public T get(int i) {
        if (i < 0 || i >= cantidad) throw new IndexOutOfBoundsException();
        Nodo<T> n = cima; while (i-- > 0) n = n.siguiente; return n.dato;
    }
    public void verificar() {
        if (cantidad < 0 || cantidad > limite) throw new IllegalStateException("Límite de pila inválido");
        Nodo<T> n = cima;
        for (int i = 0; i < cantidad; i++) { if (n == null) throw new IllegalStateException("Pila incompleta"); n = n.siguiente; }
        if (n != null) throw new IllegalStateException("Pila inválida");
    }
}
