package cine.estructuras;

public final class ArbolBST<T> {
    public static final class Nodo<T> {
        public final T dato;
        public Nodo<T> izquierda, derecha;
        Nodo(T d) { dato = d; }
    }
    private Nodo<T> raiz;
    private final Comparador<T> comparador;
    public ArbolBST(Comparador<T> c) { comparador = c; }
    public Nodo<T> raiz() { return raiz; }
    public void insertar(T d) {
        if (raiz == null) { raiz = new Nodo<T>(d); return; }
        Nodo<T> n = raiz;
        while (true) {
            int cmp = comparador.comparar(d, n.dato);
            if (cmp == 0) throw new IllegalArgumentException("Clave duplicada en árbol");
            if (cmp < 0) { if (n.izquierda == null) { n.izquierda = new Nodo<T>(d); return; } n = n.izquierda; }
            else { if (n.derecha == null) { n.derecha = new Nodo<T>(d); return; } n = n.derecha; }
        }
    }
    public String recorrer(int orden) {
        if (orden < 0 || orden > 2) throw new IllegalArgumentException("Orden inválido");
        StringBuilder b = new StringBuilder(); recorrer(raiz, orden, b); return b.toString();
    }
    private void recorrer(Nodo<T> n, int o, StringBuilder b) {
        if (n == null) return;
        if (o == 1) b.append(n.dato).append('\n');
        recorrer(n.izquierda, o, b);
        if (o == 0) b.append(n.dato).append('\n');
        recorrer(n.derecha, o, b);
        if (o == 2) b.append(n.dato).append('\n');
    }
}
