package com.tienda.tienda.controller;

import com.tienda.tienda.domain.Item;
import com.tienda.tienda.service.CarritoService;
import com.tienda.tienda.service.FacturaService;
import com.tienda.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final FacturaService facturaService;

    public CarritoController(CarritoService carritoService, UsuarioService usuarioService,
            FacturaService facturaService) {
        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.facturaService = facturaService;
    }

    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {
        var carrito = carritoService.obtenerCarrito(session);
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        return "carrito/listado";
    }

    @PostMapping("/carrito/agregar")
    public ModelAndView agregar(@RequestParam Integer idProducto, HttpSession session) {
        try {
            synchronized (session) {
                var carrito = carritoService.obtenerCarrito(session);
                carritoService.agregarProducto(carrito, idProducto);
                carritoService.guardarCarrito(session, carrito);
                return new ModelAndView("carrito/fragmentos :: verCarrito")
                        .addObject("carritoTotal", carritoService.calcularTotal(carrito));
            }
        } catch (IllegalArgumentException e) {
            var respuesta = new ModelAndView("carrito/fragmentos :: errorCarrito");
            respuesta.setStatus(HttpStatus.BAD_REQUEST);
            return respuesta.addObject("error", e.getMessage());
        }
    }

    @GetMapping("/carrito/modificar/{idProducto}")
    public String modificar(@PathVariable Integer idProducto, HttpSession session, Model model) {
        Item item = carritoService.buscarItem(carritoService.obtenerCarrito(session), idProducto);
        if (item == null) {
            return "redirect:/carrito/listado";
        }
        model.addAttribute("item", item);
        return "carrito/modifica";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizar(@RequestParam Integer idProducto, @RequestParam int cantidad,
            HttpSession session, RedirectAttributes redirect) {
        try {
            synchronized (session) {
                var carrito = carritoService.obtenerCarrito(session);
                carritoService.actualizarCantidad(carrito, idProducto, cantidad);
                carritoService.guardarCarrito(session, carrito);
            }
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminar(@PathVariable Integer idProducto, HttpSession session) {
        synchronized (session) {
            var carrito = carritoService.obtenerCarrito(session);
            carritoService.eliminarItem(carrito, idProducto);
            carritoService.guardarCarrito(session, carrito);
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/facturar/carrito")
    public String facturar(HttpSession session, Principal principal, RedirectAttributes redirect) {
        try {
            synchronized (session) {
                var usuario = usuarioService.getUsuarioPorUsername(principal.getName())
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
                var factura = carritoService.procesarCompra(carritoService.obtenerCarrito(session), usuario);
                carritoService.limpiarCarrito(session);
                redirect.addFlashAttribute("idFactura", factura.getIdFactura());
            }
            return "redirect:/carrito/verFactura";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito/listado";
        }
    }

    @GetMapping("/carrito/verFactura")
    public String verFactura(Principal principal, Model model) {
        if (principal == null || !(model.getAttribute("idFactura") instanceof Integer idFactura)) {
            return "redirect:/carrito/listado";
        }
        var factura = facturaService.getFacturaConVentas(idFactura, principal.getName());
        if (factura.isEmpty()) {
            return "redirect:/carrito/listado";
        }
        model.addAttribute("factura", factura.get());
        return "carrito/verFactura";
    }
}
