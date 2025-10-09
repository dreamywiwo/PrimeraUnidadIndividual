/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package itson.presentacion.vista;

import itson.entidades.DTOs.CompraDTO;
import itson.entidades.DTOs.ProductoDTO;
import itson.entidades.DTOs.TarjetaDTO;
import itson.presentacion.control.ControlComprarProducto;
import itson.presentacion.modelo.IModelo;
import itson.presentacion.modelo.IObserver;
import itson.presentacion.modelo.Modelo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseMotionAdapter;
import java.util.List;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

/**
 *
 * @author Dana Chavez
 */
public class IU_ComprarProducto extends javax.swing.JFrame implements IObserver {

    private IU_Producto panelProductos;
    private IU_Carrito panelCarrito;
    private IU_DatosCompra panelDatosCompra;

    private IU_SeleccionarTarjeta dialogoTarjeta;
    private boolean mostrandoDialogoTarjeta = false;

    private ControlComprarProducto control;
    private String clienteId = "1";

    private JPanel overlayPanel;

    public IU_ComprarProducto(ControlComprarProducto control) {
        this.control = control;

        initComponents();
        initCustomComponents();
        setLocationRelativeTo(null);
    }

    public interface ProductoListener {
        void onAgregarProducto(String productoId);
    }

    public interface TarjetaListener {
        void onSeleccionarTarjeta(String tarjetaId);
    }

    public interface PagoListener {
        void onPagar();
    }

