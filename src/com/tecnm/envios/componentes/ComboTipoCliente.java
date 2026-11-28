package com.tecnm.envios.componentes;

import javax.swing.JComboBox;
import java.util.ArrayList;
import DAO.TipoDAO;
import entidades.Tipo;


public class ComboTipoCliente extends JComboBox<Tipo> {

	//identificador serializable
	private static final long serialVersionUID = 1L;
	
	//constructor del combo
	public ComboTipoCliente() {
		//configura el componente
		initComponents();
		//carga los tipos al crear el combo
		cargarTipos();
	}
	
	//configuración inicial del componente
	private void initComponents() {
		//texto que aparecerá al pasar el cursor
		setToolTipText("Selecciona un tipo de cliente");
	}
	
	//carga los elementos en el combo
	public void cargarTipos() {
		//limpia los elementos previos antes de llenar
		removeAllItems();
		
		try {
			ArrayList<Tipo> lista = TipoDAO.ConsultarTodos();
			for(Tipo t : lista) {
				addItem(t);
			}
		}catch(Exception e) {
			System.out.println("Error al cargar tipos:" + e.getMessage());
		}
	}

	//regresa el elemento seleccionado actualmente
	public Tipo getTipoSeleccionado() {
		
		return (Tipo) getSelectedItem();
	}
}
