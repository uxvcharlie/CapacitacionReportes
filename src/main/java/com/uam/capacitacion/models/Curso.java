package com.uam.capacitacion.models;

import java.math.BigDecimal;

/** Fila de academico.cursos. */
public class Curso {

    private final int idCurso;
    private final String codigo;
    private final String nombre;
    private final int duracionHoras;
    private final BigDecimal precio;

    public Curso(int idCurso, String codigo, String nombre, int duracionHoras, BigDecimal precio) {
        this.idCurso = idCurso;
        this.codigo = codigo;
        this.nombre = nombre;
        this.duracionHoras = duracionHoras;
        this.precio = precio;
    }

    public int getIdCurso() { return idCurso; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getDuracionHoras() { return duracionHoras; }
    public BigDecimal getPrecio() { return precio; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
