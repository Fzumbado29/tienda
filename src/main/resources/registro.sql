CREATE TABLE IF NOT EXISTS registro_token (
    id_usuario INT NOT NULL PRIMARY KEY,
    clave VARCHAR(60) NOT NULL,
    vence DATETIME NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE CASCADE
);
