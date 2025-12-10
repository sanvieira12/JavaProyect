package ort.da.peajes.peajes.modelo.entidades;

public class Administrador extends UsuarioSistema {

    public Administrador(String ci, String password, String nombreCompleto) {
        super(ci, nombreCompleto, password);
    }

    public Administrador() {
        super("", "", "");
    }

    @Override
    public String getNombreCompleto() {
        return nombre;
    }

}
