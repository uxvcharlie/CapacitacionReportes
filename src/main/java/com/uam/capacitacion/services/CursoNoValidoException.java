package com.uam.capacitacion.services;

/**
 * El código escrito tiene un formato aceptable, pero no sirve para el reporte:
 * el curso no existe o no tiene matrículas. No es un error del sistema.
 */
public class CursoNoValidoException extends Exception {

    public CursoNoValidoException(String mensaje) {
        super(mensaje);
    }
}
