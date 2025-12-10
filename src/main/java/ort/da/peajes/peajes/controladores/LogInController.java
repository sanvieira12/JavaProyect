package ort.da.peajes.peajes.controladores;

import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.List;

import ort.da.peajes.peajes.dto.SesionDto;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;

@RestController
@RequestMapping("/acceso")
public class LogInController {

    private static final String SESION_KEY = "sesion";
    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();

    @PostMapping("/loginAdmin")
    public List<Respuesta> loginAdmin(@RequestParam String ci,
                                      @RequestParam String pass,
                                      HttpSession session) {
        SesionDto sesion = fachada.loginAdministrador(ci, pass);
        session.setAttribute(SESION_KEY, sesion);
        return Respuesta.lista(new Respuesta("loginExitoso", "emulador.html"),
                               new Respuesta("sesion", sesion),
                               new Respuesta("mensaje", "Bienvenido"));
    }

    @PostMapping("/loginPropietario")
    public List<Respuesta> loginPropietario(@RequestParam String ci,
                                            @RequestParam String pass,
                                            HttpSession session) {
        SesionDto sesion = fachada.loginPropietario(ci, pass);
        session.setAttribute(SESION_KEY, sesion);
        return Respuesta.lista(
            new Respuesta("loginExitoso", "TableroControlPropietario.html"),
            new Respuesta("sesion", sesion),
            new Respuesta("mensaje", "Bienvenido")
        );
    }

    @PostMapping("/logoutPropietario")
    public List<Respuesta> logoutPropietario(HttpSession sesionHttp) {
        fachada.logout(null); 
        sesionHttp.invalidate();
        return Respuesta.lista(new Respuesta("usuarioNoAutenticado","loginPropietario.html"));
    }
}
