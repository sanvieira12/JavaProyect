package ort.da.peajes.peajes.controladores;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.ArrayList;
import java.util.List;
import ort.da.peajes.peajes.dto.PropietarioDto;
import ort.da.peajes.peajes.dto.SesionDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.*;
import ort.da.peajes.peajes.observador.Observable;
import ort.da.peajes.peajes.observador.Observador;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.ConexionNavegador;
import ort.da.peajes.peajes.utils.Respuesta;

@RestController 
@RequestMapping("/cambioEstadoPropietario")
@Scope("session")
public class CambioEstadoPropietarioController implements Observador {
    private static final String SESION_KEY = "sesion";

    private String ciSeleccionada;
    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();
    @Autowired private ConexionNavegador navegador;

    @GetMapping(value="/registrarSSE", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter registrarSSE(){ 
        navegador.conectarSSE(); 
        return navegador.getConexionSSE(); 
    }

    @PostMapping("/vistaConectada")
    public List<Respuesta> vistaConectada(HttpSession s){
        fachada.agregarObservador(this);

        List<Respuesta> out = new ArrayList<>();
        out.add(new Respuesta("ok", true));

        if (this.ciSeleccionada != null && !this.ciSeleccionada.isBlank()){
            try{
                PropietarioDto dto = fachada.propietario(this.ciSeleccionada);
                out.add(new Respuesta("propietario", dto));
            } catch (PeajeException ignore){
            }
        }
        return out;
    }

    @PostMapping("/cierreVista")
    public List<Respuesta> cierreVista(HttpSession s){
        fachada.quitarObservador(this);
        return Respuesta.lista(new Respuesta("ok",true));
    }

    @PostMapping("/estados")
    public List<Respuesta> estados(){
        return Respuesta.lista(new Respuesta("estados",
                List.of("HABILITADO","DESHABILITADO","SUSPENDIDO","PENALIZADO")));
    }

    @PostMapping("/buscarPropietario")
    public List<Respuesta> buscar(@RequestParam String ci){
        try{
            PropietarioDto dto = fachada.propietario(ci);
            this.ciSeleccionada = ci; // mantener estado para recarga
            return Respuesta.lista(new Respuesta("propietario", dto));
        }catch (PeajeException e){
            return Respuesta.lista(new Respuesta("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/cambiarEstado")
    public List<Respuesta> cambiar(@RequestParam(required = false) String ci,
                                   @RequestParam String estado){
        try{
            String objetivo = (ci != null && !ci.isBlank()) ? ci : this.ciSeleccionada;
            if (objetivo == null || objetivo.isBlank()) throw new PeajeException("Debe buscar un propietario");

            EstadoPropietario nuevo = toEstado(estado);
            PropietarioDto dto = fachada.cambiarEstado(objetivo, nuevo);

            this.ciSeleccionada = objetivo;

            return Respuesta.lista(
                new Respuesta("propietario", dto),
                new Respuesta("mensaje", "Estado actualizado a " + dto.getEstado())
            );
        }catch (PeajeException e){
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

    private EstadoPropietario toEstado(String s){
        if (s == null) throw new PeajeException("Estado inválido");
        switch (s.trim().toUpperCase()){
            case "HABILITADO": return new Habilitado();
            case "DESHABILITADO": return new Deshabilitado();
            case "SUSPENDIDO": return new Suspendido();
            case "PENALIZADO": return new Penalizado();
            default: throw new PeajeException("Estado inválido");
        }
    }
}
