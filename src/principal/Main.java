package principal;

import vistas.Estilo;
import vistas.FrmLogin;

public class Main {
	public static void main(String[] args) {
		Estilo.preparar();
		FrmLogin mainFrame = new FrmLogin();
		mainFrame.setVisible(true);
	}
}