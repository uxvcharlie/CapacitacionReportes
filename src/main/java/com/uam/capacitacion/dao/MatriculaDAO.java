package com.uam.capacitacion.dao;

import com.uam.capacitacion.models.Matricula;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consultas sobre academico.matriculas, en el mismo orden que usan los reportes. */
public class MatriculaDAO {

    private static final String LISTAR_TODAS = """
            SELECT m.id_matricula, m.id_curso, m.participante, m.correo,
                   m.fecha_matricula, m.monto_pagado, m.estado
            FROM academico.matriculas m
                 JOIN academico.cursos c ON c.id_curso = m.id_curso
            ORDER BY c.nombre, m.fecha_matricula, m.id_matricula""";

    private static final String LISTAR_POR_CODIGO = """
            SELECT m.id_matricula, m.id_curso, m.participante, m.correo,
                   m.fecha_matricula, m.monto_pagado, m.estado
            FROM academico.matriculas m
                 JOIN academico.cursos c ON c.id_curso = m.id_curso
            WHERE c.codigo = ?
            ORDER BY m.fecha_matricula, m.id_matricula""";

    public List<Matricula> listarTodas() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR_TODAS);
             ResultSet filas = sentencia.executeQuery()) {
            return leer(filas);
        }
    }

    public List<Matricula> listarPorCodigoCurso(String codigo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR_POR_CODIGO)) {
            sentencia.setString(1, codigo);
            try (ResultSet filas = sentencia.executeQuery()) {
                return leer(filas);
            }
        }
    }

    private List<Matricula> leer(ResultSet filas) throws SQLException {
        List<Matricula> matriculas = new ArrayList<>();
        while (filas.next()) {
            matriculas.add(new Matricula(
                    filas.getInt("id_matricula"),
                    filas.getInt("id_curso"),
                    filas.getString("participante"),
                    filas.getString("correo"),
                    filas.getDate("fecha_matricula").toLocalDate(),
                    filas.getBigDecimal("monto_pagado"),
                    filas.getString("estado")));
        }
        return matriculas;
    }
}
