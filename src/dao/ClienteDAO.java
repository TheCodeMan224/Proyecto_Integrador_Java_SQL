package dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;

import conexion.ConexionBD;
import entidades.Cliente;
import utilerias.Validaciones;

//Clase que se encarga de todo el acceso a datos de la tabla Clientes.
//Extiende de ConexionBD para usar Conectar() directamente.
//Las validaciones se hacen antes de conectarse a la base, así no se abre una conexión si los datos están mal.
public class ClienteDAO extends ConexionBD {

	// 1. Guardar un registro nuevo (ID debe ser 0)
	public static int guardar(Cliente reg) throws Exception {
		if (reg == null) {
			throw new Exception("No se recibieron datos del cliente para guardar.");
		}
		if (reg.getCliid() != 0) {
			throw new Exception("Para guardar un cliente nuevo, el ID debe ser 0.");
		}
		return ejecutarMantenimiento(reg);
	}

	// 2. Buscar un cliente por ID
	public static Cliente buscar(int cliid) throws Exception {
		if (!Validaciones.esEnteroPositivo(String.valueOf(cliid))) {
			throw new Exception("El ID del cliente debe ser un número entero positivo.");
		}

		Cliente reg = new Cliente();
		String sql = "SELECT C.cliid, C.clinombre, C.cliApellidos, C.cliSexo, "
				+ "C.cliLimiteCredito, T.tipid, T.tipnombre " + "FROM Clientes C "
				+ "INNER JOIN Tipos T ON T.tipid = C.tipid " + "WHERE C.cliid = ?";

		try (Connection con = Conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, cliid);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					reg.setCliid(rs.getInt(1));
					reg.setClinombre(rs.getString(2));
					reg.setCliApellidos(rs.getString(3));
					reg.setCliSexo(rs.getString(4).charAt(0));
					reg.setCliLimiteCredito(rs.getDouble(5));
					reg.setTipid(rs.getInt(6));
					reg.setTipnombre(rs.getString(7));
				}
			}
		}
		return reg;
	}

	// 3. Actualizar un registro existente (ID debe ser entero positivo)
	public static int actualizar(Cliente reg) throws Exception {
		if (reg == null) {
			throw new Exception("No se recibieron datos del cliente para actualizar.");
		}
		if (!Validaciones.esEnteroPositivo(String.valueOf(reg.getCliid()))) {
			throw new Exception("El ID del cliente a actualizar debe ser un número entero positivo.");
		}
		return ejecutarMantenimiento(reg);
	}

	// 4. Eliminar un registro en la tabla Clientes
	public static void eliminar(int cliid) throws Exception {
		if (!Validaciones.esEnteroPositivo(String.valueOf(cliid))) {
			throw new Exception("El ID del cliente a eliminar debe ser un número entero positivo.");
		}

		String sql = "DELETE FROM Clientes WHERE cliid = ?";

		try (Connection con = Conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, cliid);
			ps.executeUpdate();
		}
	}

	// 5. Consulta general con filtros por texto y combos
	public static ArrayList<Cliente> consultar(String nombre, String apellidos, String sexo, int tipid)
			throws Exception {
		boolean filtrarSexo = !Validaciones.esVacio(sexo) && !sexo.trim().equalsIgnoreCase("TODOS");
		if (filtrarSexo && !Validaciones.esSexoValido(sexo)) {
			throw new Exception("El filtro de sexo debe ser 'M', 'F' o 'TODOS'.");
		}

		boolean filtrarTipo = Validaciones.esEnteroPositivo(String.valueOf(tipid));
		ArrayList<Cliente> lista = new ArrayList<>();

		String sql = "SELECT C.cliid, C.clinombre, C.cliApellidos, C.cliSexo, "
				+ "C.cliLimiteCredito, T.tipid, T.tipnombre " + "FROM Clientes C "
				+ "INNER JOIN Tipos T ON T.tipid = C.tipid " + "WHERE C.clinombre LIKE ? "
				+ "AND C.cliApellidos LIKE ? ";

		if (filtrarSexo) {
			sql += "AND C.cliSexo = ? ";
		}
		if (filtrarTipo) {
			sql += "AND C.tipid = ? ";
		}
		sql += "ORDER BY C.cliid";

		try (Connection con = Conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, "%" + (Validaciones.esVacio(nombre) ? "" : nombre.trim()) + "%");
			ps.setString(2, "%" + (Validaciones.esVacio(apellidos) ? "" : apellidos.trim()) + "%");

			int pos = 3;
			if (filtrarSexo) {
				ps.setString(pos++, sexo.trim().toUpperCase());
			}
			if (filtrarTipo) {
				ps.setInt(pos++, tipid);
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Cliente reg = new Cliente();
					reg.setCliid(rs.getInt(1));
					reg.setClinombre(rs.getString(2));
					reg.setCliApellidos(rs.getString(3));
					reg.setCliSexo(rs.getString(4).charAt(0));
					reg.setCliLimiteCredito(rs.getDouble(5));
					reg.setTipid(rs.getInt(6));
					reg.setTipnombre(rs.getString(7));
					lista.add(reg);
				}
			}
		}
		return lista;
	}

	// Método interno compartido por guardar() y actualizar()
	private static int ejecutarMantenimiento(Cliente reg) throws Exception {
		if (Validaciones.esVacio(reg.getClinombre()) || !Validaciones.LongitudValida(reg.getClinombre(), 50)) {
			throw new Exception("El nombre es obligatorio y no debe exceder los 50 caracteres.");
		}
		if (Validaciones.esVacio(reg.getCliApellidos()) || !Validaciones.LongitudValida(reg.getCliApellidos(), 50)) {
			throw new Exception("Los apellidos son obligatorios y no deben exceder los 50 caracteres.");
		}

		String sexo = String.valueOf(reg.getCliSexo()).toUpperCase();
		if (!Validaciones.esSexoValido(sexo)) {
			throw new Exception("El sexo del cliente debe ser 'M' o 'F'.");
		}
		if (!Validaciones.esDecimalValido(String.valueOf(reg.getCliLimiteCredito()))) {
			throw new Exception("El límite de crédito debe ser un número válido mayor o igual a 0.");
		}
		if (!Validaciones.esEnteroPositivo(String.valueOf(reg.getTipid()))) {
			throw new Exception("Debe seleccionar un tipo de cliente válido.");
		}

		String sql = "EXEC Sp_MantCli ?,?,?,?,?,?";

		try (Connection con = Conectar(); CallableStatement ps = con.prepareCall(sql)) {

			ps.setInt(1, reg.getCliid());
			ps.registerOutParameter(1, Types.INTEGER);
			ps.setString(2, reg.getClinombre().trim());
			ps.setString(3, reg.getCliApellidos().trim());
			ps.setString(4, sexo);
			ps.setDouble(5, reg.getCliLimiteCredito());
			ps.setInt(6, reg.getTipid());

			ps.execute();

			int idGenerado = ps.getInt(1);
			reg.setCliid(idGenerado);
			return idGenerado;
		}
	}
}