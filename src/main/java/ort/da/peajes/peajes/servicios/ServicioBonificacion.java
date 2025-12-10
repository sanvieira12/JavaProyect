package ort.da.peajes.peajes.servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.dto.BonificacionDto;
import ort.da.peajes.peajes.dto.PropietarioDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.AsignacionBonificacion;
import ort.da.peajes.peajes.modelo.entidades.Bonificacion;
import ort.da.peajes.peajes.modelo.entidades.Puesto;
import ort.da.peajes.peajes.modelo.entidades.Exonerados;
import ort.da.peajes.peajes.modelo.entidades.Frecuentes;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Trabajadores;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;

public class ServicioBonificacion {

    private static final ServicioBonificacion instancia = new ServicioBonificacion();
    public static ServicioBonificacion getInstancia() { return instancia; }
    private ServicioBonificacion() { }

    private final ServicioPropietario sProp = ServicioPropietario.getInstancia();


    public List<BonificacionDto> bonificacionesDe(String ci) {
        Propietario p = sProp.buscarPorCi(ci);
        if (p == null) throw new PeajeException("no existe el propietario");

        List<BonificacionDto> out = new ArrayList<>();
        for (AsignacionBonificacion ab : p.getBonificaciones()) {
            String puesto = ab.getNombrePuesto();
            String tipo   = ab.getBonificacion() != null ? ab.getBonificacion().nombre() : "Ninguna";
            LocalDateTime f   = ab.getFechaAsignada();
            out.add(new BonificacionDto(puesto, tipo, f));
        }
        return out;
    }

    public Bonificacion obtenerBonificacion(String ci, String nombrePuesto) {
        Propietario p = sProp.buscarPorCi(ci);
        if (p == null) return null;
        return p.bonificacionPara(nombrePuesto); 
    }

    public BonificacionDto asignarBonificacion(String ci, Puesto puesto, String tipo){
    if (ci == null || ci.isBlank()) throw new PeajeException("no existe el propietario");
    if (puesto == null  || puesto.getNombre().isBlank()) throw new PeajeException("Debe especificar un puesto");
    if (tipo == null || tipo.isBlank()) throw new PeajeException("Debe especificar una bonificación");

    Propietario p = sProp.buscarPorCi(ci);
    if (p == null) throw new PeajeException("no existe el propietario");

    if (!p.getEstadoObj().puedeAsignarBonificacion()) {
        throw new PeajeException("El propietario esta deshabilitado. No se pueden asignar bonificaciones");
    }
    String estado = p.getEstado();
    if (estado != null && estado.equalsIgnoreCase("DESHABILITADO")) {
        throw new PeajeException("El propietario esta deshabilitado. No se pueden asignar bonificaciones");
    }

    if (p.tieneBonificacionEn(puesto.getNombre())) {
        throw new PeajeException("Ya tiene una bonificación asignada para ese puesto");
    }

    Bonificacion bonif = crearBonificacion(tipo);

    p.asignarBonificacion(puesto, bonif);

    BonificacionDto dto = new BonificacionDto(puesto.getNombre(), bonif.nombre(), LocalDateTime.now());

    PropietarioDto pDto = sProp.propietarioDto(ci);
    List<BonificacionDto> bonifs = bonificacionesDeDto(ci);
    FachadaPeajes.getInstancia().avisar(List.of(
        new Respuesta("propietario", pDto),
        new Respuesta("asignaciones", bonifs), 
        new Respuesta("mensaje", "Bonificación asignada: " + dto.getTipo() + " en " + dto.getPuestoNombre())
    ));

    return dto;
}



    public List<String> listarTiposBonificacion(){
        return List.of("EXONERADOS","FRECUENTES","TRABAJADORES");
    }

    public List<BonificacionDto> bonificacionesDeDto(String ci){
        return bonificacionesDe(ci);
    }


    private Bonificacion crearBonificacion(String tipo) {
        String t = (tipo==null? "" : tipo.trim().toUpperCase());
        switch (t) {
            case "EXONERADOS":   return new Exonerados();
            case "FRECUENTES":   return new Frecuentes();
            case "TRABAJADORES": return new Trabajadores();
            default: throw new PeajeException("Debe especificar una bonificación"); 
        }
    }

}
