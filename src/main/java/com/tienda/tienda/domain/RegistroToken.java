package com.tienda.tienda.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Entity
@Table(name = "registro_token")
public class RegistroToken {

    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;
    private String clave;
    private LocalDateTime vence;
}
