package ort.da.peajes.peajes.modelo.entidades;

public abstract class UsuarioSistema {
    protected String ci;
    protected String nombre;
    protected String password;

    public UsuarioSistema(String ci, String nombre, String password) {
        this.ci = ci;
        this.nombre = nombre;
        this.password = password;
    }

    public String getCi() { return ci; }
    public String getNombre() { return nombre; }
    public String getPassword() { return password; }

    public void setCi(String ci) { this.ci = ci; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPassword(String password) { this.password = password; }
    public abstract String getNombreCompleto();  
}
