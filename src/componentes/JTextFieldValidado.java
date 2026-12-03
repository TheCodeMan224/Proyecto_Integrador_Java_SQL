package componentes;

import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class JTextFieldValidado extends JTextField {

	//identificador, ya que implementa serializable
	private static final long serialVersionUID = 1L;

	private int tamanio; //guarda el maximo de caracteres permitidos en el campo
	private boolean mayusculas; //identifica si el texto debe convertirse automaticamente a mayuscula
	private boolean obligatorio; //para indicar si el campo no puede quedarse vacío
	private boolean soloLetras; //indica si solo se permiten letras y espacios
	public boolean isValidCampo; //guarda el resultado de la ultima validación
	private final Color defaultBorderColor; //guarda el color original del campo antes de cambiarlo a verde, rojo o amarillo

	//primer constructor que usa un limite muy grande por defecto
	public JTextFieldValidado() {
		this(Integer.MAX_VALUE);
	}

	//segundo constructor que recibe cuantas letras maximo se permiten
	public JTextFieldValidado(int columns) {
		//creamos la caja de texto de JTextField y guarda el limite maximo de caracteres
		super();
		this.tamanio = columns;
		//revisamos si el tema trae color de borde, si no tiene le ponemos gris
		this.defaultBorderColor = UIManager.getColor("TextField.borderColor") != null
				? UIManager.getColor("TextField.borderColor")
				: Color.GRAY;
		//le ponemos filtro al documento del campo para controlar mayusculas y limite de letras
		((AbstractDocument) getDocument()).setDocumentFilter(new TextoValidadoFilter());
		initCustomBehavior();
	}

	//metodos get y set de tamanio(devuelve y cambia el limite maximo de caracteres)
	public int getTamanio() {
		return tamanio;
	}

	public void setTamanio(int tamanio) {
		this.tamanio = tamanio;
	}

	//lo usamos para saber si esta activado pasar a mayusculas
	public boolean isMayusculas() {
		return mayusculas;
	}

	//activa o desactiva las mayusculas
	public void setMayusculas(boolean mayusculas) {
		this.mayusculas = mayusculas;
	}

	//lo usamos para saber si el campo es obligatorio
	public boolean isObligatorio() {
		return obligatorio;
	}

	//lo usamos para cambiar si el campo es obligatorio o no
	public void setObligatorio(boolean obligatorio) {
		this.obligatorio = obligatorio;
	}

	//devuelve si solo se permiten letras y espacios
	public boolean isSoloLetras() {
		return soloLetras;
	}

	//activa o desactiva permitir solo letras y espacios
	public void setSoloLetras(boolean soloLetras) {
		this.soloLetras = soloLetras;
	}

	//lo usamos para saber si el campo pasó la validación
	public boolean isValidCampo() {
		return isValidCampo;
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
				//al salir del campo sin escribir se marca en rojo si es obligatorio y esta vacio
				validarCampo(false);
			}

			@Override
			public void focusGained(FocusEvent e) {
				//revisa que el cuadro de texto este vacio al entrar
				if (getText().trim().isEmpty()) {
					resetVisualState();
				}
			}
		});
	}

	//evalua si el campo pasó la validación al salir del campo
	public boolean validarCampo() {
		return validarCampo(false);
	}

	//evalua si el campo pasó la validación; si es al intentar guardar y esta vacio, marca en amarillo
	public boolean validarCampo(boolean alGuardar) {
		//quita los espacios en blanco al inicio y al final
		String texto = getText().trim();

		//pregunta si es obligatorio y si esta vacio
		if (obligatorio && texto.isEmpty()) {
			if (alGuardar) {
				//si no le picaron o no escribieron nada e intentaron guardar, se pone amarillo
				markAsWarning();
			} else {
				//si le picaron, no escribieron nada y se salieron, se pone rojo
				markAsInvalid();
			}
			return false;
		}

		//si ya tiene texto (o no es obligatorio), se pone verde
		markAsValid();
		return true;
	}

	//si el campo esta en estado valido lo cambiamos a borde verde
	private void markAsValid() {
		this.isValidCampo = true;
		this.setBorder(BorderFactory.createLineBorder(new Color(40, 167, 69), 1));
		repaint();
	}

	//si el campo esta en estado invalido lo cambiamos a borde rojo
	private void markAsInvalid() {
		this.isValidCampo = false;
		this.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
		repaint();
	}

	//si el campo esta vacio al intentar guardar lo cambiamos a borde amarillo
	private void markAsWarning() {
		this.isValidCampo = false;
		this.setBorder(BorderFactory.createLineBorder(new Color(255, 193, 7), 1));
		if (isDisplayable()) {
			paintImmediately(0, 0, getWidth(), getHeight());
		}
	}

	//regresa el borde a su color normal
	public void resetVisualState() {
		this.isValidCampo = false;
		this.setBorder(BorderFactory.createLineBorder(defaultBorderColor, 1));
		repaint();
	}

	//clase que extiende de DocumentFilter que revisa y filtra el texto que se escribe, borra o pega
	private class TextoValidadoFilter extends DocumentFilter {
		//se ejecuta cuando se intenta insertar texto nuevo
		@Override
		public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
				throws BadLocationException {
			//si no hay texto no hace nada y sale
			if (string == null) {
				return;
			}
			//usa el metodo replace para unificar el filtrado
			replace(fb, offset, 0, string, attr);
		}

		//se ejecuta cuando se reemplaza texto
		@Override
		public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
				throws BadLocationException {
			if (text == null) {
				text = "";
			}
			//usa el metodo limpiarTexto al texto nuevo
			String limpio = limpiarTexto(text);
			//si soloLetras esta activo y todo eran caracteres no permitidos, avisa y no refleja nada
			if (soloLetras && !text.isEmpty() && limpio.isEmpty()) {
				Toolkit.getDefaultToolkit().beep();
				return;
			}
			int longitudActual = fb.getDocument().getLength();
			int espacioDisponible = tamanio - (longitudActual - length);
			if (espacioDisponible <= 0 && !limpio.isEmpty()) {
				Toolkit.getDefaultToolkit().beep();
				return;
			}
			if (limpio.length() > espacioDisponible) {
				Toolkit.getDefaultToolkit().beep();
				limpio = limpio.substring(0, Math.max(0, espacioDisponible));
			} else if (soloLetras && limpio.length() < text.length()) {
				Toolkit.getDefaultToolkit().beep();
			}
			//escribe el texto limpio en el documento
			super.replace(fb, offset, length, limpio, attrs);
		}

		//se ejecuta cuando se borra texto
		@Override
		public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
			super.remove(fb, offset, length);
		}

		//ajusta el texto segun el formato de mayusculas y el tamaño maximo permitido
		private String limpiarTexto(String texto) {
			//si mayusculas esta activo, pasa el texto a mayusculas, si no lo deja igual
			String resultado = mayusculas ? texto.toUpperCase(Locale.ROOT) : texto;
			//si soloLetras esta activo, deja solo letras y espacios
			if (soloLetras) {
				StringBuilder sb = new StringBuilder();
				for (int i = 0; i < resultado.length(); i++) {
					char c = resultado.charAt(i);
					if (Character.isLetter(c) || Character.isSpaceChar(c)) {
						sb.append(c);
					}
				}
				resultado = sb.toString();
			}
			//revisar que la longitud del texto no supere el limite permitido
			if (resultado.length() > tamanio) {
				//si el texto se llega a pasar lo corta para dejarlo hasta el máximo permitido
				resultado = resultado.substring(0, tamanio);
			}
			//devuelve el resultado ya listo para mostrarse en el campo
			return resultado;
		}
	}
}