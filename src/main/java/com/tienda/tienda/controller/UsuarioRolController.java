package com.tienda.tienda.controller;

import com.tienda.tienda.domain.Rol;
import com.tienda.tienda.service.UsuarioService;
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
@RequestMapping("/usuario_rol")
public class UsuarioRolController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public UsuarioRolController(UsuarioService usuarioService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/mantenimiento")
    public String mantenimiento() {
        return "usuario_rol/mantenimiento";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam("username") String username, Model model) {
        model.addAttribute("username", username);
        usuarioService.getUsuarioPorUsername(username.strip()).ifPresent(usuario -> {
            var rolesAsignados = usuarioService.getRolesAsignados(usuario);
            var nombresAsignados = rolesAsignados.stream().map(Rol::getRol).toList();
            var rolesDisponibles = usuarioService.getRolesNombres().stream()
                    .filter(nombre -> !nombresAsignados.contains(nombre))
                    .toList();

            model.addAttribute("usuario", usuario);
            model.addAttribute("rolesAsignados", rolesAsignados);
            model.addAttribute("rolesDisponibles", rolesDisponibles);
        });
        return "usuario_rol/mantenimiento";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam("username") String username, @RequestParam("nombreRol") String nombreRol,
            Locale locale, RedirectAttributes atributos) {
        try {
            usuarioService.asignarRolPorUsername(username, nombreRol);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, locale));
        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(e.getMessage(), null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("rol.error03", null, locale));
        }
        atributos.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("username") String username, @RequestParam("idRol") Integer idRol,
            Locale locale, RedirectAttributes atributos) {
        try {
            usuarioService.eliminarRol(username, idRol);
            atributos.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, locale));
        } catch (IllegalArgumentException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage(e.getMessage(), null, locale));
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error", messageSource.getMessage("rol.error03", null, locale));
        }
        atributos.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }
}
