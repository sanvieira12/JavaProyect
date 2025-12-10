package ort.da.peajes.peajes.controladores;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.*;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import ort.da.peajes.peajes.dto.*;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.*;
import ort.da.peajes.peajes.observador.Observable;
import ort.da.peajes.peajes.observador.Observador;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.ConexionNavegador;
import ort.da.peajes.peajes.utils.Respuesta;

@RestController
@RequestMapping("/propietarios")
@Scope("session")
public class TableroControlPropietarioController implements Observador {

    private static final String SESION_KEY = "sesion";

    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();

    @Autowired private ConexionNavegador navegador;

    @GetMapping(value="/registrarSSE", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter registrarSSE(HttpSession session){
        validarPropietario(session);
        navegador.conectarSSE();
        return navegador.getConexionSSE();
    }

    @PostMapping("/vistaConectada")
    public List<Respuesta> vistaConectada(HttpSession s){
        validarPropietario(s);
        fachada.agregarObservador(this);
        return Respuesta.lista(new Respuesta("ok", true));
    }

    @PostMapping("/cierreVista")
    public List<Respuesta> cierreVista(HttpSession s){
        validarPropietario(s);
        fachada.quitarObservador(this);
        return Respuesta.lista(new Respuesta("ok", true));
    }

    @PostMapping("/tablero")
    public List<Respuesta> tablero(HttpSession session){
        SesionDto ses = validarPropietario(session);
        Propietario p = fachada.buscarPorCi(ses.getCi());
        if (p == null) throw new PeajeException("no existe el propietario");

        PropietarioDto propDto = PropietarioDto.from(p);
        List<BonificacionDto> bonifs = fachada.bonificacionesDe(ses.getCi());

        List<Map<String,Object>> vehiculos = new ArrayList<>();
        for (Vehiculo v : p.getVehiculos()){
            if (v == null) continue;
            VehiculoDto dto = toVehiculoDto(v);
            int cant = (v.getHistorial()==null) ? 0 : v.getHistorial().size();
            int total = (v.getHistorial()==null) ? 0 : v.getHistorial().stream().mapToInt(Transito::getMontoPagado).sum();
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("matricula", dto != null ? dto.getMatricula() : null);
            row.put("modelo",   dto != null ? dto.getModelo()   : null);
            row.put("color",    dto != null ? dto.getColor()    : null);
            row.put("cantidadTransitos", cant);
            row.put("totalGastado", total);
            vehiculos.add(row);
        }

        List<Transito> hist = p.getVehiculos().stream().filter(Objects::nonNull)
                .flatMap(v -> v.getHistorial().stream()).filter(Objects::nonNull)
                .sorted(Comparator.comparing(Transito::getFechaHora, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
        List<TransitoDto> transitos = hist.stream().map(this::toDto).toList();

        List<NotificacionDto> notifs = p.getNotificaciones().stream()
                .sorted(Comparator.comparing(Notificacion::getFechaHora, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(n -> new NotificacionDto(n.getFechaHora(), n.getMensaje()))
                .toList();

        return Respuesta.lista(
                new Respuesta("propietario", propDto),
                new Respuesta("bonificaciones", bonifs),
                new Respuesta("vehiculos", vehiculos),
                new Respuesta("transitos", transitos),
                new Respuesta("notificaciones", notifs)
        );
    }

    @PostMapping("/borrarNotificaciones")
    public List<Respuesta> borrarNotificaciones(HttpSession session){
        SesionDto ses = validarPropietario(session);
        List<NotificacionDto> actuales = fachada.notificacionesDe(ses.getCi());
        if (actuales == null || actuales.isEmpty()){
            return Respuesta.lista(new Respuesta("mensaje", "No hay notificaciones para borrar"));
        }
        fachada.borrarNotificaciones(ses.getCi());
        return Respuesta.lista(
                new Respuesta("notificaciones", List.of()),
                new Respuesta("mensaje", "Notificaciones borradas")
        );
    }

    @Override
    public void actualizar(Object ev, Observable o){
        if (ev == null) return;
        if (ev instanceof Respuesta r) navegador.enviarJSON(List.of(r));
        else if (ev instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Respuesta) navegador.enviarJSON(list);
        else navegador.enviarJSON(ev);
    }

    private SesionDto validarPropietario(HttpSession session){
        Object o = session.getAttribute(SESION_KEY);
        if (!(o instanceof SesionDto s) || !"PROPIETARIO".equalsIgnoreCase(s.getRol())){
            throw new PeajeException("usuario no autenticado");
        }
        return (SesionDto) o;
    }

    // Mapper entidad -> DTO para no exponer el dominio en la respuesta
    private VehiculoDto toVehiculoDto(Vehiculo v){
        if (v == null) return null;
        String categoria = (v.getCategoria() != null) ? v.getCategoria().getNombre() : null;
        return new VehiculoDto(
                v.getMatricula(),
                v.getModelo(),
                v.getColor(),
                categoria
        );
    }

    private TransitoDto toDto(Transito t){
        if (t == null) return null;
        LocalDateTime fh = t.getFechaHora();
        String puesto = (t.getPuesto() != null) ? t.getPuesto().getNombre() : null;
        String mat    = (t.getVehiculo() != null) ? t.getVehiculo().getMatricula() : null;
        String cat    = (t.getVehiculo() != null && t.getVehiculo().getCategoria() != null)
                ? t.getVehiculo().getCategoria().getNombre() : null;
        int base = t.getMontoBase();
        String bon = t.getBonificacionAplicada();
        int desc = t.getMontoDescuento();
        int pag  = t.getMontoPagado();
        return new TransitoDto(fh, puesto, mat, cat, base, bon, desc, pag);
    }
}
