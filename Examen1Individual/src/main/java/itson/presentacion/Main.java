/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package itson.presentacion;

import itson.entidades.fachada.Dominio;
import itson.entidades.fachada.IDominio;
import itson.presentacion.control.ControlComprarProducto;
import itson.presentacion.modelo.Modelo;
import itson.presentacion.vista.IU_ComprarProducto;

/**
 *
 * @author Dana Chavez
 */
public class Main {

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                // Crear e inicializar el sistema
                IDominio dominio = new Dominio();
                Modelo modelo = new Modelo(dominio);
                ControlComprarProducto control = new ControlComprarProducto(modelo);
                IU_ComprarProducto vista = new IU_ComprarProducto(control);

                modelo.subscribe(vista);
                System.out.println("DEBUG Main: Vista suscrita al modelo");

                vista.setVisible(true);

                // Cargar estado inicial
                vista.update(modelo);
            }
        });
    }

}
