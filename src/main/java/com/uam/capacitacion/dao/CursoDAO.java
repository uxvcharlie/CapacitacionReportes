package com.uam.capacitacion.dao;

import com.uam.capacitacion.models.Curso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Consultas sobre academico.cursos. El código siempre viaja como parámetro (?). */
public class CursoDAO {

    private static final String BUSCAR_POR_CODIGO = """
            SELECT id_curso, codigo, nombre, duracion_horas, precio
            FROM academico.cursos
            WHERE codigo = ?""";

    private static final String CONTAR_MATRICULAS = """
            SELECT COUNT(*)
            FROM academico.matriculas
            WHERE id_curso = ?""";

    public Optional<Curso> buscarPorCodigo(String codigo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_CODIGO)) {
            sentencia.setString(1, codigo);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (!fila.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Curso(
                        fila.getInt("id_curso"),
                        fila.getString("codigo"),
                        fila.getString("nombre"),
                        fila.getInt("duracion_horas"),
                        fila.getBigDecimal("precio")));
            }
        }
    }

    public int contarMatriculas(int idCurso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(CONTAR_MATRICULAS)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet fila = sentencia.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }
        }
    }
}
