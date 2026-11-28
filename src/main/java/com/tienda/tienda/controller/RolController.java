package com.tienda.tienda.controller;

import com.tienda.tienda.domain.Rol;
import com.tienda.tienda.service.RolService;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/role")
public class RolController {

    private final RolService rolService;
    private final MessageSource messageSource;

    public RolController(RolService rolService, MessageSource messageSource) {
        this.rolService = rolService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var roles = rolService.getRoles();
        model.addAttribute("roles", roles);
        model.addAttribute("rolesEnUso", roles.stream().filter(rolService::estaEnUso).map(Rol::getIdRol).toList());
        return "role/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idRol,
            @RequestParam String rol, Locale locale, RedirectAttributes atributos) {
        try {
            rolService.guardar(idRol, rol);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, locale));
        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(e.getMessage(), null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("rol.error05", null, locale));
        }
        return "redirect:/role/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idRol, Locale locale, RedirectAttributes atributos) {
        try {
            rolService.eliminar(idRol);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.eliminado", null, locale));
        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(e.getMessage(), null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("rol.error02", null, locale));
        }
        return "redirect:/role/listado";
    }
}
