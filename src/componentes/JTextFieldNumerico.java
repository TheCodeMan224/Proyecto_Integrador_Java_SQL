package componentes;

import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class JTextFieldNumerico extends JTextField {

	//parametro serializable
	private static final long serialVersionUID = 1L;
	private static final int MAX_DECIMALES = 2;

	private int tamanio; //limite maximo de caracteres
	private boolean permitirDecimales; //indica si se permiten numeros decimales
	private boolean obligatorio; //indica si el campo no puede quedarse vacio al guardar
	private boolean isValidNumero; //indica si el valor actual es valido
	private final Color defaultBorderColor; //Color original del borde del campo

	//primer contructor que usa un limite muy grande por defecto
	public JTextFieldNumerico() {
		this(Integer.MAX_VALUE);
	}

	//segundo contructor que recibe cuantos digitos maximos se permiten
	public JTextFieldNumerico(int columns) {
		//creamos la caja de texto de JTextField y guarda el limite maximo de caracteres
		super();
		this.tamanio = columns;
		//revisamos si el tema trae color de borde, si no tiene le ponemos gris
		this.defaultBorderColor = UIManager.getColor("TextField.borderColor") != null
				? UIManager.getColor("TextField.borderColor")
				: Color.GRAY;
		//conecta con el filtro para permitir solo digitos numericos
		((AbstractDocument) getDocument()).setDocumentFilter(new NumericoFilter());
		initCustomBehavior();
	}

	//devuelve el limite máximo de caracteres
	public int getTamanio() {
		return tamanio;
	}

	//cambia el limite maximo de caracteres
	public void setTamanio(int tamanio) {
		this.tamanio = tamanio;
	}

	//devuelve si se permiten numeros decimales
	public boolean isPermitirDecimales() {
		return permitirDecimales;
	}

	//activa o desactiva permitir decimales
	public void setPermitirDecimales(boolean permitirDecimales) {
		this.permitirDecimales = permitirDecimales;
	}

	//devuelve si el campo es obligatorio
	public boolean isObligatorio() {
		return obligatorio;
	}

	//activa o desactiva si el campo es obligatorio
	public void setObligatorio(boolean obligatorio) {
		this.obligatorio = obligatorio;
	}

	public void initCustomBehavior() {
		//si no tiene definido un ancho de columnas, se le asigna 10 por defecto
		if (this.getColumns() == 0) {
			this.setColumns(10);
		}

		//detecta el focus dentro del cuadro de texto
		this.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				//valida el contenido al salir del campo
				validateCurrentNumero();
			}

			@Override
			public void focusGained(FocusEvent e) {
				//revisa que el cuadro de texto este vacio
				if (getText().trim().isEmpty()) {
					//si esta vacia, limpia el color y vuelve al borde normal
					resetVisualState();
				}
			}
		});
	}

	public Integer getValor() {
		//quitamos los espacios en blanco al inicio y al final
		String texto = getText().trim();
		//si esta vacio regresa null
		if (texto.isEmpty()) {
			return null;
		}
		try {
			//convierte el texto a numero entero
			return Integer.valueOf(texto);
		} catch (NumberFormatException e) {
			//si no se puede convertir regresa null
			return null;
		}
	}

	public void setValor(Integer valor) {
		//si el valor no tiene datos, deja vacio el cuadro de texto desde el codigo
		if (valor == null) {
			setText("");
			//regresa el borde a su color normal
			resetVisualState();
		} else {
			//convierte el numero a texto y lo muestra en el campo
			setText(String.valueOf(valor));
			//marca el campo como valido
			markAsValid();
		}
	}

	public Double getValorDecimal() {
		//quitamos los espacios en blanco al inicio y al final
		String texto = getText().trim();
		//si esta vacio o es solo un punto regresa null
		if (texto.isEmpty() || texto.equals(".")) {
			return null;
		}
		try {
			//convierte el texto a numero decimal
			return Double.valueOf(texto);
		} catch (NumberFormatException e) {
			//si no se puede convertir regresa null
			return null;
		}
	}

	public void setValorDecimal(Double valor) {
		//si el valor no tiene datos, deja vacio el cuadro de texto desde el codigo
		if (valor == null) {
			setText("");
			//regresa el borde a su color normal
			resetVisualState();
		} else {
			//convierte el numero decimal a texto con 2 decimales y lo muestra en el campo
			setText(String.format(java.util.Locale.US, "%.2f", valor));
			//marca el campo como valido
			markAsValid();
		}
	}

	public boolean validateCurrentNumero() {
		//obtiene el texto sin espacios al inicio y al fin
		String texto = getText().trim();

		//si esta vacio restaura el borde normal
		if (texto.isEmpty()) {
			resetVisualState();
			return true;
		}
		try {
			//comprueba que el texto sea un numero valido segun si acepta decimales o no
			if (permitirDecimales) {
				if (texto.equals(".") || !texto.matches("\\d+(\\.\\d{1,2})?")) {
					markAsInvalid();
					return false;
				}
				Double.parseDouble(texto);
			} else {
				Integer.parseInt(texto);
			}
			//lo marca como valido
			markAsValid();
			return true;
		} catch (NumberFormatException e) {
			//si falla la conversión lo marca como invalido
			markAsInvalid();
			return false;
		}
	}

	//evalua el campo numerico al intentar guardar; si es obligatorio y esta vacio, pinta en amarillo
	public boolean validarCampo(boolean alGuardar) {
		String texto = getText().trim();

		if (obligatorio && texto.isEmpty()) {
			if (alGuardar) {
				markAsWarning();
			} else {
				markAsInvalid();
			}
			return false;
		}

		return validateCurrentNumero();
	}

	//devuelve si el campo pasó la ultima validación
	public boolean isValidNumero() {
		return isValidNumero;
	}

	//si el campo esta en estado valido lo cambiamos a borde verde
	private void markAsValid() {
		this.isValidNumero = true;
		this.setBorder(BorderFactory.createLineBorder(new Color(40, 167, 69), 1));
		repaint();
	}

	//si el campo esta en estado invalido lo cambiamos a borde rojo
	private void markAsInvalid() {
		this.isValidNumero = false;
		this.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
		repaint();
	}

	//si el campo esta vacio al intentar guardar lo cambiamos a borde amarillo
	private void markAsWarning() {
		this.isValidNumero = false;
		this.setBorder(BorderFactory.createLineBorder(new Color(255, 193, 7), 1));
		if (isDisplayable()) {
			paintImmediately(0, 0, getWidth(), getHeight());
		}
	}

	//regresa el borde a su color normal y quita la marca de valido
	public void resetVisualState() {
		this.isValidNumero = false;
		this.setBorder(BorderFactory.createLineBorder(defaultBorderColor, 1));
		repaint();
	}

	//clase que extiende de DocumentFilter que revisa y filtra el texto numerico en tiempo real
	private class NumericoFilter extends DocumentFilter {
		//se ejecuta al insertar texto nuevo en el documento
		@Override
		public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
				throws BadLocationException {
			//si no hay texto nuevo no hace nada
			if (string == null || string.isEmpty()) {
				return;
			}
			//usa el metodo replace para unificar el filtrado
			replace(fb, offset, 0, string, attr);
		}

		//se ejecuta al reemplazar texto o escribir sobre una selección
		@Override
		public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
				throws BadLocationException {
			//si no hay texto nuevo no hace nada
			if (text == null) {
				text = "";
			}

			String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
			String antes = actual.substring(0, offset);
			String despues = actual.substring(offset + length);

			//filtra caracteres permitidos en el texto entrante
			StringBuilder filtrado = new StringBuilder();
			boolean tienePuntoEnBase = permitirDecimales && (antes + despues).indexOf('.') >= 0;
			boolean puntoAgregadoAqui = false;

			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				if (permitirDecimales && c == ',') {
					c = '.';
				}
				if (Character.isDigit(c)) {
					filtrado.append(c);
				} else if (permitirDecimales && c == '.' && !tienePuntoEnBase && !puntoAgregadoAqui) {
					filtrado.append(c);
					puntoAgregadoAqui = true;
				}
			}

			String nuevoTexto = filtrado.toString();
			//si se intento escribir o pegar algo no valido, avisa y no refleja nada
			if (!text.isEmpty() && nuevoTexto.isEmpty()) {
				Toolkit.getDefaultToolkit().beep();
				return;
			}

			String candidato = antes + nuevoTexto + despues;

			//si supera el tamaño maximo, recorta lo que quepa
			if (candidato.length() > tamanio) {
				int maxParaInsertar = tamanio - (antes.length() + despues.length());
				if (maxParaInsertar <= 0) {
					Toolkit.getDefaultToolkit().beep();
					return;
				}
				nuevoTexto = nuevoTexto.substring(0, Math.min(nuevoTexto.length(), maxParaInsertar));
				candidato = antes + nuevoTexto + despues;
				Toolkit.getDefaultToolkit().beep();
			}

			//si permiten decimales, bloquea cualquier resultado con mas de 2 decimales
			if (permitirDecimales && !candidato.isEmpty() && !candidato.equals(".")) {
				if (!candidato.matches("\\d+(\\.\\d{0," + MAX_DECIMALES + "})?")) {
					Toolkit.getDefaultToolkit().beep();
					return;
				}
			}

			//escribe el texto limpio en el documento
			super.replace(fb, offset, length, nuevoTexto, attrs);
		}

		//se eejcuta al borrar texto del documento
		@Override
		public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
			super.remove(fb, offset, length);
		}
	}

}