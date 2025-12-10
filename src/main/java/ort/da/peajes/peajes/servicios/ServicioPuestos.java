package ort.da.peajes.peajes.servicios;

import ort.da.peajes.peajes.dto.PuestoDto;
import ort.da.peajes.peajes.dto.TarifaDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.*;
import java.util.*;
import java.util.stream.Collectors;

public class ServicioPuestos {

    private static final ServicioPuestos instancia = new ServicioPuestos();
    public static ServicioPuestos getInstancia(){ return instancia; }
    private ServicioPuestos(){}

    private final Map<String, Puesto> puestos = new HashMap<>();
    private final List<CategoriaVehiculo> categorias = new ArrayList<>();
    
    public CategoriaVehiculo categoriaPorNombre(String nombre){
        CategoriaVehiculo probe = new CategoriaVehiculo(nombre);
        return categorias.stream().filter(c -> c.equals(probe)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoría desconocida: " + nombre));
    }

    public List<String> nombresCategorias(){
        return categorias.stream().map(CategoriaVehiculo::getNombre).collect(Collectors.toList());
    }

    public void agregarCategoria(String nombre){
        CategoriaVehiculo c = new CategoriaVehiculo(nombre);
        if(!categorias.contains(c)) categorias.add(c);
    }

   
    public void agregarPuesto(Puesto p){ if(p!=null) puestos.put(p.getNombre(), p); }
    public Puesto buscarPuestoPorNombre(String nombre){ return puestos.get(nombre); }
    public Collection<Puesto> listarPuestos(){ return puestos.values(); }

    
    public Tarifa buscarTarifa(Puesto p, CategoriaVehiculo c){
         return p==null? null : p.tarifaPara(c); }

    
    public void ponerTarifa(String nombrePuesto, String nombreCategoria, int monto){
        Puesto p = puestos.get(nombrePuesto);
        if(p==null) throw new IllegalArgumentException("Puesto inexistente: " + nombrePuesto);
        p.agregarTarifa(categoriaPorNombre(nombreCategoria), monto);
    }
public List<PuestoDto> listarPuestosDto(){
    List<PuestoDto> res = new java.util.ArrayList<>();
    for (Puesto p : listarPuestos()){ 
        res.add(new PuestoDto(p.getNombre(), p.getDireccion()));
    }
    return res;
}
public Puesto buscarPorNombre(String nombre){
    if (nombre == null) return null;
    String buscado = nombre.trim();
    for (Puesto p : listarPuestos()){
        if (p != null && p.getNombre() != null && p.getNombre().equalsIgnoreCase(buscado)){
            return p;
        }
    }
    return null;
}
  public List<TarifaDto> tarifasDePuestoDto(String nombrePuesto){
        if (nombrePuesto == null || nombrePuesto.isBlank()) {
            throw new PeajeException("Debe seleccionar un puesto");
        }
        Puesto p = buscarPorNombre(nombrePuesto);
        if (p == null) {
            throw new PeajeException("No existe el puesto: " + nombrePuesto);
        }
        List<TarifaDto> res = new ArrayList<>();
        for (CategoriaVehiculo cat : categorias) {
            if (cat == null);
            Tarifa t = buscarTarifa(p, cat);
            if (t != null) {
                res.add(new TarifaDto(
                        p.getNombre(),
                        cat.getNombre(),  
                        t.getMonto()      
                ));
            }
        }

        return res;
    }
}
