package ort.da.peajes.peajes.servicios.fachada;

import java.time.LocalDateTime;
import java.util.List;
import ort.da.peajes.peajes.dto.*;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.EstadoPropietario;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Puesto;
import ort.da.peajes.peajes.modelo.entidades.Sesion;
import ort.da.peajes.peajes.observador.Observable; 
import ort.da.peajes.peajes.servicios.*;
import ort.da.peajes.peajes.utils.Respuesta; 

public final class FachadaPeajes extends Observable {

    private static FachadaPeajes instancia;
    public static synchronized FachadaPeajes getInstancia() {
        if (instancia == null) instancia = new FachadaPeajes();
        return instancia;
    }
    private FachadaPeajes() { }

    private final ServicioUsuarios servicioUsuarios         = ServicioUsuarios.getInstancia();
    private final ServicioPropietario servicioPropietarios  = ServicioPropietario.getInstancia();
    private final ServicioPuestos servicioPuestos           = ServicioPuestos.getInstancia();
    private final ServicioBonificacion servicioBonificaciones = ServicioBonificacion.getInstancia();
    private final ServicioTransito servicioTransitos        = ServicioTransito.getInstancia();

    public enum Eventos {
        TRANSITO_REGISTRADO,
        BONIFICACION_ASIGNADA,
        ESTADO_PROPIETARIO_CAMBIADO,
        NOTIFICACIONES_CAMBIADAS,
        nuevoUsuarioConectado,
        usuarioDesconectado
    }

    public SesionDto loginAdministrador(String usuario, String contrasenia) throws PeajeException {
        return servicioUsuarios.autenticarAdminYCrearSesion(usuario, contrasenia);
    }
    public SesionDto loginPropietario(String ci, String pass) throws PeajeException {
        return servicioUsuarios.autenticarPropietarioYCrearSesion(ci, pass);
    }
    public void logoutAdministrador(String ci) { servicioUsuarios.logoutAdmin(ci); }
    public void logout(Sesion s) { servicioUsuarios.logout(s);}

    public List<PuestoDto> listarPuestos() { return servicioPuestos.listarPuestosDto(); }
    public List<String> listarTiposBonificacion() { return servicioBonificaciones.listarTiposBonificacion(); }
    public List<String> listarEstados() { return servicioPropietarios.listarEstados(); }
    public List<TarifaDto> tarifasDePuesto(String nombrePuesto) { return servicioPuestos.tarifasDePuestoDto(nombrePuesto); }

    public PropietarioDto propietario(String ci){ return servicioPropietarios.propietarioDto(ci); }
    public List<BonificacionDto> bonificacionesDe(String ci){ return servicioBonificaciones.bonificacionesDeDto(ci); }
    public List<NotificacionDto> notificacionesDe(String ci){ return servicioPropietarios.notificacionesDto(ci); }
    public List<TransitoDto> transitosDe(String ci){ return servicioPropietarios.transitosDto(ci); }
    public List<java.util.Map<String,Object>> vehiculosResumen(String ci){ return servicioPropietarios.vehiculosResumenDto(ci); }

    public BonificacionDto asignarBonificacion(String ci, String nombrePuesto, String tipo){
        Puesto p = servicioPuestos.buscarPorNombre(nombrePuesto);
        BonificacionDto b = servicioBonificaciones.asignarBonificacion(ci, p, tipo);
        avisar(Respuesta.lista(new Respuesta("refrescarBonifs", true)));
        avisar(Respuesta.lista(new Respuesta("notificaciones", servicioPropietarios.notificacionesDto(ci))));
        return b;
    }

    public PropietarioDto cambiarEstado(String ci, EstadoPropietario estado) throws PeajeException {
        PropietarioDto dto = servicioPropietarios.cambiarEstadoYDevolverDto(ci, estado);
        avisar(Respuesta.lista(new Respuesta("refrescarEstado", true)));
        avisar(Respuesta.lista(new Respuesta("notificaciones", servicioPropietarios.notificacionesDto(ci))));
        return dto;
    }

    public TransitoDto emularTransito(String ci, String matricula, String nombrePuesto) throws PeajeException {
        TransitoDto t = servicioTransitos.emularTransito(ci, matricula, nombrePuesto);
        avisar(Respuesta.lista(new Respuesta("refrescarMonitor", true)));
        avisar(Respuesta.lista(new Respuesta("notificaciones", servicioPropietarios.notificacionesDto(ci))));
        return t;
    }

    public TransitoDto emularTransito(String matricula, String nombrePuesto, LocalDateTime fechaHora) throws PeajeException {
        TransitoDto t = servicioTransitos.emularTransito(matricula, nombrePuesto, fechaHora);
        avisar(Respuesta.lista(new Respuesta("refrescarMonitor", true)));
        return t;
    }

    public void borrarNotificaciones(String ci) throws PeajeException {
        servicioPropietarios.borrarNotificaciones(ci);
        avisar(Respuesta.lista(
            new Respuesta("notificaciones", List.of()),
            new Respuesta("mensaje","Notificaciones borradas")
        ));
    }
 public Propietario buscarPorCi(String ci) {
        return servicioPropietarios.buscarPorCi(ci);
    }
   
}
