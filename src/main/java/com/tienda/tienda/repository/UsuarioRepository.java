package com.tienda.tienda.repository;

import com.tienda.tienda.domain.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    public Optional<Usuario> findByUsernameAndActivoTrue(String username);

    public List<Usuario> findByActivoTrue();

    public Optional<Usuario> findByUsername(String username);

    public Optional<Usuario> findByCorreo(String correo);

    public boolean existsByUsernameOrCorreo(String username, String correo);

    boolean existsByRolesIdRol(Integer idRol);
}
