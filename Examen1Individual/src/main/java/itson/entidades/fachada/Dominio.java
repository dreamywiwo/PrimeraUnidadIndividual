/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.entidades.fachada;

import itson.entidades.Compra;
import itson.entidades.Producto;
import itson.entidades.Tarjeta;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Dana Chavez
 */
public class Dominio implements IDominio {
    // Datos mock para productos
    private List<Producto> productos = Arrays.asList(
        new Producto("1", "El Principito", "principito.jpg", "Antoine de Saint-Exupéry", 150.0),
        new Producto("2", "Cien años de soledad", "cien_anos.jpg", "Gabriel García Márquez", 300.0),
        new Producto("3", "1984", "1984.jpg", "George Orwell", 200.0),
        new Producto("4", "Don Quijote de la Mancha", "quijote.jpg", "Miguel de Cervantes", 250.0)
    );
    
    // Datos mock para tarjetas
    private List<Tarjeta> tarjetas = Arrays.asList(
        new Tarjeta("1", "1234-5678-9012-3456", "Banco Azteca", "Ciudad de México", "1"),
        new Tarjeta("2", "6543-2109-8765-4321", "BBVA", "Monterrey", "1"),
        new Tarjeta("3", "9876-5432-1098-7654", "Santander", "Guadalajara", "1")
    );
    
    private Compra carritoActual;

    @Override
    public Producto obtenerProductoPorId(String productoId) {
        return productos.stream()
                .filter(p -> p.getId().equals(productoId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Producto> obtenerTodosLosProductos() {
        return new ArrayList<>(productos); 
    }

    @Override
    public List<Tarjeta> obtenerTarjetasCliente(String clienteId) {
        return tarjetas.stream()
                .filter(t -> t.getCliente().equals(clienteId))
                .toList();
    }

    @Override
    public Tarjeta obtenerDatosTarjeta(String tarjetaId) {
        return tarjetas.stream()
                .filter(t -> t.getId().equals(tarjetaId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void agregarProductoACarrito(String clienteId, Producto producto) {
        System.out.println("DEBUG Dominio: Agregando producto al carrito - " + producto.getNombre());

        if (carritoActual == null) {
            System.out.println("DEBUG Dominio: Creando nuevo carrito para cliente " + clienteId);
            carritoActual = new Compra(clienteId);
        }
        carritoActual.agregarProducto(producto);

        System.out.println("DEBUG Dominio: Carrito ahora tiene " + carritoActual.getProductos().size() + " productos");
    }

    @Override
    public Compra obtenerCarrito(String clienteId) {
        System.out.println("DEBUG Dominio: Obteniendo carrito para cliente " + clienteId);
        if (carritoActual != null) {
            System.out.println("DEBUG Dominio: Carrito devuelto con " + carritoActual.getProductos().size() + " productos");
        } else {
            System.out.println("DEBUG Dominio: Carrito es NULL");
        }
        return carritoActual;
    }

    @Override
    public void limpiarCarrito(String clienteId) {
        System.out.println("DEBUG Dominio.limpiarCarrito: Limpiando carrito para cliente " + clienteId);
        if (carritoActual != null && carritoActual.getClienteId().equals(clienteId)) {
            carritoActual.limpiarCarrito();
        }
        System.out.println("DEBUG Dominio.limpiarCarrito: Carrito después de limpiar: " + 
            (carritoActual != null ? carritoActual.getProductos().size() + " productos" : "null"));
    }

    @Override
    public Compra realizarPago(String clienteId, String tarjetaId) {
        System.out.println("DEBUG Dominio.realizarPago: Iniciando pago para cliente " + clienteId + " con tarjeta " + tarjetaId);

        Compra carrito = obtenerCarrito(clienteId);
        Tarjeta tarjeta = obtenerDatosTarjeta(tarjetaId);

        System.out.println("DEBUG Dominio.realizarPago: Carrito: " + (carrito != null ? carrito.getProductos().size() + " productos" : "null"));
        System.out.println("DEBUG Dominio.realizarPago: Tarjeta: " + (tarjeta != null ? tarjeta.getId() : "null"));

        if (carrito != null && tarjeta != null && !carrito.getProductos().isEmpty()) {
            System.out.println("DEBUG Dominio.realizarPago: Creando nuevo ticket de compra");

            Compra ticket = new Compra(clienteId);

            // Copiar todos los productos del carrito al ticket
            for (Map.Entry<Producto, Integer> entry : carrito.getProductosCantidad().entrySet()) {
                Producto producto = entry.getKey();
                int cantidad = entry.getValue();
                ticket.agregarProducto(producto, cantidad); 
            }

            ticket.setTarjetaUsada(tarjeta);
            ticket.setPagada(true);
            ticket.setIdTransaccion("TXN-" + System.currentTimeMillis());

            // Limpiar el carrito actual
            limpiarCarrito(clienteId);

            System.out.println("DEBUG Dominio.realizarPago: Ticket creado. Pagada: " + ticket.isPagada());
            System.out.println("DEBUG Dominio.realizarPago: Productos en ticket: " + ticket.getProductos().size());
            System.out.println("DEBUG Dominio.realizarPago: ID Transacción: " + ticket.getIdTransaccion());
            return ticket;
        }

        System.out.println("DEBUG Dominio.realizarPago: No se pudo realizar el pago");
        return null;
    }
    
    @Override
    public boolean validarCarritoNoVacio(String clienteId) {
        Compra carrito = obtenerCarrito(clienteId);
        return carrito != null && !carrito.getProductos().isEmpty();
    }
    
    @Override
    public void incrementarCantidadProducto(String clienteId, String productoId) {
        Compra carrito = obtenerCarrito(clienteId);
        Producto producto = obtenerProductoPorId(productoId);
        if (carrito != null && producto != null) {
            carrito.incrementarCantidad(producto);
        }
    }
    
    @Override
    public void decrementarCantidadProducto(String clienteId, String productoId) {
        Compra carrito = obtenerCarrito(clienteId);
        Producto producto = obtenerProductoPorId(productoId);
        if (carrito != null && producto != null) {
            carrito.decrementarCantidad(producto);
        }
    }
}