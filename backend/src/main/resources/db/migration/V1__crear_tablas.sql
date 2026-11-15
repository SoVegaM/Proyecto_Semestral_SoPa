-- Ids de video, curso y evento son los mismos que usa la app ('v01', 'c1', 'taller_templado')

CREATE TABLE video (
    id               VARCHAR(10)  NOT NULL PRIMARY KEY,
    titulo           VARCHAR(150) NOT NULL,
    descripcion      VARCHAR(255) NOT NULL,
    duracion         VARCHAR(10)  NOT NULL,
    categoria        VARCHAR(60)  NOT NULL,
    producto         VARCHAR(100) NOT NULL,
    youtube_video_id VARCHAR(20)  NOT NULL,
    tipo             ENUM('RECETA', 'TECNICA') NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE curso (
    id          VARCHAR(10)  NOT NULL PRIMARY KEY,
    titulo      VARCHAR(150) NOT NULL,
    categoria   VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(255) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Qué videos tiene cada curso y en qué orden
CREATE TABLE curso_video (
    id       BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    curso_id VARCHAR(10) NOT NULL,
    video_id VARCHAR(10) NOT NULL,
    orden    INT         NOT NULL,
    CONSTRAINT uq_curso_video UNIQUE (curso_id, video_id),
    CONSTRAINT fk_curso_video_curso FOREIGN KEY (curso_id) REFERENCES curso (id),
    CONSTRAINT fk_curso_video_video FOREIGN KEY (video_id) REFERENCES video (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE evento (
    id      VARCHAR(40)  NOT NULL PRIMARY KEY,
    titulo  VARCHAR(150) NOT NULL,
    detalle VARCHAR(255) NOT NULL,
    fecha   DATE         NOT NULL,
    cupos   INT          NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE usuario (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(80)  NOT NULL,
    correo          VARCHAR(120) NOT NULL,
    -- Por ahora sin encriptar, después se cambia a BCrypt
    clave           VARCHAR(100) NOT NULL,
    tipo_negocio    VARCHAR(40),
    tamano_negocio  VARCHAR(40),
    detalle_negocio VARCHAR(200),
    fecha_registro  DATETIME(6)  NOT NULL,
    CONSTRAINT uq_usuario_correo UNIQUE (correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Intereses del perfil de negocio (Recetas, Videos, Cursos, Eventos)
CREATE TABLE usuario_interes (
    usuario_id BIGINT      NOT NULL,
    interes    VARCHAR(30) NOT NULL,
    PRIMARY KEY (usuario_id, interes),
    CONSTRAINT fk_usuario_interes_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE inscripcion (
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT      NOT NULL,
    evento_id  VARCHAR(40) NOT NULL,
    fecha      DATETIME(6) NOT NULL,
    -- Una persona no se puede inscribir dos veces al mismo evento
    CONSTRAINT uq_inscripcion UNIQUE (usuario_id, evento_id),
    CONSTRAINT fk_inscripcion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_inscripcion_evento FOREIGN KEY (evento_id) REFERENCES evento (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
