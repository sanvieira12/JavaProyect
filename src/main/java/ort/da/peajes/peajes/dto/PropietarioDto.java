package ort.da.peajes.peajes.dto;

import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.modelo.entidades.Notificacion;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Vehiculo;


public class PropietarioDto {
    private String ci;
    private String nombre;             
    private String estado;              
    private int saldo;
    private int saldoMinimoAlerta;
    private List<VehiculoDto> vehiculos = new ArrayList<>();
    private List<NotificacionDto> notificaciones = new ArrayList<>();

    public PropietarioDto(String ci, String nombre, int saldo, int saldoMinimoAlerta) {
        this.ci = ci;
        this.nombre = nombre;
        this.saldo = saldo;
        this.saldoMinimoAlerta = saldoMinimoAlerta;
    }

    public PropietarioDto() { }

    public static PropietarioDto from(Propietario p) {
        if (p == null) return null;

        String nombre = tryString(p, "getNombreCompleto");
        if (nombre == null) nombre = safe(() -> p.getNombre());

        PropietarioDto dto = new PropietarioDto(
                safe(() -> p.getCi()),
                nombre,
                safeInt(() -> p.getSaldo()),
                safeInt(() -> p.getSaldoMinimoAlerta())
        );

        String est = tryString(p, "getEstado");
        if (est == null) {
            Object estadoObj = tryCall(p, "getEstadoObj");
            est = tryString(estadoObj, "nombre");
            if (est == null && estadoObj != null) est = estadoObj.toString();
        }
        dto.setEstado(est);

        List<VehiculoDto> vDtos = new ArrayList<>();
        List<Vehiculo> origen = safe(() -> p.getVehiculos());
        if (origen != null) {
            for (Vehiculo v : origen) {
                if (v == null) continue;
                String matricula = safe(() -> v.getMatricula());
                String modelo    = tryString(v, "getModelo"); 
                String color     = tryString(v, "getColor");  
                String categoria = extraerCategoriaTexto(v);  

                vDtos.add(new VehiculoDto(matricula, modelo, color, categoria));
            }
        }
        dto.setVehiculos(vDtos);

        List<NotificacionDto> nDtos = new ArrayList<>();
        List<Notificacion> notifs = safe(() -> p.getNotificaciones());
        if (notifs != null) {
            for (Notificacion n : notifs) {
                if (n == null) continue;
                nDtos.add(new NotificacionDto(
                        safe(() -> n.getFechaHora()),
                        safe(() -> n.getMensaje())
                ));
            }
        }
        dto.setNotificaciones(nDtos);

        return dto;
    }

    private static String extraerCategoriaTexto(Vehiculo v){
        if (v == null) return null;
        Object val = tryCall(v, "getCategoria");
        if (val instanceof String s) return s;
        String nombre = tryString(val, "getNombre");
        if (nombre != null) return nombre;

        val = tryCall(v, "getCategoriaObj");
        nombre = tryString(val, "getNombre");
        if (nombre != null) return nombre;

        val = tryCall(v, "getCategoriaVehiculo");
        nombre = tryString(val, "getNombre");
        return nombre != null ? nombre : (val != null ? val.toString() : null);
    }

    private static Object tryCall(Object target, String method){
        if (target == null) return null;
        try { return target.getClass().getMethod(method).invoke(target); }
        catch (Exception e) { return null; }
    }
    private static String tryString(Object target, String method){
        Object r = tryCall(target, method);
        return r != null ? r.toString() : null;
    }
    private static <T> T safe(SupplierThrows<T> s){
        try { return s.get(); } catch (Throwable t) { return null; }
    }
    private static int safeInt(IntSupplierThrows s){
        try { return s.getAsInt(); } catch (Throwable t) { return 0; }
    }
    @FunctionalInterface private interface SupplierThrows<T> { T get() throws Exception; }
    @FunctionalInterface private interface IntSupplierThrows { int getAsInt() throws Exception; }

    public String getCi() { return ci; }
    public String getNombre() { return nombre; }
    public String getEstado() { return estado; }
    public int getSaldo() { return saldo; }
    public int getSaldoMinimoAlerta() { return saldoMinimoAlerta; }
    public List<VehiculoDto> getVehiculos() { return vehiculos; }
    public List<NotificacionDto> getNotificaciones() { return notificaciones; }
    public void setCi(String ci) { this.ci = ci; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setSaldo(int saldo) { this.saldo = saldo; }
    public void setSaldoMinimoAlerta(int saldoMinimoAlerta) { this.saldoMinimoAlerta = saldoMinimoAlerta; }
    public void setVehiculos(List<VehiculoDto> vehiculos) { this.vehiculos = vehiculos; }
    public void setNotificaciones(List<NotificacionDto> notificaciones) { this.notificaciones = notificaciones; }
}
