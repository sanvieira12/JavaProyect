package ort.da.peajes.peajes.servicios;
import java.util.ArrayList;
import java.util.*;

import ort.da.peajes.peajes.dto.PropietarioDto;
import ort.da.peajes.peajes.dto.SesionDto;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.Administrador;
import ort.da.peajes.peajes.modelo.entidades.Deshabilitado;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Sesion;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;

public class ServicioUsuarios {

    private static final ServicioUsuarios instancia = new ServicioUsuarios();
    public static ServicioUsuarios getInstancia() { return instancia; }
    private ArrayList<Sesion> sesiones = new ArrayList();
    private ServicioUsuarios() { }

    private final ServicioPropietario servicioPropietario = ServicioPropietario.getInstancia();

    private final Map<String, Administrador> adminsPorCi = new HashMap<>();
    private final Set<String> adminsLogueados = new HashSet<>();

    public void agregarAdmin(Administrador admin) {
        if (admin == null || admin.getCi() == null) return;
        adminsPorCi.put(admin.getCi(), admin);
    }

    public Administrador autenticarAdmin(String ci, String pass) {
        Administrador a = adminsPorCi.get(ci);
        if (a == null || a.getPassword() == null || !a.getPassword().equals(pass)) {
            throw new PeajeException("Acceso denegado");
        }
        if (adminsLogueados.contains(ci)) {
            throw new PeajeException("Ud. Ya está logueado");
        }
        adminsLogueados.add(ci);
        return a;
    }

    public void logoutAdmin(String ci) {
        if (ci != null) adminsLogueados.remove(ci);
    }

    public boolean loginPropietario(String ci, String pass) {
        Propietario p = servicioPropietario.buscarPorCi(ci);
        return p != null && pass != null && pass.equals(p.getPassword());
    }

    public Propietario autenticarPropietario(String ci, String pass) {
        Propietario p = servicioPropietario.buscarPorCi(ci);
        if (p == null || p.getPassword() == null || !p.getPassword().equals(pass)) {
            throw new PeajeException("Acceso denegado");
        }
        if (p.getEstadoObj() instanceof Deshabilitado) {
            throw new PeajeException("Usuario deshabilitado, no puede ingresar al sistema");
        }
        return p;
    }
public void logout(Sesion s){
        sesiones.remove(s);
        FachadaPeajes.getInstancia().avisar(FachadaPeajes.Eventos.usuarioDesconectado);

    }
    public Administrador buscarAdminPorCi(String ci) { return adminsPorCi.get(ci); }
public SesionDto autenticarAdminYCrearSesion(String usuario, String contrasenia){
    Administrador admin = autenticarAdmin(usuario, contrasenia); 
    Sesion s = new Sesion(admin);
    return new SesionDto(s);
}

public PropietarioDto autenticarPropietarioYDevolverDto(String ci, String pass){
    Propietario p = autenticarPropietario(ci, pass);
    return PropietarioDto.from(p);
}
public SesionDto autenticarPropietarioYCrearSesion(String ci, String pass){
    Propietario p = autenticarPropietario(ci, pass); 
    Sesion s = new Sesion(p);                        
    return new SesionDto(s);
}


}
