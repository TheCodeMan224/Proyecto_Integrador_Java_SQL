package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import conexion.ConexionBD;
import entidades.Tipo;

public class TipoDAO extends ConexionBD {

	public static Tipo consultar(int tipid) throws Exception {
		Tipo reg = new Tipo();
		String sql = "SELECT tipid, tipnombre FROM Tipos WHERE tipid = ?";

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

	public static ArrayList<Tipo> consultarTipos() throws Exception {
		ArrayList<Tipo> lista = new ArrayList<>();
		String sql = "SELECT tipid, tipnombre FROM Tipos ORDER BY tipid";

		try (Connection con = Conectar();
			 PreparedStatement ps = con.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Tipo reg = new Tipo();
				reg.setTipid(rs.getInt(1));
				reg.setTipnombre(rs.getString(2));
				lista.add(reg);
			}
		}
		return lista;
	}
}