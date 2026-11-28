package com.tienda.tienda.service;

import com.tienda.tienda.domain.Rol;
import com.tienda.tienda.domain.Usuario;
import com.tienda.tienda.repository.RolRepository;
import com.tienda.tienda.repository.UsuarioRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            FirebaseStorageService firebaseStorageService,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.firebaseStorageService = firebaseStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameOCorreo(String username,
            String correo) {
        return username != null ? usuarioRepository.findByUsername(username)
                : usuarioRepository.findByCorreo(correo);
    }

    @Transactional(readOnly = true)
    public boolean existeUsuarioPorUsernameOCorreo(String username,
            String correo) {
        return usuarioRepository.existsByUsernameOrCorreo(username, correo);
    }

    @Transactional
    public void save(Usuario usuario, MultipartFile imagenFile) {
        boolean nuevo = usuario.getIdUsuario() == null;
        Usuario guardado = nuevo ? new Usuario() : usuarioRepository.findById(usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("Usuario a modificar no encontrado."));

        if (usuario.getUsername() == null || usuario.getUsername().isBlank()
                || usuario.getNombre() == null || usuario.getNombre().isBlank()
                || usuario.getApellidos() == null || usuario.getApellidos().isBlank()
                || usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            throw new IllegalArgumentException("Complete los datos del usuario.");
        }

        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
            guardado.setPassword(passwordEncoder.encode(usuario.getPassword()));
        } else if (nuevo) {
            throw new IllegalArgumentException("La contraseña es obligatoria para nuevos usuarios.");
        }

        guardado.setUsername(usuario.getUsername());
        guardado.setNombre(usuario.getNombre());
        guardado.setApellidos(usuario.getApellidos());
        guardado.setCorreo(usuario.getCorreo());
        guardado.setTelefono(usuario.getTelefono());
        guardado.setActivo(usuario.isActivo());
        if (nuevo) {
            Rol rol = rolRepository.findByRol("USER")
                    .orElseThrow(() -> new IllegalStateException("Rol USER no encontrado."));
            guardado.getRoles().add(rol);
        }
        guardado = usuarioRepository.saveAndFlush(guardado);
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                guardado.setRutaImagen(firebaseStorageService.uploadImage(
                        imagenFile, "usuario", guardado.getIdUsuario()));
            } catch (IOException e) {
                throw new IllegalStateException("No fue posible guardar la fotografía.", e);
            }
        }
        usuario.setIdUsuario(guardado.getIdUsuario());
    }

    @Transactional
    public void delete(Integer idUsuario) {
        // Verifica si la categoría existe antes de intentar eliminarlo
        if (!usuarioRepository.existsById(idUsuario)) {
            // Lanza una excepción para indicar que el usuario no fue encontrado
            throw new IllegalArgumentException(
                    "El usuario con ID " + idUsuario + " no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Excepción para encapsular el problema de integridad de datos
            throw new IllegalStateException(
                    "No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Rol> getRolesAsignados(Usuario usuario) {
        Usuario registrado = usuarioRepository.findById(usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("usuario.error01"));
        return List.copyOf(registrado.getRoles());
    }

    @Transactional(readOnly = true)
    public List<String> getRolesNombres() {
        return rolRepository.findAll().stream().map(Rol::getRol).toList();
    }

    @Transactional
    public void asignarRolPorUsername(String username, String nombreRol) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("usuario.error01"));
        Rol rol = rolRepository.findByRol(nombreRol)
                .orElseThrow(() -> new IllegalArgumentException("rol.error01"));
        usuario.getRoles().add(rol);
    }

    @Transactional
    public void eliminarRol(String username, Integer idRol) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("usuario.error01"));
        usuario.getRoles().removeIf(rol -> idRol.equals(rol.getIdRol()));
    }
}
