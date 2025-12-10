package ort.da.peajes.peajes.dto;

import java.time.LocalDateTime;

public class TransitoDto {
    private LocalDateTime fechaHora;
    private String puestoNombre;
    private String matricula;
    private String categoria;
    private int montoBase;
    private String bonificacionAplicada;
    private int montoDescuento;
    private int montoPagado;

    public TransitoDto(LocalDateTime fechaHora, String puestoNombre, String matricula,
                       String categoria, int montoBase, String bonificacionAplicada,
                       int montoDescuento, int montoPagado) {
        this.fechaHora = fechaHora; this.puestoNombre = puestoNombre; this.matricula = matricula;
        this.categoria = categoria; this.montoBase = montoBase; this.bonificacionAplicada = bonificacionAplicada;
        this.montoDescuento = montoDescuento; this.montoPagado = montoPagado;
    }
    public TransitoDto() { }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getPuestoNombre() { return puestoNombre; }
    public String getMatricula() { return matricula; }
    public String getCategoria() { return categoria; }
    public int getMontoBase() { return montoBase; }
    public String getBonificacionAplicada() { return bonificacionAplicada; }
    public int getMontoDescuento() { return montoDescuento; }
    public int getMontoPagado() { return montoPagado; }

    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public void setPuestoNombre(String puestoNombre) { this.puestoNombre = puestoNombre; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setMontoBase(int montoBase) { this.montoBase = montoBase; }
    public void setBonificacionAplicada(String bonificacionAplicada) { this.bonificacionAplicada = bonificacionAplicada; }
    public void setMontoDescuento(int montoDescuento) { this.montoDescuento = montoDescuento; }
    public void setMontoPagado(int montoPagado) { this.montoPagado = montoPagado; }
}
