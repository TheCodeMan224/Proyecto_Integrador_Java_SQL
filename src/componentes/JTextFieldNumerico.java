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

public class JTextFieldNumerico extends JTextField{

	//parametro serializable
	private static final long serialVersionUID = 1L;
	
	private int tamanio;//limite maximo de caracteres 
	private boolean permitirDecimales;//indica si se permiten numeros decimales
	private boolean isValidNumero;//indica si el valor actual es valido
	private final Color defaultBorderColor;//Color original del borde del campo
	
	//primer contructor que usa un limite muy grande por defecto
	public JTextFieldNumerico(){
		this(Integer.MAX_VALUE);
	}

    //segundo contructor que recibe cuantos digitos maximos se permiten
	public JTextFieldNumerico(int columns) {
		//creamos la caja de texto de JTextField y guarda el limite maximo de caracteres
		super();
		this.tamanio=columns;
		//revisamos si el tema trae color de borde, si no tiene le ponemos gris
		this.defaultBorderColor =UIManager.getColor("TextField.borderColor")!=null
				? UIManager.getColor("TextField.borderColor")
						:Color.GRAY;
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
	
	public void initCustomBehavior() {
		//si no tiene definido un ancho de columnas, se le asigna 10 por defecto
		if (this.getColumns() == 0) {
			this.setColumns(10);
		}
		
		//detecta el focus dentro del cuadro de texto
		this.addFocusListener(new FocusAdapter(){
			public void focusLost(FocusEvent e) {
				//valida el contenido al salir del campo
				validateCurrentNumero();
			}
			
			public void focusGained(FocusEvent e) {
				//revisa que el cuadro de texto este vacio
				if(getText().trim().isEmpty()) {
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
		if(texto.isEmpty()) {
			return null;
		}
		try {
			//convierte el texto a numero entero
			return Integer.valueOf(texto);
		}catch(NumberFormatException e) {
			//si no se puede convertir regresa null
			return null;
		}
	}
	
	public void setValor(Integer valor) {
		//si el valor  no tiene datos, deja vacio el cuadro de texto desde el codigo
		if(valor==null) {
			setText("");
			//regresa el borde a su color normal
			resetVisualState();
		}else {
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
		if(texto.isEmpty() || texto.equals(".")) {
			return null;
		}
		try {
			//convierte el texto a numero decimal
			return Double.valueOf(texto);
		}catch(NumberFormatException e) {
			//si no se puede convertir regresa null
			return null;
		}
	}

	public void setValorDecimal(Double valor) {
		//si el valor no tiene datos, deja vacio el cuadro de texto desde el codigo
		if(valor == null) {
			setText("");
			//regresa el borde a su color normal
			resetVisualState();
		}else {
			//convierte el numero decimal a texto y lo muestra en el campo
			setText(String.valueOf(valor));
			//marca el campo como valido
			markAsValid();
		}
	}
	
	public boolean validateCurrentNumero() {
		//obtiene el texto sin espacios al inicio y al fin
		String texto = getText().trim();
		
		//si esta vacio restaura el borde normal
		if(texto.isEmpty()) {
			resetVisualState();
			return true;
		}
		try {
			//comprueba que el texto sea un numero valido segun si acepta decimales o no
			if(permitirDecimales) {
				Double.parseDouble(texto);
			}else {
				Integer.parseInt(texto);
			}
			//lo marca como valido
			markAsValid();
			return true;
		}catch(NumberFormatException e){
			//si falla la conversión lo marca como invalido
			markAsInvalid();
			return false;
		}
	}
	
	//devuelve si el campo pasó la ultima validación
	public boolean isValidNumero() {
		return isValidNumero;
	}
	
	//si el campo esta en estado valido lo cambiamos a borde verde
	private void markAsValid() {
		this.isValidNumero=true;
		this.setBorder(BorderFactory.createLineBorder(new Color(40,167,69), 1));
	}
	
	//si el campo esta en estado invalido lo cambiamos a borde rojo
	private void markAsInvalid() {
		this.isValidNumero=false;
		this.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
	}
	
	//regresa el borde a su color normal y quita la marca de valido
	private void resetVisualState() {
		this.isValidNumero=false;
		this.setBorder(BorderFactory.createLineBorder(defaultBorderColor, 1));
	}
	
	//clase que extiende de DocumentFilter que revisa y filtra el texto numerico en tiempo real
	private class NumericoFilter extends DocumentFilter{
		//se ejecuta al insertar texto nuevo en el documento
		@Override
		public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
				throws BadLocationException {
			//si no hay texto nuevo no hace nada
			if(string == null || string.isEmpty()) {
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
			if(text == null) {
				text = "";
			}
			String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
			String sinReemplazo = actual.substring(0, offset) + actual.substring(offset + length);
			boolean yaTienePunto = permitirDecimales && sinReemplazo.indexOf('.') >= 0;

			//usa el metodo limpiarTexto al texto nuevo
			String limpio = limpiarTexto(text, yaTienePunto);
			//si se intento escribir o pegar algo no numerico, avisa y no refleja nada
			if(!text.isEmpty() && limpio.isEmpty()) {
				Toolkit.getDefaultToolkit().beep();
				return;
			}
			int longitudActual = fb.getDocument().getLength();
			int espacioDisponible = tamanio - (longitudActual - length);
			if(espacioDisponible <= 0 && !limpio.isEmpty()) {
				Toolkit.getDefaultToolkit().beep();
				return;
			}
			if(limpio.length() > espacioDisponible) {
				Toolkit.getDefaultToolkit().beep();
				limpio = limpio.substring(0, Math.max(0, espacioDisponible));
			} else if(limpio.length() < text.length()) {
				Toolkit.getDefaultToolkit().beep();
			}
			//escribe el texto limpio en el documento
			super.replace(fb, offset, length, limpio, attrs);
		}
		
		//se eejcuta al borrar texto del documento
		@Override
		public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
			super.remove(fb, offset, length);
		}
		
		//conserva digitos númericos (y un punto si permitirDecimales esta activo) y corta si supera el tamaño
		private String limpiarTexto(String texto, boolean yaTienePunto) {
		    //usamos el StringBuilder para ir creando el texto limpio
			StringBuilder sb = new StringBuilder();
			boolean puntoUsado = yaTienePunto;
			//recorre todo el texto
			for(int i=0; i<texto.length(); i++) {
				char c = texto.charAt(i);
				if(permitirDecimales && c == ',') {
					c = '.';
				}
				//revisa que el caracter sea un digito, si lo es, lo agrega al StringBuilder(sb)
				if(Character.isDigit(c)) {
					sb.append(c);
				} else if(permitirDecimales && c == '.' && !puntoUsado) {
					sb.append(c);
					puntoUsado = true;
				}
			}
			//si lo que guardamos supera el limite, lo recorta al tamanio, si no, lo deja como esta
			if(sb.length()>tamanio) {
				sb.setLength(tamanio);
			}
			//convierte el StringBuilder a string y lo devuelve
			return sb.toString();
		}
	}

}