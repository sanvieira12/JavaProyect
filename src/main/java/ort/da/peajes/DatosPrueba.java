package ort.da.peajes;

import ort.da.peajes.peajes.servicios.*;
import ort.da.peajes.peajes.modelo.entidades.*;

public class DatosPrueba {

    public static void cargarDatos() {
        // Singletons de servicios
        ServicioPuestos sp      = ServicioPuestos.getInstancia();
        ServicioPropietario sPr = ServicioPropietario.getInstancia();
        ServicioBonificacion sBo= ServicioBonificacion.getInstancia();
        ServicioUsuarios sUs    = ServicioUsuarios.getInstancia();

        // 1) Categorías (catálogo)
        sp.agregarCategoria("Automovil");
        sp.agregarCategoria("Camion");
        sp.agregarCategoria("Moto");
        // Nuevas (duplicamos cantidad)
        sp.agregarCategoria("SUV");
        sp.agregarCategoria("Omnibus");
        sp.agregarCategoria("Camioneta");

        // 2) Puestos
        Puesto p1 = new Puesto("Puesto Ruta 1", "Km 35, Ruta 1");
        Puesto p2 = new Puesto("Puesto Ruta 5", "Km 60, Ruta 5");
        // Nuevos (duplicamos cantidad)
        Puesto p3 = new Puesto("Puesto Interbalnearia", "Km 22, Interbalnearia");
        Puesto p4 = new Puesto("Puesto Ruta 8", "Km 45, Ruta 8");

        sp.agregarPuesto(p1);
        sp.agregarPuesto(p2);
        sp.agregarPuesto(p3);
        sp.agregarPuesto(p4);

        // 3) Tarifas por puesto y categoría (usa catálogo de ServicioPuestos)
        // Puesto Ruta 1 (existentes + nuevas categorías)
        sp.ponerTarifa("Puesto Ruta 1", "Automovil", 120);
        sp.ponerTarifa("Puesto Ruta 1", "Camion",    250);
        sp.ponerTarifa("Puesto Ruta 1", "Moto",       80);
        sp.ponerTarifa("Puesto Ruta 1", "SUV",       180);
        sp.ponerTarifa("Puesto Ruta 1", "Omnibus",   400);
        sp.ponerTarifa("Puesto Ruta 1", "Camioneta", 140);

        // Puesto Ruta 5 (existentes + nuevas categorías)
        sp.ponerTarifa("Puesto Ruta 5", "Automovil", 150);
        sp.ponerTarifa("Puesto Ruta 5", "Camion",    300);
        sp.ponerTarifa("Puesto Ruta 5", "Moto",      100);
        sp.ponerTarifa("Puesto Ruta 5", "SUV",       200);
        sp.ponerTarifa("Puesto Ruta 5", "Omnibus",   450);
        sp.ponerTarifa("Puesto Ruta 5", "Camioneta", 160);

        // Puesto Interbalnearia (todas las categorías)
        sp.ponerTarifa("Puesto Interbalnearia", "Automovil", 130);
        sp.ponerTarifa("Puesto Interbalnearia", "Camion",    270);
        sp.ponerTarifa("Puesto Interbalnearia", "Moto",       90);
        sp.ponerTarifa("Puesto Interbalnearia", "SUV",       190);
        sp.ponerTarifa("Puesto Interbalnearia", "Omnibus",   420);
        sp.ponerTarifa("Puesto Interbalnearia", "Camioneta", 150);

        // Puesto Ruta 8 (todas las categorías)
        sp.ponerTarifa("Puesto Ruta 8", "Automovil", 110);
        sp.ponerTarifa("Puesto Ruta 8", "Camion",    240);
        sp.ponerTarifa("Puesto Ruta 8", "Moto",       70);
        sp.ponerTarifa("Puesto Ruta 8", "SUV",       170);
        sp.ponerTarifa("Puesto Ruta 8", "Omnibus",   380);
        sp.ponerTarifa("Puesto Ruta 8", "Camioneta", 130);

        // 4) Propietarios
        Propietario propEjemplo = new Propietario(
                "23456789",
                "Usuario Propietario",
                "prop.123"
        );
        propEjemplo.setSaldo(200);
        propEjemplo.setSaldoMinimoAlerta(500);
        sPr.agregarPropietario(propEjemplo);

        Propietario prop2 = new Propietario(
                "34567890",
                "Propietario Secundario",
                "otra.pass"
        );
        prop2.setSaldo(1200);
        prop2.setSaldoMinimoAlerta(300);
        sPr.agregarPropietario(prop2);

        Propietario prop3 = new Propietario(
                "45678901",
                "Propietario Terciario",
                "clave.ter"
        );
        prop3.setSaldo(950);
        prop3.setSaldoMinimoAlerta(400);
        sPr.agregarPropietario(prop3);

        Propietario prop4 = new Propietario(
                "56789012",
                "Propietario Cuaternario",
                "otra.456"
        );
        prop4.setSaldo(5000);
        prop4.setSaldoMinimoAlerta(200);
        sPr.agregarPropietario(prop4);

        // 5) Vehículos de los propietarios
        Vehiculo v1 = new Vehiculo();
        v1.setMatricula("SBA1234");
        v1.setModelo("Chevrolet Onix");
        v1.setColor("Rojo");
        v1.setCategoria(sp.categoriaPorNombre("Automovil"));
        sPr.agregarVehiculo(propEjemplo.getCi(), v1);

        Vehiculo v3 = new Vehiculo();
        v3.setMatricula("BCM1122");
        v3.setModelo("Honda Wave 110");
        v3.setColor("Negro");
        v3.setCategoria(sp.categoriaPorNombre("Moto"));
        sPr.agregarVehiculo(propEjemplo.getCi(), v3);

        Vehiculo v2 = new Vehiculo();
        v2.setMatricula("SBU5678");
        v2.setModelo("Volkswagen Gol");
        v2.setColor("Gris");
        v2.setCategoria(sp.categoriaPorNombre("Automovil"));
        sPr.agregarVehiculo(prop2.getCi(), v2);

        // Nuevos vehículos (duplicamos cantidad total: +3)
        Vehiculo v4 = new Vehiculo();
        v4.setMatricula("KST7890");
        v4.setModelo("Toyota Hilux");
        v4.setColor("Blanco");
        v4.setCategoria(sp.categoriaPorNombre("Camioneta"));
        sPr.agregarVehiculo(prop2.getCi(), v4);

        Vehiculo v5 = new Vehiculo();
        v5.setMatricula("SBC9012");
        v5.setModelo("Nissan Kicks");
        v5.setColor("Azul");
        v5.setCategoria(sp.categoriaPorNombre("SUV"));
        sPr.agregarVehiculo(prop3.getCi(), v5);

        Vehiculo v6 = new Vehiculo();
        v6.setMatricula("SBE6789");
        v6.setModelo("Marcopolo G7");
        v6.setColor("Amarillo");
        v6.setCategoria(sp.categoriaPorNombre("Omnibus"));
        sPr.agregarVehiculo(prop4.getCi(), v6);

        // 6) Bonificaciones (una por puesto por propietario)
        // Tipos válidos: "EXONERADOS" | "FRECUENTES" | "TRABAJADORES"
        sBo.asignarBonificacion(propEjemplo.getCi(), p1, "FRECUENTES");
        sBo.asignarBonificacion(propEjemplo.getCi(), p2, "TRABAJADORES");
        sBo.asignarBonificacion(prop2.getCi(),       p1, "EXONERADOS");

        // Nuevas bonificaciones (duplicamos cantidad)
        sBo.asignarBonificacion(prop2.getCi(),       p2, "FRECUENTES");
        sBo.asignarBonificacion(prop3.getCi(),       p3, "EXONERADOS");
        sBo.asignarBonificacion(prop3.getCi(),       p1, "TRABAJADORES");
        sBo.asignarBonificacion(prop4.getCi(),       p2, "FRECUENTES");
        sBo.asignarBonificacion(prop4.getCi(),       p4, "TRABAJADORES");

        // 7) Admins precargados (login)
        // Orden correcto del ctor de UsuarioSistema: (ci, nombre, password)
        sUs.agregarAdmin(new Administrador(
                "12345678",
                "dmin.123",
                "juanito perez"
        ));
        sUs.agregarAdmin(new Administrador(
                "87654321",
                "admin.sec",
                "pedrito rodriguez"
        ));
        // Nuevos administradores (duplicamos cantidad)
        sUs.agregarAdmin(new Administrador(
                "11223344",
                "admin.ter",
                "maria gomez"
        ));
        sUs.agregarAdmin(new Administrador(
                "22113344",
                "admin.cua",
                "luis suarez"
        ));
    }
}
