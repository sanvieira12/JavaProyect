package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDateTime;
import java.util.*;

public class Propietario extends UsuarioSistema {

    private EstadoPropietario estado = new Habilitado();

   
    private int saldo;
    private int saldoMinimoAlerta;

   
    private final List<Vehiculo> vehiculos = new ArrayList<>();
   
    private final List<AsignacionBonificacion> bonificaciones = new ArrayList<>();
   
    private final List<Notificacion> notificaciones = new ArrayList<>();

    private transient String ctxMatricula;
    private transient String ctxNombrePuesto;
    private transient LocalDateTime ctxFechaHora;
    private transient List<Transito> ctxTransitos;

    public Propietario() { super("", "", ""); }
    public Propietario(String ci, String nombre, String password) { super(ci, nombre, password); }

    @Override public String getNombreCompleto() { return getNombre(); }

    public EstadoPropietario getEstadoObj() { return estado; }
    public String getEstado() { return estado != null ? estado.nombre() : null; }
    public void setEstado(EstadoPropietario nuevo) { if (nuevo != null) this.estado = nuevo; }

    public int getSaldo() { return saldo; }
    public void setSaldo(int saldo) { this.saldo = saldo; }
    public void debitar(int monto) { this.saldo -= monto; }
    public int getSaldoMinimoAlerta() { return saldoMinimoAlerta; }
    public void setSaldoMinimoAlerta(int v) { this.saldoMinimoAlerta = v; }
    public int getSaldoActual(){ return getSaldo(); }
    public boolean tieneSaldoSuficiente(int costo){ return saldo >= costo; }

    public List<Vehiculo> getVehiculos() { return Collections.unmodifiableList(vehiculos); }

    public void agregarVehiculo(Vehiculo v){
        if (v == null) return;
        for (Vehiculo x : vehiculos) {
            if (x != null && x.getMatricula() != null &&
                x.getMatricula().equalsIgnoreCase(v.getMatricula())) {
                return; 
            }
        }
        vehiculos.add(v);
        try { v.setPropietario(this); } catch (Throwable ignored) {}
    }

    public void setVehiculos(List<Vehiculo> lista){
        vehiculos.clear();
        if (lista != null) for (Vehiculo v : lista) agregarVehiculo(v);
    }

    public Vehiculo buscarVehiculoPorMatricula(String matricula){
        if (matricula == null) return null;
        for (Vehiculo v : this.getVehiculos()) {
            if (v != null && v.getMatricula() != null &&
                v.getMatricula().equalsIgnoreCase(matricula)) {
                return v;
            }
        }
        return null;
    }

    public List<AsignacionBonificacion> getBonificaciones(){
        return Collections.unmodifiableList(bonificaciones);
    }

    public boolean tieneBonificacionEn(String nombrePuesto) {
        if (nombrePuesto == null) return false;
        String buscado = nombrePuesto.trim();
        for (AsignacionBonificacion ab : bonificaciones) {
            String actual = (ab != null) ? ab.getNombrePuesto() : null;
            if (actual != null && actual.equalsIgnoreCase(buscado)) return true;
        }
        return false;
    }

   public void asignarBonificacion(Puesto puesto, Bonificacion bonif){
    if (puesto == null || puesto.getNombre().isBlank() || bonif == null) return;
    bonificaciones.add(new AsignacionBonificacion(puesto, bonif, java.time.LocalDateTime.now()));
}



    public Bonificacion bonificacionPara(String nombrePuesto){
        if (nombrePuesto == null) return null;
        String buscado = nombrePuesto.trim();
        for (AsignacionBonificacion ab : bonificaciones) {
            String actual = (ab != null) ? ab.getNombrePuesto() : null;
            if (actual != null && actual.equalsIgnoreCase(buscado)) {
                return ab.getBonificacion();
            }
        }
        return null;
    }

    public AsignacionBonificacion buscarAsignacionBonificacion(String nombrePuesto){
        if (nombrePuesto == null) return null;
        String buscado = nombrePuesto.trim();
        for (AsignacionBonificacion ab : bonificaciones) {
            String actual = (ab != null) ? ab.getNombrePuesto() : null;
            if (actual != null && actual.equalsIgnoreCase(buscado)) {
                return ab;
            }
        }
        return null;
    }

    public void quitarBonificacion(String nombrePuesto){
        if (nombrePuesto == null) return;
        String buscado = nombrePuesto.trim();
        for (Iterator<AsignacionBonificacion> it = bonificaciones.iterator(); it.hasNext(); ){
            AsignacionBonificacion ab = it.next();
            String actual = (ab != null) ? ab.getNombrePuesto() : null;
            if (actual != null && actual.equalsIgnoreCase(buscado)) {
                it.remove();
                break;
            }
        }
    }

    public List<AsignacionBonificacion> getBonificacionesOrdenadasFechaDesc() {
        List<AsignacionBonificacion> copia = new ArrayList<>(bonificaciones);
        copia.sort(Comparator.reverseOrder()); 
        return Collections.unmodifiableList(copia);
    }

    public void notificar(Notificacion n){ if (n != null) notificaciones.add(n); }
    public void agregarNotificacion(Notificacion n){ notificar(n); }
    public List<Notificacion> getNotificaciones(){ return Collections.unmodifiableList(notificaciones); }
    public void borrarNotificaciones(){ notificaciones.clear(); }

    public void setContextoParaBonificacion(String matricula, String nombrePuesto,
                                            LocalDateTime fecha, List<Transito> transitos){
        this.ctxMatricula = matricula;
        this.ctxNombrePuesto = nombrePuesto;
        this.ctxFechaHora = fecha;
        this.ctxTransitos = transitos;
    }
    public String getCtxMatricula(){ return ctxMatricula; }
    public String getCtxNombrePuesto(){ return ctxNombrePuesto; }
    public LocalDateTime getCtxFechaHora(){ return ctxFechaHora; }
    public List<Transito> getCtxTransitos(){ return ctxTransitos; }

    public boolean aplicaBonificaciones() {
        String e = getEstado();
        return e == null || !e.equalsIgnoreCase("PENALIZADO");
    }

}
