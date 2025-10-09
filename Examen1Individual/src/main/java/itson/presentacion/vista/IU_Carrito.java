/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package itson.presentacion.vista;

import itson.entidades.DTOs.CompraDTO;
import itson.entidades.DTOs.ProductoDTO;
import itson.entidades.DTOs.ProductoEnCarritoDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 *
 * @author Dana Chavez
 */
public class IU_Carrito extends javax.swing.JPanel {

    public interface ProcederPagoListener {
        void onProcederPago();
    }

    // Cambiamos int por String para el productoId
    public interface CantidadListener {
        void onIncrementarCantidad(String productoId);
        void onDecrementarCantidad(String productoId);
    }

    private ProcederPagoListener procederPagoListener;
    private CantidadListener cantidadListener;

    private JButton btnProcederPago;
    private JPanel panelProductos;
    private JScrollPane scroll;
    private JLabel lblTotal;

    public IU_Carrito() {
        initComponents();
        initComponentsAdicionales();
    }

    public void setProcederPagoListener(ProcederPagoListener listener) {
        this.procederPagoListener = listener;
    }

    public void setCantidadListener(CantidadListener listener) {
        this.cantidadListener = listener;
    }

    private void initComponentsAdicionales() {
        setLayout(new BorderLayout());
        setBackground(new Color(27, 27, 27));

        JLabel lblTitulo = new JLabel("Carrito de compras");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(0xE4E4E4));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));

        panelProductos = new JPanel();
        panelProductos.setLayout(new BoxLayout(panelProductos, BoxLayout.Y_AXIS));
        panelProductos.setBackground(new Color(27, 27, 27));

        scroll = new JScrollPane(panelProductos);
        scroll.setBorder(null);
        scroll.setBackground(new Color(27, 27, 27));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Botón proceder al pago
        btnProcederPago = new JButton("Proceder al pago");
        btnProcederPago.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnProcederPago.setBackground(new Color(0x5B4B70));
        btnProcederPago.setForeground(new Color(0xE4E4E4));
        btnProcederPago.setFocusPainted(false);
        btnProcederPago.setBorderPainted(false);
        btnProcederPago.setPreferredSize(new Dimension(200, 50));
        btnProcederPago.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnProcederPago.setEnabled(false);

        btnProcederPago.addActionListener(e -> {
            if (procederPagoListener != null) {
                procederPagoListener.onProcederPago();
            }
        });

        // Label para mostrar el total
        lblTotal = new JLabel("Total: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(new Color(0xE4E4E4));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel panelBoton = new JPanel(new BorderLayout());
        panelBoton.setBackground(new Color(27, 27, 27));
        panelBoton.add(lblTotal, BorderLayout.WEST);
        panelBoton.add(btnProcederPago, BorderLayout.EAST);

        add(lblTitulo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBoton, BorderLayout.SOUTH);
    }

    // Muestra los productos del carrito usando CompraDTO
    public void actualizar(CompraDTO carrito) {
        System.out.println("DEBUG IU_Carrito: Actualizando carrito - " + (carrito != null ? carrito.getProductos().size() + " productos" : "NULL"));

        panelProductos.removeAll();

        if (carrito == null || carrito.getProductos().isEmpty()) {
            System.out.println("DEBUG IU_Carrito: Carrito vacío o nulo");
            JLabel lblVacio = new JLabel("Tu carrito está vacío.");
            lblVacio.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            lblVacio.setForeground(new Color(0xE4E4E4));
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelProductos.add(lblVacio);
            btnProcederPago.setEnabled(false);
            lblTotal.setText("Total: $0.00");
        } else {
            System.out.println("DEBUG IU_Carrito: Mostrando " + carrito.getProductos().size() + " productos");
            btnProcederPago.setEnabled(true);
            lblTotal.setText(String.format("Total: $%.2f", carrito.getTotal()));

            for (ProductoEnCarritoDTO item : carrito.getProductos()) {
                System.out.println("DEBUG IU_Carrito: Agregando producto - " + item.getProducto().getNombre());
                JPanel panelItem = crearPanelProducto(item);
                panelProductos.add(panelItem);
                panelProductos.add(Box.createVerticalStrut(10));
            }
        }

        panelProductos.revalidate();
        panelProductos.repaint();
        System.out.println("DEBUG IU_Carrito: Carrito actualizado en UI");
    }

    private JPanel crearPanelProducto(ProductoEnCarritoDTO item) {
        ProductoDTO producto = item.getProducto();
        int cantidad = item.getCantidad();
        double subtotal = item.getSubtotal();
        
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setPreferredSize(new Dimension(400, 150));
        panel.setMaximumSize(new Dimension(400, 150));
        panel.setBackground(new Color(0x1B1B1B));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Imagen placeholder
        JLabel lblImagen = new JLabel();
        lblImagen.setPreferredSize(new Dimension(80, 120));
        lblImagen.setOpaque(true);
        lblImagen.setBackground(new Color(0x2E2E2E));
        lblImagen.setBorder(BorderFactory.createLineBorder(new Color(0x3C3C3C)));
        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
        lblImagen.setVerticalAlignment(SwingConstants.CENTER);

        // Panel de información
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel lblNombre = new JLabel(producto.getNombre());
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNombre.setForeground(new Color(0xE4E4E4));

        JLabel lblAutor = new JLabel("Autor: " + producto.getAutor());
        lblAutor.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAutor.setForeground(new Color(0xE4E4E4));

        JLabel lblSubtotal = new JLabel(String.format("Subtotal: $%.2f", subtotal));
        lblSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSubtotal.setForeground(new Color(0xE4E4E4));

        // Panel cantidad (+ / -)
        JPanel cantidadPanel = new JPanel();
        cantidadPanel.setOpaque(false);
        
        JButton btnMenos = new JButton("-");
        JButton btnMas = new JButton("+");
        JLabel lblCantidadValor = new JLabel(String.valueOf(cantidad), SwingConstants.CENTER);

        configurarBotonCantidad(btnMenos);
        configurarBotonCantidad(btnMas);
        lblCantidadValor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCantidadValor.setForeground(new Color(0xE4E4E4));
        lblCantidadValor.setPreferredSize(new Dimension(30, 25));

        btnMenos.addActionListener(e -> {
            if (cantidadListener != null) 
                cantidadListener.onDecrementarCantidad(producto.getId());
        });
        
        btnMas.addActionListener(e -> {
            if (cantidadListener != null) 
                cantidadListener.onIncrementarCantidad(producto.getId());
        });

        cantidadPanel.add(btnMenos);
        cantidadPanel.add(lblCantidadValor);
        cantidadPanel.add(btnMas);

        infoPanel.add(lblNombre);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblAutor);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(cantidadPanel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblSubtotal);

        panel.add(lblImagen, BorderLayout.WEST);
        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private void configurarBotonCantidad(JButton boton) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 8));
        boton.setBackground(new Color(0x5B4B70));
        boton.setForeground(new Color(0xE4E4E4));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setPreferredSize(new Dimension(30, 25));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 493, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 982, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