    private void initCustomComponents() {
        // Panel de productos
        panelProductos = new IU_Producto();
        panelProductos.setListener(productoId -> {
            control.clickAgregarProductoAlCarrito(productoId, clienteId);
            System.out.println(productoId + " agregado al carro");
        });

        // Panel del carrito 
        panelCarrito = new IU_Carrito();
        panelCarrito.setProcederPagoListener(() -> {
            control.clickProcederPago(clienteId);
        });
        panelCarrito.setCantidadListener(new IU_Carrito.CantidadListener() {
            @Override
            public void onIncrementarCantidad(String productoId) {
                control.incrementarCantidadProducto(productoId, clienteId);
            }

            @Override
            public void onDecrementarCantidad(String productoId) {
                control.decrementarCantidadProducto(productoId, clienteId);
            }
        });

        // Diálogo de selección de tarjetas (modal)
        dialogoTarjeta = new IU_SeleccionarTarjeta(this, true);
        dialogoTarjeta.setListener(new IU_SeleccionarTarjeta.TarjetaListener() {
            @Override
            public void onSeleccionarTarjeta(String tarjetaId) {
                // Solo selección, sin confirmar
            }

            @Override
            public void onCancelar() {
                System.out.println("Selección de tarjeta cancelada");
                mostrandoDialogoTarjeta = false;

                // El diálogo se cierra automáticamente porque es modal
                // No necesitamos hacer nada más aquí
            }

            @Override
            public void onConfirmar(String tarjetaId) {
                System.out.println("Tarjeta confirmada: " + tarjetaId);
                mostrandoDialogoTarjeta = false;

                // El diálogo se cierra automáticamente porque es modal
                // Llamar al control para procesar la selección
                control.clickSeleccionarTarjeta(tarjetaId);
            }
        });

        // Panel de datos de compra (el panel que se muestra en la parte inferior)
        panelDatosCompra = new IU_DatosCompra();
        panelDatosCompra.setListener(new IU_DatosCompra.PagoListener() {
            @Override
            public void onPagar() {
                control.clickPagar(clienteId);
            }

            @Override
            public void onCancelar() {
                bloquearInterfaz(false);
                jPanelContenedorDatosCompra.setVisible(false);
                control.limpiarSeleccionTarjeta();
            }

            @Override
            public void onNuevaCompra() {
                bloquearInterfaz(false);
                jPanelContenedorDatosCompra.setVisible(false);
                control.limpiarParaNuevaCompra();
            }
        });

        // Configurar layout de los paneles
        jPanelContenedorProductos.setLayout(new BorderLayout());
        jPanelContenedorProductos.add(panelProductos, BorderLayout.CENTER);

        jPanelContenerCarrito.setLayout(new BorderLayout());
        jPanelContenerCarrito.add(panelCarrito, BorderLayout.CENTER);

        jPanelColorRosa.setLayout(new BorderLayout());

        // jPanelContenedorDatosCompra contendrá el panel de datos de compra
        jPanelContenedorDatosCompra.setLayout(new BorderLayout());
        jPanelContenedorDatosCompra.add(panelDatosCompra, BorderLayout.CENTER);

        jPanelContenedorDatosCompra.setVisible(false);

        overlayPanel = new JPanel();
        overlayPanel.setBackground(new Color(0, 0, 0, 100)); 
        overlayPanel.setOpaque(false);
        overlayPanel.setVisible(false);
        overlayPanel.setLayout(new BorderLayout()); 

        overlayPanel.setEnabled(false);

        getLayeredPane().add(overlayPanel, JLayeredPane.MODAL_LAYER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustarOverlay();
            }
        });

        // Ajustar overlay inicialmente
        ajustarOverlay();
    }

    private void ajustarOverlay() {
        if (overlayPanel != null) {
            overlayPanel.setBounds(0, 0, getWidth(), getHeight());
        }
    }

    /**
     * Actualiza la vista con el modelo
     */
    @Override
    public void update(IModelo context) {
        if (context instanceof Modelo) {
            Modelo modelo = (Modelo) context;

            List<ProductoDTO> productos = modelo.obtenerProductos();
            CompraDTO carrito = modelo.getCarrito();
            List<TarjetaDTO> tarjetas = modelo.getTarjetasCliente();
            TarjetaDTO tarjetaSeleccionada = modelo.getTarjetaSeleccionada();
            CompraDTO ticket = modelo.getTicket();
            String mensaje = modelo.getMensaje();

            System.out.println("Carrito: " + (carrito != null ? carrito.getProductos().size() + " productos" : "null"));
            System.out.println("Tarjeta seleccionada: " + (tarjetaSeleccionada != null ? "SÍ" : "NO"));
            System.out.println("Ticket: " + (ticket != null ? "SÍ" : "NO"));
            System.out.println("Mensaje: " + mensaje);

            // Actualizar paneles
            panelProductos.mostrarProductos(productos);
            panelCarrito.actualizar(carrito);
            panelDatosCompra.actualizar(tarjetaSeleccionada, ticket, mensaje);

            // Controlar visibilidad del panel de datos
            boolean mostrarPanelDatos = (tarjetaSeleccionada != null) || (ticket != null) || (mensaje != null);

            if (mostrarPanelDatos) {
                System.out.println("Mostrando panel de datos con overlay");
                bloquearInterfaz(true);
                jPanelContenedorDatosCompra.setVisible(true);
            } else {
                System.out.println("Ocultando panel de datos");
                bloquearInterfaz(false);
                jPanelContenedorDatosCompra.setVisible(false);
            }

            // Controlar diálogo de tarjetas
            if (ticket != null) {
                // Hay ticket - ocultar diálogo si está visible
                if (dialogoTarjeta.isVisible()) {
                    dialogoTarjeta.setVisible(false);
                }
                mostrandoDialogoTarjeta = false;
            } else if (tarjetas != null && !tarjetas.isEmpty() && 
                      tarjetaSeleccionada == null && 
                      !mostrandoDialogoTarjeta) {

                // Mostrar diálogo de tarjetas
                System.out.println("Mostrando diálogo de tarjetas");
                dialogoTarjeta.mostrarTarjetas(tarjetas);
                dialogoTarjeta.setVisible(true);
                mostrandoDialogoTarjeta = true;
            }
        }
    }
    
    /**
     * Bloquea o desbloquea la interfaz con el overlay.
     */
    private void bloquearInterfaz(boolean bloquear) {
        System.out.println("DEBUG: bloquearInterfaz(" + bloquear + ")");

        if (bloquear) {
            overlayPanel.setVisible(true);
            overlayPanel.setBounds(0, 0, getWidth(), getHeight());

            getLayeredPane().setLayer(jPanelContenedorDatosCompra, JLayeredPane.POPUP_LAYER);
            getLayeredPane().setLayer(overlayPanel, JLayeredPane.MODAL_LAYER);

            jPanelContenedorDatosCompra.setVisible(true);

            setInterfazActiva(false);
        } else {
            overlayPanel.setVisible(false);

            getLayeredPane().setLayer(jPanelContenedorDatosCompra, JLayeredPane.DEFAULT_LAYER);

            setInterfazActiva(true);
        }

        // Forzar repintado
        revalidate();
        repaint();
    }

    /**
     * Activa/desactiva componentes interactivos del fondo.
     */
    private void setInterfazActiva(boolean activa) {
        Component[] components = {
            jPanelContenedorProductos, 
            jPanelContenerCarrito, 
            jPanelColorRosa, 
            jPanelHeaderLogo
        };

        for (Component component : components) {
            component.setEnabled(activa);
            if (component instanceof JPanel) {
                setPanelEnabled((JPanel) component, activa);
            }
        }
    }

    private void setPanelEnabled(JPanel panel, boolean enabled) {
        panel.setEnabled(enabled);
        Component[] components = panel.getComponents();
        for (Component component : components) {
            component.setEnabled(enabled);
            if (component instanceof JPanel) {
                setPanelEnabled((JPanel) component, enabled);
            }
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanelContenerCarrito = new javax.swing.JPanel();
        jPanelHeaderLogo = new javax.swing.JPanel();
        jLabelLogo = new javax.swing.JLabel();
        jPanelColorRosa = new javax.swing.JPanel();
        jPanelContenedorDatosCompra = new javax.swing.JPanel();
        jPanelContenedorProductos = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(27, 27, 27));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanelContenerCarrito.setBackground(new java.awt.Color(27, 27, 27));
        jPanelContenerCarrito.setPreferredSize(new java.awt.Dimension(493, 982));

        javax.swing.GroupLayout jPanelContenerCarritoLayout = new javax.swing.GroupLayout(jPanelContenerCarrito);
        jPanelContenerCarrito.setLayout(jPanelContenerCarritoLayout);
        jPanelContenerCarritoLayout.setHorizontalGroup(
            jPanelContenerCarritoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 493, Short.MAX_VALUE)
        );
        jPanelContenerCarritoLayout.setVerticalGroup(
            jPanelContenerCarritoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 982, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelContenerCarrito, new org.netbeans.lib.awtextra.AbsoluteConstraints(1020, 0, -1, -1));

        jPanelHeaderLogo.setBackground(new java.awt.Color(27, 27, 27));
        jPanelHeaderLogo.setMinimumSize(new java.awt.Dimension(1019, 90));
        jPanelHeaderLogo.setPreferredSize(new java.awt.Dimension(1030, 90));
        jPanelHeaderLogo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabelLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/logo_examenind1.png"))); // NOI18N
        jPanelHeaderLogo.add(jLabelLogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, -1, 110));

        getContentPane().add(jPanelHeaderLogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1030, 90));

        jPanelColorRosa.setBackground(new java.awt.Color(255, 193, 204));
        jPanelColorRosa.setPreferredSize(new java.awt.Dimension(1020, 54));

        javax.swing.GroupLayout jPanelColorRosaLayout = new javax.swing.GroupLayout(jPanelColorRosa);
        jPanelColorRosa.setLayout(jPanelColorRosaLayout);
        jPanelColorRosaLayout.setHorizontalGroup(
            jPanelColorRosaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1020, Short.MAX_VALUE)
        );
        jPanelColorRosaLayout.setVerticalGroup(
            jPanelColorRosaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 50, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelColorRosa, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 1020, 50));

        jPanelContenedorDatosCompra.setPreferredSize(new java.awt.Dimension(1018, 328));

        javax.swing.GroupLayout jPanelContenedorDatosCompraLayout = new javax.swing.GroupLayout(jPanelContenedorDatosCompra);
        jPanelContenedorDatosCompra.setLayout(jPanelContenedorDatosCompraLayout);
        jPanelContenedorDatosCompraLayout.setHorizontalGroup(
            jPanelContenedorDatosCompraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1018, Short.MAX_VALUE)
        );
        jPanelContenedorDatosCompraLayout.setVerticalGroup(
            jPanelContenedorDatosCompraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 320, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelContenedorDatosCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 670, -1, 320));

        jPanelContenedorProductos.setBackground(new java.awt.Color(44, 44, 44));

        javax.swing.GroupLayout jPanelContenedorProductosLayout = new javax.swing.GroupLayout(jPanelContenedorProductos);
        jPanelContenedorProductos.setLayout(jPanelContenedorProductosLayout);
        jPanelContenedorProductosLayout.setHorizontalGroup(
            jPanelContenedorProductosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1020, Short.MAX_VALUE)
        );
        jPanelContenedorProductosLayout.setVerticalGroup(
            jPanelContenedorProductosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 850, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelContenedorProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 1020, 850));

        pack();
    }// </editor-fold>//GEN-END:initComponents
    
    /**
    * Muestra el panel de datos de compra y bloquea la interfaz de fondo
    */
   private void mostrarPanelDatosCompra() {
       jPanelContenedorDatosCompra.setVisible(true);
       bloquearInterfaz(true);
   }

   /**
    * Oculta el panel de datos de compra y desbloquea la interfaz
    */
   private void ocultarPanelDatosCompra() {
       jPanelContenedorDatosCompra.setVisible(false);
       bloquearInterfaz(false);
   }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabelLogo;
    private javax.swing.JPanel jPanelColorRosa;
    private javax.swing.JPanel jPanelContenedorDatosCompra;
    private javax.swing.JPanel jPanelContenedorProductos;
    private javax.swing.JPanel jPanelContenerCarrito;
    private javax.swing.JPanel jPanelHeaderLogo;
    // End of variables declaration//GEN-END:variables

}
