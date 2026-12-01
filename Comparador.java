package cine.estructuras;

public interface Comparador<T> extends java.io.Serializable {
    int comparar(T a, T b);
}
