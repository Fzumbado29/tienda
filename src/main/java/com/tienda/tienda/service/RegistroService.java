package com.tienda.tienda.service;

import com.tienda.tienda.domain.Constante;
import com.tienda.tienda.domain.RegistroToken;
import com.tienda.tienda.domain.Usuario;
import com.tienda.tienda.repository.RegistroTokenRepository;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.HtmlUtils;

@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private final RegistroTokenRepository tokenRepository;
    private final ConstanteService constanteService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom aleatorio = new SecureRandom();

    public RegistroService(CorreoService correoService, UsuarioService usuarioService, MessageSource messageSource,
            RegistroTokenRepository tokenRepository, PasswordEncoder passwordEncoder,
            ConstanteService constanteService) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.constanteService = constanteService;
    }

    public Model activar(Model model, String username, String clave) {
        var usuario = usuarioService.getUsuarioPorUsername(username)
                .filter(cuenta -> tokenRepository.findById(cuenta.getIdUsuario())
                        .filter(token -> esValido(token, clave)).isPresent());
        if (usuario.isPresent()) {
            model.addAttribute("usuario", usuario.get());
            model.addAttribute("claveActivacion", clave);
        } else {
            mostrarMensaje(model, "registro.activar.error");
        }
        return model;
    }

    @Transactional
    public boolean activar(Usuario formulario, String clave, MultipartFile imagenFile) {
        if (formulario.getPassword() == null || formulario.getPassword().isBlank() || clave.isBlank()) {
            return false;
        }
        var pendiente = usuarioService.getUsuarioPorUsername(formulario.getUsername());
        if (pendiente.isEmpty()) {
            return false;
        }
        Usuario usuario = pendiente.get();
        var token = tokenRepository.buscarParaActivar(usuario.getIdUsuario());
        if (token.isEmpty() || !esValido(token.get(), clave)) {
            return false;
        }
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setTelefono(formulario.getTelefono());
        usuario.setPassword(formulario.getPassword());
        usuario.setActivo(true);
        usuarioService.save(usuario, imagenFile);
        tokenRepository.delete(token.get());
        return true;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public Model crearUsuario(Model model, Usuario formulario) throws MessagingException {
        if (formulario.getUsername() == null || !formulario.getUsername().matches("[A-Za-z0-9_.-]{1,30}")
                || formulario.getCorreo() == null || formulario.getCorreo().isBlank()
                || usuarioService.existeUsuarioPorUsernameOCorreo(formulario.getUsername(), formulario.getCorreo())) {
            return mostrarMensaje(model, "registro.mensaje.usuario.o.correo",
                    formulario.getUsername(), formulario.getCorreo());
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(formulario.getUsername());
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setCorreo(formulario.getCorreo());
        usuario.setPassword(demeClave());
        usuarioService.save(usuario, null);
        String clave = guardarToken(usuario);
        enviaCorreoActivar(usuario, clave);
        return mostrarMensaje(model, "registro.mensaje.activacion.ok", usuario.getCorreo());
    }

    @Transactional(rollbackFor = MessagingException.class)
    public Model recordarUsuario(Model model, Usuario formulario) throws MessagingException {
        String username = formulario.getUsername();
        String correo = formulario.getCorreo();
        boolean conUsuario = username != null && !username.isBlank();
        boolean conCorreo = correo != null && !correo.isBlank();
        if (!conUsuario && !conCorreo) {
            return mostrarMensaje(model, "registro.mensaje.recordar.generico");
        }
        var cuenta = usuarioService.getUsuarioPorUsernameOCorreo(conUsuario ? username : null, conCorreo ? correo : null)
                .filter(usuario -> !conUsuario || username.equalsIgnoreCase(usuario.getUsername()))
                .filter(usuario -> !conCorreo || correo.equalsIgnoreCase(usuario.getCorreo()));
        if (cuenta.isPresent()) {
            Usuario usuario = cuenta.get();
            if (usuario.getCorreo() != null && !usuario.getCorreo().isBlank()) {
                String clave = guardarToken(usuario);
                enviaCorreoRecordar(usuario, clave);
            }
        }
        return mostrarMensaje(model, "registro.mensaje.recordar.generico");
    }

    public Model mostrarMensaje(Model model, String llave, Object... datos) {
        Locale locale = LocaleContextHolder.getLocale();
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, locale));
        model.addAttribute("mensaje", String.format(messageSource.getMessage(llave, null, locale), datos));
        return model;
    }

    private String guardarToken(Usuario usuario) {
        String clave = demeClave();
        RegistroToken token = new RegistroToken();
        token.setIdUsuario(usuario.getIdUsuario());
        token.setClave(passwordEncoder.encode(clave));
        token.setVence(LocalDateTime.now().plusMinutes(30));
        tokenRepository.save(token);
        return clave;
    }

    private boolean esValido(RegistroToken token, String clave) {
        return clave.matches("[A-Za-z0-9]{40}")
                && token.getVence().isAfter(LocalDateTime.now())
                && passwordEncoder.matches(clave, token.getClave());
    }

    private String demeClave() {
        String tira = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder clave = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            clave.append(tira.charAt(aleatorio.nextInt(tira.length())));
        }
        return clave.toString();
    }

    @Value("${servidor.http}")
    private String servidorConfigurado;

    private String direccionServidor() {
        String servidor = constanteService.findByAtributo("servidor.http")
                .map(Constante::getValor)
                .filter(valor -> !valor.isBlank())
                .orElse(servidorConfigurado);
        return HtmlUtils.htmlEscape(servidor.strip().replaceAll("/+$", ""));
    }

    private void enviaCorreoActivar(Usuario usuario, String clave) throws MessagingException {
        String mensaje = messageSource.getMessage("registro.correo.activar", null, LocaleContextHolder.getLocale());
        mensaje = String.format(mensaje, HtmlUtils.htmlEscape(usuario.getNombre()),
                HtmlUtils.htmlEscape(usuario.getApellidos()), direccionServidor(), usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.activacion", null, LocaleContextHolder.getLocale());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private void enviaCorreoRecordar(Usuario usuario, String clave) throws MessagingException {
        String mensaje = messageSource.getMessage("registro.correo.recordar", null, LocaleContextHolder.getLocale());
        mensaje = String.format(mensaje, HtmlUtils.htmlEscape(usuario.getNombre()),
                HtmlUtils.htmlEscape(usuario.getApellidos()), direccionServidor(), usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.recordar", null, LocaleContextHolder.getLocale());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }
}
