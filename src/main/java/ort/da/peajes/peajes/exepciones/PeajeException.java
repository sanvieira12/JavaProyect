package ort.da.peajes.peajes.exepciones;

public class PeajeException extends RuntimeException {
    public PeajeException(String message) { super(message); }
    public PeajeException(String message, Throwable cause) { super(message, cause); }
}