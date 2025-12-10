package ort.da.peajes.peajes.utils;
import java.util.Arrays;
import java.util.List;

public class Respuesta {
  private String id;
  private Object parametro;

  public Respuesta() {}
  public Respuesta(String id, Object parametro){ this.id = id; this.parametro = parametro; }

  public String getId(){ return id; }
  public void setId(String id){ this.id = id; }
  public Object getParametro(){ return parametro; }
  public void setParametro(Object parametro){ this.parametro = parametro; }

  public static List<Respuesta> lista(Respuesta... respuestas){
    return Arrays.asList(respuestas);
  }
}
