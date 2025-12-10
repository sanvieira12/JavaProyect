package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDateTime;

public class Notificacion {
    private LocalDateTime fechaHora;
    private String mensaje;

    public Notificacion(LocalDateTime fechaHora, String mensaje) {
        this.fechaHora = fechaHora;
        this.mensaje = mensaje;
    }

    public Notificacion() { }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMensaje() { return mensaje; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
