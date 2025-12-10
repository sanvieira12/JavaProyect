package ort.da.peajes.peajes.modelo.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Vehiculo {
    private String matricula;
    private String modelo;   
    private String color;   
    private CategoriaVehiculo categoria;    
    private Propietario propietario;
    private final List<Transito> historial = new ArrayList<>();

    public String getMatricula(){ return matricula; }
    public void setMatricula(String m){ this.matricula=m; }

    public String getModelo() { return modelo; }           
    public void setModelo(String modelo) { this.modelo = modelo; }  

    public String getColor() { return color; }              
    public void setColor(String color) { this.color = color; }     

    public CategoriaVehiculo getCategoria(){ return categoria; }
    public void setCategoria(CategoriaVehiculo c){ this.categoria=c; }

    public Propietario getPropietario(){ return propietario; }
    public void setPropietario(Propietario p){ this.propietario=p; }

    public List<Transito> getHistorial(){ return Collections.unmodifiableList(historial); }
    public void agregarTransito(Transito t){ if(t!=null) historial.add(t); }
}
