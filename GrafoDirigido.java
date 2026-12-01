package cine.estructuras;

public final class GrafoDirigido<T> {
    public static final class Vertice<T> {
        public final T dato;
        public Vertice<T> siguiente;
        public Arista<T> aristas;
        private boolean visitado;
        Vertice(T d) { dato = d; }
    }
    public static final class Arista<T> {
        public final Vertice<T> destino;
        public final long peso;
        public Arista<T> siguiente;
        Arista(Vertice<T> d, long p) { destino = d; peso = p; }
    }
    private Vertice<T> primero;
    private int cantidad;
    public Vertice<T> primero() { return primero; }
    public int size() { return cantidad; }
    private Vertice<T> buscar(T d) {
        for (Vertice<T> v = primero; v != null; v = v.siguiente) if (v.dato.equals(d)) return v;
        return null;
    }
    public void agregarVertice(T d) {
        if (buscar(d) != null) return;
        Vertice<T> v = new Vertice<T>(d);
        if (primero == null) primero = v;
        else { Vertice<T> a = primero; while (a.siguiente != null) a = a.siguiente; a.siguiente = v; }
        cantidad++;
    }
    public void conectar(T origen, T destino, long peso) {
        agregarVertice(origen); agregarVertice(destino);
        Vertice<T> a = buscar(origen); Arista<T> e = new Arista<T>(buscar(destino), peso);
        if (a.aristas == null) a.aristas = e;
        else { Arista<T> n = a.aristas; while (n.siguiente != null) n = n.siguiente; n.siguiente = e; }
    }
    private Vertice<T> preparar(T inicio) {
        for (Vertice<T> v = primero; v != null; v = v.siguiente) v.visitado = false;
        Vertice<T> v = buscar(inicio);
        if (v == null) throw new IllegalArgumentException("Folio fuera del grafo seleccionado");
        return v;
    }
    public String bfs(T inicio) {
        Vertice<T> v = preparar(inicio); StringBuilder b = new StringBuilder();
        ColaPrioridad<Vertice<T>> cola = new ColaPrioridad<Vertice<T>>();
        v.visitado = true; cola.encolar(v, 1);
        while (!cola.vacia()) {
            v = cola.desencolar(); b.append(v.dato).append(" → ");
            for (Arista<T> a = v.aristas; a != null; a = a.siguiente)
                if (!a.destino.visitado) { a.destino.visitado = true; cola.encolar(a.destino, 1); }
        }
        return b.append("fin").toString();
    }
    public String dfs(T inicio) { StringBuilder b = new StringBuilder(); dfs(preparar(inicio), b); return b.append("fin").toString(); }
    private void dfs(Vertice<T> v, StringBuilder b) {
        v.visitado = true; b.append(v.dato).append(" → ");
        for (Arista<T> a = v.aristas; a != null; a = a.siguiente) if (!a.destino.visitado) dfs(a.destino, b);
    }
}
