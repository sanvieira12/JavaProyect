package ort.da.peajes.peajes.controladores;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import ort.da.peajes.peajes.dto.PuestoDto;
import ort.da.peajes.peajes.dto.SesionDto;
import ort.da.peajes.peajes.dto.TarifaDto;
import ort.da.peajes.peajes.dto.TransitoDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.observador.Observable;
import ort.da.peajes.peajes.observador.Observador;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.ConexionNavegador;
import ort.da.peajes.peajes.utils.Respuesta;

@RestController
@RequestMapping("/administradores")
@Scope("session")
public class EmuladorController implements Observador {

    private static final String SESION_KEY = "sesion";
    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();

    @Autowired private ConexionNavegador navegador; 

    @GetMapping(value="/registrarSSE", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter registrarSSE(HttpSession session){
        navegador.conectarSSE();
        return navegador.getConexionSSE();
    }

    @PostMapping("/vistaConectada")
    public List<Respuesta> vistaConectada(HttpSession session) {
        fachada.agregarObservador(this);
        List<PuestoDto> puestos = fachada.listarPuestos();
        SesionDto sesion = (SesionDto) session.getAttribute(SESION_KEY);
        List<Respuesta> out = new ArrayList<>();
        out.add(new Respuesta("cargar_puestos", puestos));
        out.add(new Respuesta("puestos", puestos.stream().map(PuestoDto::getNombre).toList()));
        out.add(new Respuesta("mostrar_admin", sesion));
        return out;
    }

    @PostMapping("/cierreVista")
    public List<Respuesta> cierreVista(HttpSession session){
        fachada.quitarObservador(this);
        return Respuesta.lista(new Respuesta("ok", true));
    }

    @PostMapping("/tarifasPuesto")
    public List<Respuesta> tarifasPuesto(@RequestParam String nombrePuesto) {
        List<TarifaDto> tarifas = fachada.tarifasDePuesto(nombrePuesto);
        return Respuesta.lista(new Respuesta("tarifasPuesto", tarifas));
    }

    @PostMapping("/emularTransito")
    public List<Respuesta> emularTransito(@RequestParam String matricula,
                                          @RequestParam String nombrePuesto,
                                          @RequestParam(required = false) String fechaHora,
                                          @RequestParam(required = false) String ci) {
        try {
            TransitoDto t;
            if (ci != null && !ci.isBlank()) {
                t = fachada.emularTransito(ci, matricula, nombrePuesto);
            } else {
                LocalDateTime fh = (fechaHora != null && !fechaHora.isBlank()) ? parseFechaHora(fechaHora) : LocalDateTime.now();
                t = fachada.emularTransito(matricula, nombrePuesto, fh);
            }
            return Respuesta.lista(new Respuesta("resultadoTransito", t));
        } catch (PeajeException e) {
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
            session.invalidate();
        }
        return List.of(new Respuesta("salirOk", "OK"));
    }

    @Override
    public void actualizar(Object evento, Observable origen) {
        if (evento == null) return;
        if (evento instanceof Respuesta r) navegador.enviarJSON(List.of(r));
        else if (evento instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Respuesta) navegador.enviarJSON(list);
        else navegador.enviarJSON(evento);
    }

    private static LocalDateTime parseFechaHora(String s){
        try { return LocalDateTime.parse(s); }
        catch (DateTimeParseException e) { throw new PeajeException("Fecha/hora inválida (use formato yyyy-MM-dd'T'HH:mm)"); }
    }


}
