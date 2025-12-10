package ort.da.peajes.peajes.modelo.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Puesto {
    private String nombre;
    private String direccion;
    private final List<Tarifa> tarifas = new ArrayList<>();

    public Puesto(String nombre, String direccion){ this.nombre=nombre; this.direccion=direccion; }

    public String getNombre(){ return nombre; }
    public String getDireccion(){ return direccion; }

    public List<Tarifa> getTarifas(){ return Collections.unmodifiableList(tarifas); }

    public void agregarTarifa(CategoriaVehiculo cat, int monto){
        tarifas.removeIf(t -> t.getCategoria().equals(cat));
        tarifas.add(new Tarifa(cat, monto));
    }

    public Tarifa tarifaPara(CategoriaVehiculo cat){
        return tarifas.stream().filter(t -> t.getCategoria().equals(cat)).findFirst().orElse(null);
    }
}
