package ort.da.peajes.peajes.servicios;

import java.time.LocalDateTime;
import java.util.List;

import ort.da.peajes.peajes.dto.NotificacionDto;
import ort.da.peajes.peajes.dto.PropietarioDto;
import ort.da.peajes.peajes.dto.TransitoDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.Bonificacion;
import ort.da.peajes.peajes.modelo.entidades.CategoriaVehiculo;
import ort.da.peajes.peajes.modelo.entidades.Notificacion;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Puesto;
import ort.da.peajes.peajes.modelo.entidades.Tarifa;
import ort.da.peajes.peajes.modelo.entidades.Transito;
import ort.da.peajes.peajes.modelo.entidades.Vehiculo;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;

public class ServicioTransito {

    private static final ServicioTransito instancia = new ServicioTransito();
    public static ServicioTransito getInstancia() { return instancia; }
    private ServicioTransito() {}

    private final ServicioPropietario sProp = ServicioPropietario.getInstancia();
    private final ServicioBonificacion sBon = ServicioBonificacion.getInstancia();
    private final ServicioPuestos sPuestos = ServicioPuestos.getInstancia();

    public TransitoDto emularTransito(String ci, String matricula, String nombrePuesto) {

        Propietario propietario = sProp.buscarPorCi(ci);
        if (propietario == null) {
            throw new PeajeException("no existe el propietario");
        }

        Vehiculo vehiculo = buscarVehiculoDePropietario(propietario, matricula);
        if (vehiculo == null) {
            throw new PeajeException("No existe el vehículo");
        }

        Puesto puesto = sPuestos.buscarPuestoPorNombre(nombrePuesto);
        if (puesto == null) {
            throw new PeajeException("no existe el puesto");
        }

        return procesarTransito(propietario, vehiculo, puesto, LocalDateTime.now());
    }

    public TransitoDto emularTransito(String matricula, String nombrePuesto, LocalDateTime fechaHora) {

        String ci = obtenerCiDeVehiculo(matricula);
        if (ci == null) {
            throw new PeajeException("No existe el vehículo");
        }

        Propietario propietario = sProp.buscarPorCi(ci);
        if (propietario == null) {
            throw new PeajeException("no existe el propietario");
        }

        Vehiculo vehiculo = buscarVehiculoDePropietario(propietario, matricula);
        if (vehiculo == null) {
            throw new PeajeException("No existe el vehículo");
        }

        Puesto puesto = sPuestos.buscarPuestoPorNombre(nombrePuesto);
        if (puesto == null) {
            throw new PeajeException("no existe el puesto");
        }

        LocalDateTime fh = (fechaHora != null ? fechaHora : LocalDateTime.now());
        return procesarTransito(propietario, vehiculo, puesto, fh);
    }

    private TransitoDto procesarTransito(Propietario propietario, Vehiculo vehiculo, Puesto puesto, LocalDateTime fechaHora) {

        boolean puedeTransitar, aplicaBonif, registraNotifs;
        try {
            puedeTransitar = propietario.getEstadoObj().puedeTransitar();
            aplicaBonif    = propietario.getEstadoObj().aplicaBonificaciones();
            registraNotifs = propietario.getEstadoObj().registraNotificaciones();
        } catch (PeajeException e) {
            throw e;
        }

        if (!puedeTransitar) {
            String nom = propietario.getEstado();
            if ("SUSPENDIDO".equalsIgnoreCase(nom)) {
                throw new PeajeException("Propietario suspendido. No puede transitar");
            }
            if ("DESHABILITADO".equalsIgnoreCase(nom)) {
                throw new PeajeException("Propietario deshabilitado. No puede transitar");
            }
            throw new PeajeException("No puede transitar en su estado actual");
        }

        int montoBase = calcularMontoBase(puesto, vehiculo);

        Transito transito = new Transito(fechaHora, puesto, vehiculo, montoBase);

        Bonificacion bonif = aplicaBonif ? obtenerBonificacion(propietario, puesto) : null;
        transito.aplicarBonificacion(bonif, propietario);

        int aPagar = transito.getMontoPagado();
        int saldoActual = propietario.getSaldo();
        if (saldoActual < aPagar) {
            throw new PeajeException("Saldo insuficiente: $" + saldoActual);
        }
        try {
            propietario.debitar(aPagar);
        } catch (Throwable t) {
            propietario.setSaldo(saldoActual - aPagar);
        }

        vehiculo.agregarTransito(transito);

        if (registraNotifs) {
            propietario.notificar(new Notificacion(
                    LocalDateTime.now(),
                    "Pasaste por el puesto " + puesto.getNombre() + " con el vehículo " + vehiculo.getMatricula()
            ));
            try {
                if (propietario.getSaldo() < propietario.getSaldoMinimoAlerta()) {
                    propietario.notificar(new Notificacion(
                            LocalDateTime.now(),
                            "Saldo bajo: $" + propietario.getSaldo() +
                    " Te recomendamos hacer  una recarga" ));
                }
            } catch (Throwable ignore) {
            }
        }

        TransitoDto dto = armarDtoDesdeTransito(transito);
        PropietarioDto pDto = PropietarioDto.from(propietario);
        List<NotificacionDto> notifs = sProp.notificacionesDto(propietario.getCi());

        FachadaPeajes.getInstancia().avisar(List.of(
                new Respuesta("resultadoTransito", dto),
                new Respuesta("propietario", pDto),
                new Respuesta("notificaciones", notifs)
        ));

        return dto;
    }

    public String obtenerCiDeVehiculo(String matricula){
        if (matricula == null || matricula.isBlank()) return null;
        for (Propietario p : sProp.listar()){
            if (p == null) continue;
            boolean tiene = p.getVehiculos().stream()
                    .anyMatch(v -> v != null
                            && v.getMatricula() != null
                            && v.getMatricula().equalsIgnoreCase(matricula));
            if (tiene) return p.getCi();
        }
        return null;
    }

    private Vehiculo buscarVehiculoDePropietario(Propietario p, String matricula){
        if (p == null || matricula == null) return null;
        return p.getVehiculos().stream()
                .filter(v -> v != null
                        && v.getMatricula() != null
                        && v.getMatricula().equalsIgnoreCase(matricula))
                .findFirst()
                .orElse(null);
    }

    private int calcularMontoBase(Puesto puesto, Vehiculo vehiculo){
        if (puesto == null || vehiculo == null) return 0;
        CategoriaVehiculo cat = vehiculo.getCategoria();
        if (cat == null) return 0;
        Tarifa tarifa = puesto.tarifaPara(cat);
        return (tarifa != null ? tarifa.getMonto() : 0);
    }

    private Bonificacion obtenerBonificacion(Propietario propietario, Puesto puesto){
        if (propietario == null || puesto == null) return null;
        return sBon.obtenerBonificacion(propietario.getCi(), puesto.getNombre());
    }

    private TransitoDto armarDtoDesdeTransito(Transito t){
        if (t == null) return null;

        String puestoNombre = (t.getPuesto() != null) ? t.getPuesto().getNombre() : null;
        String mat = (t.getVehiculo() != null) ? t.getVehiculo().getMatricula() : null;

        String categoria = null;
        if (t.getVehiculo() != null && t.getVehiculo().getCategoria() != null){
            categoria = t.getVehiculo().getCategoria().getNombre();
        }

        return new TransitoDto(
                t.getFechaHora(),
                puestoNombre,
                mat,
                categoria,
                t.getMontoBase(),
                t.getBonificacionAplicada(),
                t.getMontoDescuento(),
                t.getMontoPagado()
        );
    }
}
