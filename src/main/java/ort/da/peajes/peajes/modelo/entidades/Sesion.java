package ort.da.peajes.peajes.modelo.entidades;

import java.util.Date;

public class Sesion {
    private final Date fechaIngreso;
    private final Administrador administrador; 
    private final Propietario propietario;    

    public Sesion(Administrador admin) {
        this.fechaIngreso = new Date();
        this.administrador = admin;
        this.propietario = null;
    }
    public Sesion(Propietario propietario) {
        this.fechaIngreso = new Date();
        this.administrador = null;
        this.propietario = propietario;
    }

    public Date getFechaIngreso() { return fechaIngreso; }
    public boolean esAdmin() { return administrador != null; }
    public Administrador getAdministrador() { return administrador; }
    public Propietario getPropietario() { return propietario; }
}
