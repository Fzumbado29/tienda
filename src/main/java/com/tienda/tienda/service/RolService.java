package com.tienda.tienda.service;

import com.tienda.tienda.domain.Rol;
import com.tienda.tienda.repository.RolRepository;
import com.tienda.tienda.repository.RutaRepository;
import com.tienda.tienda.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RolService {

    private static final Set<String> ROLES_BASE = Set.of("ADMIN", "VENDEDOR", "USER");

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final RutaRepository rutaRepository;

    public RolService(RolRepository rolRepository, UsuarioRepository usuarioRepository,
            RutaRepository rutaRepository) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.rutaRepository = rutaRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public boolean estaEnUso(Rol rol) {
        return ROLES_BASE.contains(rol.getRol())
                || usuarioRepository.existsByRolesIdRol(rol.getIdRol())
                || rutaRepository.existsByRolIdRol(rol.getIdRol());
    }

    @Transactional
    public void guardar(Integer idRol, String nombre) {
        String nuevoNombre = nombre.trim().toUpperCase(Locale.ROOT);
        if (!nuevoNombre.matches("[A-Z0-9_]{1,25}") || nuevoNombre.startsWith("ROLE_")) {
            throw new IllegalArgumentException("rol.error04");
        }
        Rol rol = idRol == null ? new Rol() : buscarRol(idRol);
        if (idRol != null && estaEnUso(rol)) {
            throw new IllegalArgumentException("rol.error02");
        }

        rol.setRol(nuevoNombre);
        rolRepository.saveAndFlush(rol);
    }

    @Transactional
    public void eliminar(Integer idRol) {
        Rol rol = buscarRol(idRol);
        if (estaEnUso(rol)) {
            throw new IllegalArgumentException("rol.error02");
        }
        rolRepository.delete(rol);
        rolRepository.flush();
    }

    private Rol buscarRol(Integer idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new IllegalArgumentException("rol.error01"));
    }
}
