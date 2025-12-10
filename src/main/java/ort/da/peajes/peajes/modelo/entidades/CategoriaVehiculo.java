package ort.da.peajes.peajes.modelo.entidades;

import java.util.Objects;


public class CategoriaVehiculo {
    private final String nombre;

    public CategoriaVehiculo(String nombre){
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("nombre vacío");
        this.nombre = normalizar(nombre);
    }
    public String getNombre(){ return nombre; }

    
    @Override public boolean equals(Object o){
        if(this==o) return true;
        if(!(o instanceof CategoriaVehiculo that)) return false;
        return nombre.equals(that.nombre);
    }
    @Override public int hashCode(){ return Objects.hash(nombre); }
    @Override public String toString(){ return nombre; }

    private static String normalizar(String s){
        return java.text.Normalizer
                .normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}","")
                .trim()
                .toUpperCase(); 
    }
}
