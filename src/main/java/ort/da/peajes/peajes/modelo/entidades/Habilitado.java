package ort.da.peajes.peajes.modelo.entidades;

public class Habilitado extends EstadoPropietario {

    @Override
    public String nombre() { return "HABILITADO"; }

    @Override
    public boolean puedeIngresar() { return true; }

    @Override
    public boolean puedeTransitar() { return true; }

    @Override
    public boolean aplicaBonificaciones() { return true; }

    @Override
    public boolean registraNotificaciones() { return true; }
}
