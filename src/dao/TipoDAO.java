package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import conexion.ConexionBD;
import entidades.Tipo;

//Clase que se encarga de consultar la tabla Tipos en la base de datos.
//Extiende de ConexionBD para poder usar el método Conectar() directo.
public class TipoDAO extends ConexionBD {

	// Busca un solo tipo de cliente por su ID
	public static Tipo consultar(int tipid) throws Exception {
		// Si no se encuentra nada regresa el Tipo vacío (ID 0 y nombre vacío)
		Tipo reg = new Tipo();
		String sql = "SELECT tipid, tipnombre FROM Tipos WHERE tipid = ?";

		// El try-with-resources cierra solito la conexión y el statement,
		// aunque ocurra un error, así no se quedan conexiones abiertas
		try (Connection con = Conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, tipid);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					reg.setTipid(rs.getInt(1));
					reg.setTipnombre(rs.getString(2));
				}
			}
		}
		return reg;
	}

	// Trae todos los tipos de cliente. Lo usa el ComboTipoCliente para llenarse
	public static ArrayList<Tipo> consultarTipos() throws Exception {
		ArrayList<Tipo> lista = new ArrayList<>();
		String sql = "SELECT tipid, tipnombre FROM Tipos ORDER BY tipid";

		try (Connection con = Conectar();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) { // Se recorre cada renglón y se guarda en la lista como objeto Tipo
				Tipo reg = new Tipo();
				reg.setTipid(rs.getInt(1));
				reg.setTipnombre(rs.getString(2));
				lista.add(reg);
			}
		}
		return lista;
	}
}