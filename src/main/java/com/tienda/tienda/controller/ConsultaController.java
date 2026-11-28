package com.tienda.tienda.controller;

import com.tienda.tienda.service.CategoriaService;
import com.tienda.tienda.service.ProductoService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ConsultaController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public ConsultaController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping({"/", "/index", "/consultas/{idCategoria}"})
    public String catalogo(@PathVariable(required = false) Integer idCategoria, Model model) {
        var productos = productoService.getProductos(true);
        if (idCategoria != null) {
            productos = productos.stream().filter(p -> idCategoria.equals(p.getIdCategoria())).toList();
        }
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("productos", productos);
        return "index";
    }

    @GetMapping("/consultas/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);
        return "consulta/listado";
    }

    @PostMapping("/consultas/consultaDerivada")
    public String consultaDerivada(@RequestParam() BigDecimal precioInf,
            @RequestParam() BigDecimal precioSup,
            Model model) {
        var productos = productoService.consultaDerivada(precioInf, precioSup);
        model.addAttribute("productos", productos);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        return "consulta/listado";
    }

    @PostMapping("/consultas/consultaJPQL")
    public String consultaJPQL(@RequestParam() BigDecimal precioInf,
            @RequestParam() BigDecimal precioSup,
            Model model) {
        var productos = productoService.consultaJPQL(precioInf, precioSup);
        model.addAttribute("productos", productos);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        return "consulta/listado";
    }

    @PostMapping("/consultas/consultaSQL")
    public String consultaSQL(@RequestParam() BigDecimal precioInf,
            @RequestParam() BigDecimal precioSup,
            Model model) {
        var productos = productoService.consultaSQL(precioInf, precioSup);
        model.addAttribute("productos", productos);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        return "consulta/listado";
    }

    @PostMapping("/consultas/activosPorPrecio")
    public String activosPorPrecio(@RequestParam() BigDecimal precioInf,
            @RequestParam() BigDecimal precioSup,
            Model model) {
        var productos = productoService.consultaActivosPorPrecio(precioInf, precioSup);
        model.addAttribute("productos", productos);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        model.addAttribute("consultaActivos", true);
        return "consulta/listado";
    }
}
