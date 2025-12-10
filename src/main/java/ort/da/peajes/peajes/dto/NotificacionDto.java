package ort.da.peajes.peajes.dto;

import java.time.LocalDateTime;

public class NotificacionDto {
    private LocalDateTime fechaHora;
    private String mensaje;

    public NotificacionDto(LocalDateTime fechaHora, String mensaje) {
        this.fechaHora = fechaHora; this.mensaje = mensaje;
    }
    public NotificacionDto() { }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMensaje() { return mensaje; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
