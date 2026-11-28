package com.tienda.tienda.service;

import com.tienda.tienda.domain.EstadoFactura;
import com.tienda.tienda.domain.Factura;
import com.tienda.tienda.domain.Item;
import com.tienda.tienda.domain.Producto;
import com.tienda.tienda.domain.Usuario;
import com.tienda.tienda.domain.Venta;
import com.tienda.tienda.repository.FacturaRepository;
import com.tienda.tienda.repository.ProductoRepository;
import com.tienda.tienda.repository.VentaRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoService {

    private static final String CARRITO = "carrito";
    private final ProductoRepository productoRepository;
    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;

    public CarritoService(ProductoRepository productoRepository, FacturaRepository facturaRepository,
            VentaRepository ventaRepository) {
        this.productoRepository = productoRepository;
        this.facturaRepository = facturaRepository;
        this.ventaRepository = ventaRepository;
    }

    @SuppressWarnings("unchecked")
    public List<Item> obtenerCarrito(HttpSession session) {
        var carrito = (List<Item>) session.getAttribute(CARRITO);
        return carrito == null ? new ArrayList<>() : new ArrayList<>(carrito);
    }

    public void guardarCarrito(HttpSession session, List<Item> carrito) {
        session.setAttribute(CARRITO, carrito);
    }

    public void limpiarCarrito(HttpSession session) {
        session.removeAttribute(CARRITO);
    }

    public Item buscarItem(List<Item> carrito, Integer idProducto) {
        return carrito.stream()
                .filter(item -> item.getProducto().getIdProducto().equals(idProducto))
                .findFirst().orElse(null);
    }

    public void agregarProducto(List<Item> carrito, Integer idProducto) {
        Producto producto = buscarProducto(idProducto);
        Item item = buscarItem(carrito, idProducto);
        int cantidad = item == null ? 1 : item.getCantidad() + 1;
        validarExistencias(producto, cantidad);
        if (item == null) {
            carrito.add(new Item(producto, cantidad, producto.getPrecio()));
        } else {
            item.setCantidad(cantidad);
        }
    }

    public void actualizarCantidad(List<Item> carrito, Integer idProducto, int cantidad) {
        Item item = buscarItem(carrito, idProducto);
        if (item == null || cantidad < 1) {
            throw new IllegalArgumentException("Selecciona un producto del carrito y una cantidad mayor que cero.");
        }
        Producto producto = buscarProducto(idProducto);
        validarExistencias(producto, cantidad);
        item.setProducto(producto);
        item.setCantidad(cantidad);
    }

    private Producto buscarProducto(Integer idProducto) {
        return productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
    }

    private void validarExistencias(Producto producto, int cantidad) {
        if (!producto.isActivo() || producto.getExistencias() < cantidad) {
            throw new IllegalArgumentException("Existencias insuficientes para " + producto.getDescripcion() + ".");
        }
    }

    public void eliminarItem(List<Item> carrito, Integer idProducto) {
        carrito.removeIf(item -> item.getProducto().getIdProducto().equals(idProducto));
    }

    public BigDecimal calcularTotal(List<Item> carrito) {
        return carrito.stream().map(Item::getSubTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Factura procesarCompra(List<Item> carrito, Usuario usuario) {
        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        LocalDateTime fecha = LocalDateTime.now();
        Factura factura = new Factura();
        factura.setUsuario(usuario);
        factura.setFecha(fecha);
        factura.setTotal(calcularTotal(carrito));
        factura.setEstado(EstadoFactura.Pagada);
        factura.setFechaCreacion(fecha);
        factura.setFechaModificacion(fecha);
        facturaRepository.save(factura);

        // La factura, las líneas y el inventario se guardan en la misma transacción.
        carrito.sort(Comparator.comparing(item -> item.getProducto().getIdProducto()));
        for (Item item : carrito) {
            Integer idProducto = item.getProducto().getIdProducto();
            Producto producto = productoRepository.buscarParaFacturar(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
            validarExistencias(producto, item.getCantidad());

            Venta venta = new Venta();
            venta.setFactura(factura);
            venta.setProducto(producto);
            venta.setPrecioHistorico(item.getPrecioHistorico());
            venta.setCantidad(item.getCantidad());
            venta.setFechaCreacion(fecha);
            venta.setFechaModificacion(fecha);
            ventaRepository.save(venta);

            producto.setExistencias(producto.getExistencias() - item.getCantidad());
            productoRepository.save(producto);
        }
        return factura;
    }
}
