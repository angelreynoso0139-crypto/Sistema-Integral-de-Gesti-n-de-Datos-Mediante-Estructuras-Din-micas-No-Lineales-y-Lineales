package cine.estructuras;

public final class ListaCircular<T> implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private static final class Nodo<T> implements java.io.Serializable {
        T dato; Nodo<T> siguiente;
        Nodo(T dato) { this.dato = dato; }
    }
    private Nodo<T> cabeza;
    private int cantidad;
    private final Comparador<T> comparador;
    public ListaCircular(Comparador<T> comparador) { this.comparador = comparador; }
    public int size() { return cantidad; }
    public boolean vacia() { return cantidad == 0; }
    public T get(int indice) {
        if (indice < 0 || indice >= cantidad) throw new IndexOutOfBoundsException("Índice fuera de la lista");
        Nodo<T> n = cabeza;
        for (int i = 0; i < indice; i++) n = n.siguiente;
        return n.dato;
    }
    public T ciclico(int indice) {
        if (vacia()) throw new IllegalStateException("Lista vacía");
        return get(Math.floorMod(indice, cantidad));
    }
    public void insertar(T dato) {
        if (dato == null) throw new IllegalArgumentException("Dato nulo");
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (cabeza == null) { cabeza = nuevo; nuevo.siguiente = nuevo; cantidad++; return; }
        Nodo<T> actual = cabeza, anterior = null;
        do {
            int cmp = comparador.comparar(dato, actual.dato);
            if (cmp == 0) throw new IllegalArgumentException("Clave duplicada");
            if (cmp < 0) break;
            anterior = actual; actual = actual.siguiente;
        } while (actual != cabeza);
        if (anterior == null) {
            Nodo<T> ultimo = cabeza;
            while (ultimo.siguiente != cabeza) ultimo = ultimo.siguiente;
            nuevo.siguiente = cabeza; ultimo.siguiente = nuevo; cabeza = nuevo;
        } else { nuevo.siguiente = actual; anterior.siguiente = nuevo; }
        cantidad++;
    }
    public void eliminar(T dato) {
        if (vacia()) throw new IllegalStateException("Lista vacía");
        Nodo<T> anterior = cabeza;
        while (anterior.siguiente != cabeza) anterior = anterior.siguiente;
        Nodo<T> actual = cabeza;
        for (int i = 0; i < cantidad; i++) {
            if (comparador.comparar(dato, actual.dato) == 0) {
                if (cantidad == 1) cabeza = null;
                else { anterior.siguiente = actual.siguiente; if (actual == cabeza) cabeza = actual.siguiente; }
                cantidad--; return;
            }
            anterior = actual; actual = actual.siguiente;
        }
        throw new IllegalArgumentException("Registro no encontrado");
    }
    public void verificar() {
        if (cantidad == 0) { if (cabeza != null) throw new IllegalStateException("Cabeza inválida"); return; }
        if (cabeza == null) throw new IllegalStateException("Cabeza ausente");
        Nodo<T> n = cabeza;
        for (int i = 0; i < cantidad; i++) {
            if (n == null || (i > 0 && n == cabeza)) throw new IllegalStateException("Circularidad inválida");
            if (i < cantidad - 1 && (n.siguiente == null || comparador.comparar(n.dato, n.siguiente.dato) >= 0))
                throw new IllegalStateException("Orden inválido");
            n = n.siguiente;
        }
        if (n != cabeza) throw new IllegalStateException("El último nodo no enlaza al primero");
    }
}
