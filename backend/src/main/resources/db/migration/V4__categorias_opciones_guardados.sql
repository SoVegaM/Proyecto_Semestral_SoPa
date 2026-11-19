-- Todo lo que muestra la app viene de la base de datos, también estas listas

-- Categorías de los videos (filtro de Inicio y formulario del admin)
CREATE TABLE categoria (
    id     INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    orden  INT         NOT NULL,
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO categoria (nombre, orden) VALUES
('Cremas Vegetales UHT', 1),
('Panadería & Pastelería', 2),
('Chocolates & Sucedáneos', 3),
('Gelatería', 4);

-- Opciones de la vista Perfil de negocio
CREATE TABLE opcion_negocio (
    id    INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    grupo ENUM('TIPO', 'TAMANO', 'INTERES') NOT NULL,
    valor VARCHAR(40) NOT NULL,
    orden INT         NOT NULL,
    CONSTRAINT uq_opcion_negocio UNIQUE (grupo, valor)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO opcion_negocio (grupo, valor, orden) VALUES
('TIPO', 'Panadería', 1),
('TIPO', 'Pastelería', 2),
('TIPO', 'Chocolatería', 3),
('TIPO', 'Restaurante', 4),
('TAMANO', 'Pequeño', 1),
('TAMANO', 'Mediano', 2),
('TAMANO', 'Grande', 3),
('INTERES', 'Recetas', 1),
('INTERES', 'Videos', 2),
('INTERES', 'Cursos', 3),
('INTERES', 'Eventos', 4);

-- Mis guardados de cada cuenta, con su nota (antes estaban en Room, en el celular)
CREATE TABLE guardado (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT       NOT NULL,
    video_id   VARCHAR(10)  NOT NULL,
    nota       VARCHAR(200) NOT NULL DEFAULT '',
    fecha      DATETIME(6)  NOT NULL,
    CONSTRAINT uq_guardado UNIQUE (usuario_id, video_id),
    CONSTRAINT fk_guardado_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_guardado_video FOREIGN KEY (video_id) REFERENCES video (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Videos que cada cuenta ya vio (progreso de los cursos y "Seguir viendo")
CREATE TABLE visto (
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT      NOT NULL,
    video_id   VARCHAR(10) NOT NULL,
    fecha      DATETIME(6) NOT NULL,
    CONSTRAINT uq_visto UNIQUE (usuario_id, video_id),
    CONSTRAINT fk_visto_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_visto_video FOREIGN KEY (video_id) REFERENCES video (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
