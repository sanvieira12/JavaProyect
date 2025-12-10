package ort.da.peajes.peajes.controladores;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import ort.da.peajes.peajes.dto.*;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.observador.Observable;
import ort.da.peajes.peajes.observador.Observador;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.ConexionNavegador;
import ort.da.peajes.peajes.utils.Respuesta;
import ort.da.peajes.peajes.modelo.entidades.*;

@RestController
@RequestMapping("/asignarBonificacion")
@Scope("session")
public class AsignarBonificacionController implements Observador {
    private static final String SESION_KEY = "sesion";

    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();
    @Autowired private ConexionNavegador navegador;

    private String ciSeleccionada;

    @GetMapping(value="/registrarSSE", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter registrarSSE() {
        navegador.conectarSSE();
        return navegador.getConexionSSE();
    }

    @PostMapping("/vistaConectada")
    public List<Respuesta> vistaConectada(HttpSession s){
        fachada.agregarObservador(this);

        List<Respuesta> out = new ArrayList<>();
        List<String> bonis  = fachada.listarTiposBonificacion();
        List<String> puestos = fachada.listarPuestos().stream().map(PuestoDto::getNombre).toList();
        out.add(new Respuesta("bonificaciones", bonis));
        out.add(new Respuesta("puestos", puestos));

        if (ciSeleccionada != null && !ciSeleccionada.isBlank()) {
            try {
                var dto   = fachada.propietario(ciSeleccionada);
                var asign = fachada.bonificacionesDe(ciSeleccionada);
                out.add(new Respuesta("propietario", dto));
                out.add(new Respuesta("asignaciones", asign));
            } catch (PeajeException ignore) {
            }
        }

        return out;
    }

    @PostMapping("/cierreVista")
    public List<Respuesta> cierreVista(HttpSession s){
        fachada.quitarObservador(this);
        return Respuesta.lista(new Respuesta("ok",true));
    }

    @PostMapping("/bonificaciones")
    public List<Respuesta> tiposBonificacion(){
        return Respuesta.lista(new Respuesta("bonificaciones", fachada.listarTiposBonificacion()));
    }

    @PostMapping("/puestos")
    public List<Respuesta> puestos(){
        List<PuestoDto> dtos = fachada.listarPuestos();
        List<String> nombres = dtos.stream().map(PuestoDto::getNombre).toList();
        return Respuesta.lista(new Respuesta("puestos", nombres));
    }

    @PostMapping("/buscarPropietario")
    public List<Respuesta> buscarPropietario(@RequestParam String ci){
        try{
            this.ciSeleccionada = ci;

            var dto   = fachada.propietario(ci);
            var asign = fachada.bonificacionesDe(ci);
            return Respuesta.lista(
                new Respuesta("propietario", dto),
                new Respuesta("asignaciones", asign)
            );
        } catch (PeajeException e){
            return Respuesta.lista(new Respuesta("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/asignar")
    public List<Respuesta> asignar(HttpSession s,
                                   @RequestParam String ci,
                                   @RequestParam(name="nombrePuesto") String nombrePuesto,
                                   @RequestParam String tipo){
        try{
            if (ci == null || ci.isBlank())
                return Respuesta.lista(new Respuesta("mensaje", "Debe ingresar CI"));
            if (nombrePuesto == null || nombrePuesto.isBlank())
                return Respuesta.lista(new Respuesta("mensaje", "debe seleccionan puesto "));
            if (tipo == null || tipo.isBlank())
                return Respuesta.lista(new Respuesta("mensaje", "Debe seleccionar un tipo de bonificacion "));

            this.ciSeleccionada = ci;

            BonificacionDto b = fachada.asignarBonificacion(ci, nombrePuesto, tipo);

            try {
                Propietario prop = fachada.buscarPorCi(ci);
                if (prop != null) {
                    prop.notificar(new Notificacion(
                        LocalDateTime.now(),
                        "Se te asignó la bonificación " + tipo + " para el puesto " + nombrePuesto
                    ));
                    FachadaPeajes.getInstancia().avisar(List.of(
                        new Respuesta("notificaciones", fachada.notificacionesDe(ci))
                    ));
                }
            } catch (Exception ignore) { }

            PropietarioDto p = fachada.propietario(ci);
            var asignaciones = fachada.bonificacionesDe(ci);

            return Respuesta.lista(
                new Respuesta("propietario", p),
                new Respuesta("asignaciones", asignaciones),
                new Respuesta("mensaje", "Bonificación asignada: " + b.getTipo() + " en " + b.getPuestoNombre())
            );

        } catch (PeajeException e){
            return Respuesta.lista(new Respuesta("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/salir")
    public List<Respuesta> salir(HttpSession session) {
        try {
            Object o = session.getAttribute(SESION_KEY);
            if (o instanceof SesionDto s && "ADMIN".equals(s.getRol())) {
                fachada.logoutAdministrador(s.getCi());
            }
        } finally {
            fachada.quitarObservador(this);
            try { session.invalidate(); } catch (Throwable ignore) {}
        }
        return List.of(
            new Respuesta("salirOk", "OK"),
            new Respuesta("redirigir", "/peajes/loginAdmin.html")
        );
    }

    @Override
    public void actualizar(Object ev, Observable o){
        if (ev == null) return;
        if (ev instanceof Respuesta r) navegador.enviarJSON(List.of(r));
        else if (ev instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Respuesta) navegador.enviarJSON(list);
        else navegador.enviarJSON(ev);
    }
}
