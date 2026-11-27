package com.tecnm.envios.componentes;

import javax.swing.JComboBox;

public class ComboTipoCliente extends JComboBox<Object> {

	//identificador serializable
	private static final long serialVersionUID = 1L;
	
	//constructo del combo
	public ComboTipoCliente() {
		//configura el componente
		initComponents();
		//carga los tipos al crear el combo
		cargarTipos();
	}
	
	//configuración inical del componente
	private void initComponents() {
		//texto que aparecerá al pasar el cursor
		setToolTipText("Selecciona un tipo de cliente");
	}
	
	//carga los elementos en el combo
	public void cargarTipos() {
		//limpia los elementos previos antes de llenar
		removeAllItems();
		
		/*try {
			ArrayList<Tipo> lista = TipoDAO.consultarTodos();
			for(Tipo t : lista) {
				addItem(t);
			}
		}catch(Exception e) {
			System.out.println("Error al cargar tipos:" + e.getMessage());
		}*/
	}

	//regresa el elemento seleccionado actualmente
	public Object getTipoSeleccionado() {
		
		return getSelectedItem();
	}
}
