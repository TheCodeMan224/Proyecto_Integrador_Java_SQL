package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import conexion.ConexionBD;
import entidades.Tipo;

public class TipoDAO extends ConexionBD {

	public static Tipo Consultar(int tipid) throws Exception {
		Tipo reg = new Tipo();
		Connection con = Conectar();

		String sql = "SELECT tipid, tipnombre "
				+ "FROM Tipos "
				+ "WHERE tipid = ?";
		PreparedStatement ps = con.prepareStatement(sql);
		ps.setInt(1, tipid);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			reg.setTipid(rs.getInt(1));
			reg.setTipnombre(rs.getString(2));
		}
		rs.close();
		ps.close();
		con.close();
		return reg;
	}

	public static ArrayList<Tipo> consultarTipos() throws Exception {
		ArrayList<Tipo> lista = new ArrayList<>();
		Connection con = Conectar();

		String sql = "SELECT tipid, tipnombre "
				+ "FROM Tipos "
				+ "ORDER BY tipid";

		PreparedStatement ps = con.prepareStatement(sql);
		ResultSet rs = ps.executeQuery();

		while (rs.next()) {
			Tipo reg = new Tipo();
			reg.setTipid(rs.getInt(1));
			reg.setTipnombre(rs.getString(2));
			lista.add(reg);
		}

		rs.close();
		ps.close();
		con.close();
		return lista;
	}
}