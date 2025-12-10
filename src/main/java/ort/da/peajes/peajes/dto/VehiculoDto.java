package ort.da.peajes.peajes.dto;

public class VehiculoDto {
    private String matricula;
    private String modelo;
    private String color;
    private String categoria;

    public VehiculoDto(String matricula, String modelo, String color, String categoria) {
        this.matricula = matricula; this.modelo = modelo; this.color = color; this.categoria = categoria;
    }
    public VehiculoDto() { }

    public String getMatricula() { return matricula; }
    public String getModelo() { return modelo; }
    public String getColor() { return color; }
    public String getCategoria() { return categoria; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public void setColor(String color) { this.color = color; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
