package ort.da.peajes.peajes.dto;

public class PuestoDto {
    private String nombre;
    private String direccion;

    public PuestoDto(String nombre, String direccion) { this.nombre = nombre; this.direccion = direccion; }
    public PuestoDto() { }

    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
