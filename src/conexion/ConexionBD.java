package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

//Clase que se encarga de la conexión con SQL Server: abre y cierra la conexión
//y comprueba que el usuario tenga los permisos que necesita.
public class ConexionBD {
	private static String servidor = "", baseDatos = "", usuario = "", password = "";

	// Conexión que se usa desde el login: guarda los datos que escribió el usuario,
	// se conecta y además valida los permisos antes de dejarlo entrar
	public static Connection Conectar(String srv, String bd, String usr, String pass) throws SQLException {
		// datos de conexion
		servidor = srv;
		baseDatos = bd;
		usuario = usr;
		password = pass;

		Connection con = Conectar();
		try {
			validarPermisos(con);
		} catch (SQLException e) {
			cerrar(con);
			throw e;
		}
		return con;
	}

	// Abre la conexión con los datos recibidos y guardados
	public static Connection Conectar() throws SQLException {
		String urlSQL = "jdbc:sqlserver://" + servidor + ":1433;databaseName=" + baseDatos + ";encrypt=false";
		return DriverManager.getConnection(urlSQL, usuario, password);
	}

	// Se comprueba que el usuario que inicia sesión tiene los permisos necesarios
	// para usar el programa
	public static void validarPermisos(Connection con) throws SQLException {
		String sql = "BEGIN TRAN " + "SELECT * FROM Clientes WHERE 1 = 0 " + "SELECT * FROM Tipos WHERE 1 = 0 "
				+ "UPDATE Clientes SET clinombre = clinombre WHERE 1 = 0 " + "DELETE FROM Clientes WHERE 1 = 0 "
				+ "DECLARE @id INT, @nom VARCHAR(50), @ape VARCHAR(50), @sex CHAR(1), @lim NUMERIC(12,2), @tip INT "
				+ "SELECT TOP 1 @id = cliid, @nom = clinombre, @ape = cliApellidos, @sex = cliSexo, @lim = cliLimiteCredito, @tip = tipid FROM Clientes "
				+ "EXEC Sp_MantCli @id OUTPUT, @nom, @ape, @sex, @lim, @tip " + "ROLLBACK TRAN";

		// try-with-resources: el Statement se cierra solo, incluso si falta algún permiso
		// y la ejecución lanza un error
		try (Statement st = con.createStatement()) {
			st.execute(sql);
		}
	}

	// Ciere de la conexión
	public static void cerrar(Connection con) throws SQLException {
		if (con != null) {
			con.close();
			System.out.println("Desconexion exitosa");
		}
	}
}