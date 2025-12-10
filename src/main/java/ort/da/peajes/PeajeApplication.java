package ort.da.peajes;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PeajeApplication {

	public static void main(String[] args) {
        DatosPrueba.cargarDatos();
        SpringApplication.run(PeajeApplication.class, args);
	}

}
