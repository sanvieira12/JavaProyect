package ort.da.peajes.peajes.dto;
import java.time.LocalDateTime;

public class BonificacionDto {
    private String puestoNombre;
    private String tipo;
    private LocalDateTime fechaAsignada;

   public BonificacionDto(String puestoNombre, String tipo, LocalDateTime fechaAsignada) {
    this.puestoNombre = puestoNombre; this.tipo = tipo; this.fechaAsignada = fechaAsignada;
}

    public BonificacionDto() { }

    public String getPuestoNombre() { return puestoNombre; }
    public String getTipo() { return tipo; }
    public LocalDateTime getFechaAsignada() { return fechaAsignada; }
    public void setPuestoNombre(String puestoNombre) { this.puestoNombre = puestoNombre; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setFechaAsignada(LocalDateTime fechaAsignada) { this.fechaAsignada = fechaAsignada; }
}
