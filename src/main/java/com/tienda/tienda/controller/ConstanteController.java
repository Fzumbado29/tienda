package com.tienda.tienda.controller;

import com.tienda.tienda.domain.Constante;
import com.tienda.tienda.service.ConstanteService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    public ConstanteController(ConstanteService constanteService, MessageSource messageSource) {
        this.constanteService = constanteService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var constantes = constanteService.getConstantes();
        model.addAttribute("constantes", constantes);
        model.addAttribute("totalConstantes", constantes.size());
        model.addAttribute("constante", new Constante());
        return "constante/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Constante constante, BindingResult resultado, Locale locale,
            RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error04", null, locale));
            return "redirect:/constante/listado";
        }
        try {
            constanteService.save(constante);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, locale));
        } catch (NoSuchElementException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error01", null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error05", null, locale));
        }
        return "redirect:/constante/listado";
    }

    @GetMapping("/modificar/{idConstante}")
    public String modificar(@PathVariable("idConstante") Integer idConstante, Model model, Locale locale,
            RedirectAttributes atributos) {
        try {
            model.addAttribute("constante", constanteService.getConstante(idConstante));
            return "constante/modifica";
        } catch (NoSuchElementException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error01", null, locale));
            return "redirect:/constante/listado";
        }
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idConstante") Integer idConstante, Locale locale,
            RedirectAttributes atributos) {
        try {
            constanteService.delete(idConstante);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.eliminado", null, locale));
        } catch (NoSuchElementException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error01", null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("constante.error02", null, locale));
        }
        return "redirect:/constante/listado";
    }
}
