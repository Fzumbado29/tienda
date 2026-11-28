package com.tienda.tienda.controller;

import com.tienda.tienda.domain.Usuario;
import com.tienda.tienda.service.RegistroService;
import jakarta.mail.MessagingException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/registro")
public class RegistroController {
    
    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }    
    
    @GetMapping("/nuevo")
    public String nuevo(Model model, Usuario usuario) {
        return "/registro/nuevo";
    }

    @GetMapping("/recordar")
    public String recordar(Model model, Usuario usuario) {
        return "/registro/recordar";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(Model model, Usuario usuario) {
        try {
            registroService.crearUsuario(model, usuario);
        } catch (MessagingException | MailException e) {
            registroService.mostrarMensaje(model, "registro.nocorreo");
        } catch (DataIntegrityViolationException | IllegalArgumentException e) {
            registroService.mostrarMensaje(model, "registro.mensaje.usuario.o.correo",
                    usuario.getUsername(), usuario.getCorreo());
        }
        return "/registro/salida";
    }

    @GetMapping("/activacion/{usuario}/{id}")
    public String activar(
            Model model, 
            @PathVariable(value = "usuario") String usuario, 
            @PathVariable(value = "id") String id) {
        model = registroService.activar(model, usuario, id);
        if (model.containsAttribute("usuario")) {
            return "/registro/activa";
        } else {
            return "/registro/salida";
        }
    }

    @PostMapping("/activar")
    public String activar(Model model, Usuario usuario,
            @RequestParam("claveActivacion") String clave,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile) {
        try {
            if (registroService.activar(usuario, clave, imagenFile)) {
                return "redirect:/login";
            }
        } catch (IllegalArgumentException | IllegalStateException | DataIntegrityViolationException e) {
            registroService.mostrarMensaje(model, "registro.activar.error");
            return "/registro/salida";
        }
        registroService.mostrarMensaje(model, "registro.activar.error");
        return "/registro/salida";
    }

    @PostMapping("/recordarUsuario")
    public String recordarUsuario(Model model, Usuario usuario) {
        try {
            registroService.recordarUsuario(model, usuario);
        } catch (MessagingException | MailException | DataIntegrityViolationException e) {
            registroService.mostrarMensaje(model, "registro.mensaje.recordar.generico");
        }
        return "/registro/salida";
    }
}
