DROP TABLE IF EXISTS notificaciones, fotos_publicacion, publicaciones, cambios_evento,
    inscripciones, eventos_cursos, eventos, usuarios, lugares, categorias, cursos CASCADE;

CREATE TABLE cursos (
                        id BIGSERIAL PRIMARY KEY,
                        nombre VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE categorias (
                            id BIGSERIAL PRIMARY KEY,
                            nombre VARCHAR(255) NOT NULL UNIQUE,
                            icono VARCHAR(255) NOT NULL,
                            color VARCHAR(255) NOT NULL
);

CREATE TABLE lugares (
                         id BIGSERIAL PRIMARY KEY,
                         nombre VARCHAR(255) NOT NULL UNIQUE,
                         aforo_maximo INTEGER NOT NULL CHECK (aforo_maximo > 0)
);

CREATE TABLE usuarios (
                          id BIGSERIAL PRIMARY KEY,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          nombre VARCHAR(255) NOT NULL,
                          apellidos VARCHAR(255) NOT NULL,
                          rol VARCHAR(30) NOT NULL CHECK (rol IN ('ADMIN', 'ORGANIZADOR', 'ESTUDIANTE')),
                          curso_id BIGINT REFERENCES cursos(id) ON DELETE SET NULL,
                          creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE eventos (
                         id BIGSERIAL PRIMARY KEY,
                         titulo VARCHAR(255) NOT NULL,
                         descripcion TEXT NOT NULL,
                         requisitos TEXT,
                         inicio TIMESTAMP NOT NULL,
                         fin TIMESTAMP NOT NULL,
                         estado VARCHAR(30) NOT NULL CHECK (estado IN ('BORRADOR', 'PUBLICADO', 'FINALIZADO', 'CANCELADO')),
                         aforo_maximo INTEGER NOT NULL CHECK (aforo_maximo > 0),
                         fecha_limite_inscripcion TIMESTAMP NOT NULL,
                         lugar_id BIGINT NOT NULL REFERENCES lugares(id) ON DELETE RESTRICT,
                         categoria_id BIGINT NOT NULL REFERENCES categorias(id) ON DELETE RESTRICT,
                         organizador_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
                         creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT chk_evento_fechas CHECK (fin > inicio AND fecha_limite_inscripcion <= inicio)
);

CREATE TABLE eventos_cursos (
                                evento_id BIGINT NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                                curso_id BIGINT NOT NULL REFERENCES cursos(id) ON DELETE CASCADE,
                                PRIMARY KEY (evento_id, curso_id)
);

CREATE TABLE inscripciones (
                               id BIGSERIAL PRIMARY KEY,
                               usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                               evento_id BIGINT NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                               tipo VARCHAR(30) NOT NULL CHECK (tipo IN ('ME_INTERESA', 'ASISTIRE')),
                               estado VARCHAR(30) CHECK (estado IN ('CON_PLAZA', 'EN_ESPERA')),
                               posicion_espera INTEGER CHECK (posicion_espera IS NULL OR posicion_espera >= 1),
                               asistio BOOLEAN NOT NULL DEFAULT FALSE,
                               creada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT uq_inscripcion_usuario_evento UNIQUE (usuario_id, evento_id)
);

CREATE TABLE cambios_evento (
                                id BIGSERIAL PRIMARY KEY,
                                evento_id BIGINT NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                                campo VARCHAR(100) NOT NULL,
                                valor_anterior VARCHAR(255),
                                valor_nuevo VARCHAR(255),
                                autor_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
                                fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE publicaciones (
                               id BIGSERIAL PRIMARY KEY,
                               evento_id BIGINT NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
                               autor_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                               texto TEXT NOT NULL,
                               creada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE fotos_publicacion (
                                   id BIGSERIAL PRIMARY KEY,
                                   publicacion_id BIGINT NOT NULL REFERENCES publicaciones(id) ON DELETE CASCADE,
                                   url VARCHAR(500) NOT NULL,
                                   clave_disco VARCHAR(255),
                                   nombre_original VARCHAR(255),
                                   tipo VARCHAR(100),
                                   tamano BIGINT CHECK (tamano IS NULL OR tamano > 0),
                                   orden INTEGER CHECK (orden IS NULL OR orden >= 1),
                                   creada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notificaciones (
                                id BIGSERIAL PRIMARY KEY,
                                usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
                                tipo VARCHAR(50) NOT NULL,
                                mensaje VARCHAR(500) NOT NULL,
                                recurso VARCHAR(50),
                                recurso_id BIGINT,
                                leida BOOLEAN NOT NULL DEFAULT FALSE,
                                creada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices creados a mano sobre columnas de búsqueda frecuente (Sección 3.1)
CREATE INDEX idx_eventos_estado_inicio ON eventos(estado, inicio);
CREATE INDEX idx_eventos_lugar_fechas ON eventos(lugar_id, inicio, fin);
CREATE INDEX idx_inscripciones_evento_estado ON inscripciones(evento_id, estado);
CREATE INDEX idx_notificaciones_usuario_leida ON notificaciones(usuario_id, leida);