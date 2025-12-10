package ort.da.peajes.peajes.servicios;

import java.time.LocalDateTime;
import java.util.*;

import ort.da.peajes.peajes.dto.NotificacionDto;
import ort.da.peajes.peajes.dto.PropietarioDto;
import ort.da.peajes.peajes.dto.TransitoDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.EstadoPropietario;
import ort.da.peajes.peajes.modelo.entidades.Notificacion;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Transito;
import ort.da.peajes.peajes.modelo.entidades.Vehiculo;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;


public class ServicioPropietario {

  
    private static ServicioPropietario instancia;
    public static ServicioPropietario getInstancia() {
        if (instancia == null) instancia = new ServicioPropietario();
        return instancia;
    }
    private ServicioPropietario() { }


    private List<Propietario> propietarios = new ArrayList<>();

 public List<String> listarEstados() {
        ArrayList<String> estados = new ArrayList<String>();
        estados.add("HABILITADO");
        estados.add("DESHABILITADO");
        estados.add("SUSPENDIDO");
        estados.add("PENALIZADO");
        return estados;
    }

    public void agregarPropietario(Propietario p) {
        if (p == null || p.getCi() == null || p.getCi().isBlank()) return;
        if (buscarPorCi(p.getCi()) == null) {
            propietarios.add(p);
        }
    }

    public Propietario buscarPorCi(String ci) {
        if (ci == null) return null;
        for (Propietario p : propietarios) {
            if (p != null && p.getCi() != null && p.getCi().equalsIgnoreCase(ci)) {
                return p;
            }
        }
        return null;
    }

    /** Lista inmodificable (no exponer colección interna). */
    public List<Propietario> listar() {
        return Collections.unmodifiableList(propietarios);
    }

    public void agregarVehiculo(String ci, Vehiculo v) {
        Propietario p = buscarPorCi(ci);
        if (p != null) p.agregarVehiculo(v);
    }

    /**
     * Borra notificaciones del propietario y AVISA a las vistas (SSE).
     */
    public void borrarNotificaciones(String ci) {
        Propietario p = buscarPorCi(ci);
        if (p != null) {
            p.borrarNotificaciones();
            FachadaPeajes.getInstancia().avisar(List.of(
                new Respuesta("notificaciones", List.of()),
                new Respuesta("mensaje", "Notificaciones borradas")
            ));
        }
    }


   public Propietario cambiarEstado(String ci, EstadoPropietario nuevoEstado) {
    if (ci == null || ci.isBlank()) throw new PeajeException("Debe especificar cédula");
    if (nuevoEstado == null) throw new PeajeException("Estado inválido");

    Propietario p = buscarPorCi(ci);
    if (p == null) throw new PeajeException("No existe el propietario");

    
    String nombreActual = p.getEstado(); 
    String nombreNuevo;
    try {
        nombreNuevo = nuevoEstado.nombre();
    } catch (Throwable t) {
        nombreNuevo = nuevoEstado.getClass().getSimpleName();
    }

    if (nombreActual != null && nombreNuevo != null && nombreActual.equalsIgnoreCase(nombreNuevo)) {
        throw new PeajeException("el estado ya fue cambiado");
    }

    p.setEstado(nuevoEstado);
    p.notificar(new Notificacion(
        LocalDateTime.now(),
        "Se ha cambiado tu estado. Tu estado actual es " + nombreNuevo
    ));

    return p;
}




    
    public Vehiculo buscarVehiculoPorMatricula(String matricula) {
        if (matricula == null || matricula.isBlank()) return null;
        for (Propietario p : propietarios) {
            if (p == null) continue;
            for (Vehiculo v : p.getVehiculos()) {
                if (v != null && v.getMatricula() != null &&
                        v.getMatricula().equalsIgnoreCase(matricula)) {
                    return v;
                }
            }
        }
        return null;
    }

    public PropietarioDto propietarioDto(String ci) {
        Propietario p = buscarPorCi(ci);
        if (p == null) throw new PeajeException("no existe el propietario");
        return PropietarioDto.from(p);
    }

    public PropietarioDto cambiarEstadoYDevolverDto(String ci, EstadoPropietario estado) {
        Propietario p = cambiarEstado(ci, estado);
        PropietarioDto dto = PropietarioDto.from(p);
        List<NotificacionDto> notifs = notificacionesDto(ci);
        FachadaPeajes.getInstancia().avisar(List.of(
            new Respuesta("propietario", dto),
            new Respuesta("notificaciones", notifs),
            new Respuesta("mensaje", "Estado actualizado a " + dto.getEstado())
        ));
        return dto;
    }

    public List<NotificacionDto> notificacionesDto(String ci) {
        Propietario p = buscarPorCi(ci);
        List<NotificacionDto> out = new ArrayList<>();
        if (p != null) {
            p.getNotificaciones().stream()
                .sorted(Comparator.comparing(
                        Notificacion::getFechaHora,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed())
                .forEach(n -> out.add(new NotificacionDto(n.getFechaHora(), n.getMensaje())));
        }
        return out;
    }

    public List<TransitoDto> transitosDto(String ci) {
        Propietario p = buscarPorCi(ci);
        List<TransitoDto> out = new ArrayList<>();
        if (p != null) {
            p.getVehiculos().stream().filter(Objects::nonNull)
                .flatMap(v -> v.getHistorial().stream())
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(
                        Transito::getFechaHora,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed())
                .forEach(t -> out.add(new TransitoDto(
                        t.getFechaHora(),
                        t.getPuesto()!=null ? t.getPuesto().getNombre() : null,
                        t.getVehiculo()!=null ? t.getVehiculo().getMatricula() : null,
                        (t.getVehiculo()!=null && t.getVehiculo().getCategoria()!=null)
                                ? String.valueOf(t.getVehiculo().getCategoria().getNombre()) : null,
                        t.getMontoBase(),
                        t.getBonificacionAplicada(),
                        t.getMontoDescuento(),
                        t.getMontoPagado()
                )));
        }
        return out;
    }

    public List<Map<String,Object>> vehiculosResumenDto(String ci) {
        Propietario p = buscarPorCi(ci);
        List<Map<String,Object>> out = new ArrayList<>();
        if (p != null) {
            for (Vehiculo v : p.getVehiculos()) {
                if (v == null) continue;
                int cant = v.getHistorial()==null ? 0 : v.getHistorial().size();
                int total = v.getHistorial()==null ? 0 :
                        v.getHistorial().stream().mapToInt(Transito::getMontoPagado).sum();
                Map<String,Object> row = new LinkedHashMap<>();
                row.put("matricula", v.getMatricula());
                row.put("modelo",  tryGetString(v, "getModelo"));
                row.put("color",   tryGetString(v, "getColor"));
                row.put("cantidadTransitos", cant);
                row.put("totalGastado", total);
                out.add(row);
            }
        }
        return out;
    }


    private static String tryGetString(Object target, String method) {
        if (target == null) return null;
        try { return String.valueOf(target.getClass().getMethod(method).invoke(target)); }
        catch (Throwable t) { return null; }
    }

    
}
