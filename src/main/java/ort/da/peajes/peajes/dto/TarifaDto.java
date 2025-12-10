package ort.da.peajes.peajes.dto;

public class TarifaDto {
    private String puestoNombre;
    private String categoria;
    private int monto;

    public TarifaDto(String puestoNombre, String categoria, int monto) {
        this.puestoNombre = puestoNombre; this.categoria = categoria; this.monto = monto;
    }
    public TarifaDto() { }

    public String getPuestoNombre() { return puestoNombre; }
    public String getCategoria() { return categoria; }
    public int getMonto() { return monto; }
    public void setPuestoNombre(String puestoNombre) { this.puestoNombre = puestoNombre; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setMonto(int monto) { this.monto = monto; }
}
