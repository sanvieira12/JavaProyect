package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDateTime;
import ort.da.peajes.peajes.exepciones.PeajeException;

public final class AsignacionBonificacion implements Comparable<AsignacionBonificacion> {

    private final Puesto puesto;   
    private final Bonificacion bonificacion;
    private final LocalDateTime fechaAsignada;

   public AsignacionBonificacion(Puesto puesto, Bonificacion bonificacion, LocalDateTime fechaAsignada){
    if (puesto == null || puesto.getNombre().isBlank() || bonificacion == null || fechaAsignada == null)
        throw new PeajeException("datos inválidos");
    this.puesto = puesto;
    this.bonificacion = bonificacion;
    this.fechaAsignada = fechaAsignada;
}


@Override
public int compareTo(AsignacionBonificacion o) {
   if (o == null) return 1;
   int cmp = this.fechaAsignada.compareTo(o.fechaAsignada);
   if (cmp != 0) return cmp;
   return this.puesto.getNombre().compareToIgnoreCase(o.puesto.getNombre());
}


   
    public String getNombrePuesto(){ return puesto.getNombre(); }
    public Bonificacion getBonificacion(){ return bonificacion; }
    public LocalDateTime getFechaAsignada(){ return fechaAsignada; }
}
