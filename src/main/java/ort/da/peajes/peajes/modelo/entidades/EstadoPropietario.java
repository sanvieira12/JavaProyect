package ort.da.peajes.peajes.modelo.entidades;

import ort.da.peajes.peajes.exepciones.PeajeException;

public abstract class EstadoPropietario {
    private Propietario propietario;
    public void setPropietario(Propietario propietario) { this.propietario = propietario; }
    protected Propietario getPropietario() { return this.propietario; }

    public abstract String nombre();
    public abstract boolean puedeIngresar() throws PeajeException;
    public abstract boolean puedeTransitar() throws PeajeException;
    public abstract boolean aplicaBonificaciones() throws PeajeException;
    public abstract boolean registraNotificaciones() throws PeajeException;

    public boolean puedeAsignarBonificacion() throws PeajeException { return true; }

    @Override public String toString(){ return nombre(); }
}
