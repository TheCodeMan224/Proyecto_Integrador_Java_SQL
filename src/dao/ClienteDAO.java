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

public class ClienteDAO extends ConexionBD {
	// Primero se realizan las validaciones antes de conectarse a la base de datos
	// para usar el método

	// Método para consultar en la base de datos en la tabla Clientes
	public static Cliente Consultar(int cliid) throws Exception {
		if (!Validaciones.esEnteroPositivo(String.valueOf(cliid))) {
			throw new Exception("El ID del cliente debe ser un número entero positivo.");
		}

		Cliente reg = new Cliente();
		Connection con = Conectar();

		String sql = "SELECT C.cliid, C.clinombre, C.cliApellidos, C.cliSexo, "
				+ "C.cliLimiteCredito, T.tipid, T.tipnombre " + "FROM Clientes C "
				+ "INNER JOIN Tipos T ON T.tipid = C.tipid " + "WHERE C.cliid = ?";

		PreparedStatement ps = con.prepareStatement(sql);
		ps.setInt(1, cliid);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			reg.setCliid(rs.getInt(1));
			reg.setClinombre(rs.getString(2));
			reg.setCliApellidos(rs.getString(3));
			reg.setCliSexo(rs.getString(4).charAt(0));
			reg.setCliLimiteCredito(rs.getDouble(5));
			reg.setTipid(rs.getInt(6));
			reg.setTipnombre(rs.getString(7));
		}
		rs.close();
		ps.close();
		con.close();
		return reg;
	}

	// Método para eliminar un registro en la base de datos en la tabla Clientes
	public static void Elimina(int cliid) throws Exception {
		if (!Validaciones.esEnteroPositivo(String.valueOf(cliid))) {
			throw new Exception("El ID del cliente a eliminar debe ser un número entero positivo.");
		}

		Connection con = Conectar();
		String sql = "DELETE FROM Clientes WHERE cliid = ?";

		PreparedStatement ps = con.prepareStatement(sql);
		ps.setInt(1, cliid);
		ps.executeUpdate();

		ps.close();
		con.close();
	}

	// Método para guardar un registro en la base de datos en la tabla Clientes
	public static int Guardar(Cliente reg) throws Exception {
		if (reg == null) {
			throw new Exception("No se recibieron datos del cliente para guardar.");
		}
		if (reg.getCliid() < 0) {
			throw new Exception("El ID del cliente no puede ser negativo.");
		}
		if (Validaciones.esVacio(reg.getClinombre()) || !Validaciones.LongitudValida(reg.getClinombre(), 50)) {
			throw new Exception("El nombre es obligatorio y no debe exceder los 50 caracteres.");
		}
		if (Validaciones.esVacio(reg.getCliApellidos()) || !Validaciones.LongitudValida(reg.getCliApellidos(), 50)) {
			throw new Exception("Los apellidos son obligatorios y no deben exceder los 50 caracteres.");
		}

		String sexo = String.valueOf(reg.getCliSexo()).toUpperCase(); // Lo ponemos en mayúscula para comparar solo en
																		// mayus
		if (!Validaciones.esSexoValido(sexo)) {
			throw new Exception("El sexo del cliente debe ser 'M' o 'F'.");
		}
		if (!Validaciones.esDecimalValido(String.valueOf(reg.getCliLimiteCredito()))) {
			throw new Exception("El límite de crédito debe ser un número válido mayor o igual a 0.");
		}
		if (!Validaciones.esEnteroPositivo(String.valueOf(reg.getTipid()))) {
			throw new Exception("Debe seleccionar un tipo de cliente válido.");
		}

		Connection con = Conectar();

		String sql = "EXEC Sp_MantCli ?,?,?,?,?,?";
		CallableStatement ps = con.prepareCall(sql); // Punto 1 en Explicaciones Callable
		ps.setInt(1, reg.getCliid());
		ps.registerOutParameter(1, Types.INTEGER); // Sirve para guardar el id del output. Punto 2 en Explicaciones
													// Types
		ps.setString(2, reg.getClinombre().trim());
		ps.setString(3, reg.getCliApellidos().trim());
		ps.setString(4, sexo);
		ps.setDouble(5, reg.getCliLimiteCredito());
		ps.setInt(6, reg.getTipid());

		ps.execute();

		int idGenerado = ps.getInt(1);
		reg.setCliid(idGenerado);

		ps.close();
		con.close();
		return idGenerado;
	}

	// Método para consulta general con filtros por texto y combos
	public static ArrayList<Cliente> ConsultarGeneral(String nombre, String apellidos, String sexo, int tipid)
			throws Exception {
		boolean filtrarSexo = !Validaciones.esVacio(sexo) && !sexo.trim().equalsIgnoreCase("TODOS");
		if (filtrarSexo && !Validaciones.esSexoValido(sexo)) {
			throw new Exception("El filtro de sexo debe ser 'M', 'F' o 'TODOS'.");
		}

		boolean filtrarTipo = Validaciones.esEnteroPositivo(String.valueOf(tipid));

		ArrayList<Cliente> lista = new ArrayList<>();
		Connection con = Conectar();

		String sql = "SELECT C.cliid, C.clinombre, C.cliApellidos, C.cliSexo, "
				+ "C.cliLimiteCredito, T.tipid, T.tipnombre " + "FROM Clientes C "
				+ "INNER JOIN Tipos T ON T.tipid = C.tipid " + "WHERE C.clinombre LIKE ? "
				+ "AND C.cliApellidos LIKE ? ";

		if (filtrarSexo) {
			sql = sql + "AND C.cliSexo = ? ";
		}
		if (filtrarTipo) {
			sql = sql + "AND C.tipid = ? ";
		}

		sql = sql + "ORDER BY C.cliid";

		PreparedStatement ps = con.prepareStatement(sql);

		ps.setString(1, "%" + (Validaciones.esVacio(nombre) ? "" : nombre.trim()) + "%");
		ps.setString(2, "%" + (Validaciones.esVacio(apellidos) ? "" : apellidos.trim()) + "%");

		int pos = 3; // Contador de qué signo de interrogación toca rellenar en el PreparedStatement
		if (filtrarSexo) {
			ps.setString(pos++, sexo.trim().toUpperCase());
		}
		if (filtrarTipo) {
			ps.setInt(pos++, tipid);
		}

		ResultSet rs = ps.executeQuery();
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

		rs.close();
		ps.close();
		con.close();
		return lista;
	}
}

//EXPLICACIONES
/*
 * - 1. No se utiliza el PrepareStatement porque en el método Guardar llamamos
 * al - procedimiento almacenado que nos regresa un output, en los otros métodos
 * - ejecutamos directamente líneas de sql, por eso se usa el PrepareStatement -
 * 2. Types es un catálogo oficial de Java que contiene constantes para -
 * representar los tipos de datos de SQL y poder traducirlos al lenguaje de -
 * Java, ya que, al llegar el valor del output, java no sabe qué tipo es, -
 * entonces con el Types le decimos qué tipo será
 */