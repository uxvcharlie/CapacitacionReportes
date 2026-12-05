package com.uam.capacitacion.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fila de academico.matriculas. Cada matrícula pertenece a un solo curso. */
public class Matricula {

    private final int idMatricula;
    private final int idCurso;
    private final String participante;
    private final String correo;
    private final LocalDate fechaMatricula;
    private final BigDecimal montoPagado;
    private final String estado;

    public Matricula(int idMatricula, int idCurso, String participante, String correo,
                     LocalDate fechaMatricula, BigDecimal montoPagado, String estado) {
        this.idMatricula = idMatricula;
        this.idCurso = idCurso;
        this.participante = participante;
        this.correo = correo;
        this.fechaMatricula = fechaMatricula;
        this.montoPagado = montoPagado;
        this.estado = estado;
    }

    public int getIdMatricula() { return idMatricula; }
    public int getIdCurso() { return idCurso; }
    public String getParticipante() { return participante; }
    public String getCorreo() { return correo; }
    public LocalDate getFechaMatricula() { return fechaMatricula; }
    public BigDecimal getMontoPagado() { return montoPagado; }
    public String getEstado() { return estado; }
}
