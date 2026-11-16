-- 1. CURSOS (6)
INSERT INTO cursos (id, nombre) VALUES
                                    (1, '1º ESO'),
                                    (2, '2º ESO'),
                                    (3, '3º ESO'),
                                    (4, '4º ESO'),
                                    (5, '1º Bachillerato'),
                                    (6, '2º Bachillerato');

-- 2. CATEGORÍAS (6)
INSERT INTO categorias (id, nombre, icono, color) VALUES
                                                      (1, 'Ciencia', 'flask', '#2563EB'),
                                                      (2, 'Cultura', 'palette', '#9333EA'),
                                                      (3, 'Deporte', 'trophy', '#16A34A'),
                                                      (4, 'Académico', 'graduation-cap', '#D97706'),
                                                      (5, 'Solidario', 'heart-handshake', '#E11D48'),
                                                      (6, 'Ocio', 'sparkles', '#0891B2');

-- 3. LUGARES (5)
INSERT INTO lugares (id, nombre, aforo_maximo) VALUES
                                                   (1, 'Salón de Actos', 150),
                                                   (2, 'Gimnasio', 100),
                                                   (3, 'Biblioteca', 40),
                                                   (4, 'Patio Central', 250),
                                                   (5, 'Laboratorio de Ciencias', 25);

-- 4. USUARIOS (12) -> Contraseña para todos: "password"
INSERT INTO usuarios (id, email, password, nombre, apellidos, rol, curso_id, creado_en) VALUES
                                                                                            (1, 'admin@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Carlos', 'Dirección TIC', 'ADMIN', NULL, CURRENT_TIMESTAMP - INTERVAL '60 days'),
                                                                                            (2, 'lucia@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Lucía', 'Martínez Ruiz', 'ORGANIZADOR', NULL, CURRENT_TIMESTAMP - INTERVAL '55 days'),
                                                                                            (3, 'prof.elena@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Elena', 'Gómez Navarro', 'ORGANIZADOR', NULL, CURRENT_TIMESTAMP - INTERVAL '50 days'),
                                                                                            (4, 'prof.javier@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Javier', 'Sánchez López', 'ORGANIZADOR', NULL, CURRENT_TIMESTAMP - INTERVAL '45 days'),
                                                                                            (5, 'ana.2bach@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Ana', 'Torres Gil', 'ESTUDIANTE', 6, CURRENT_TIMESTAMP - INTERVAL '40 days'),
                                                                                            (6, 'pablo.2bach@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Pablo', 'Moreno Díaz', 'ESTUDIANTE', 6, CURRENT_TIMESTAMP - INTERVAL '38 days'),
                                                                                            (7, 'sara.1bach@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Sara', 'Vega Castro', 'ESTUDIANTE', 5, CURRENT_TIMESTAMP - INTERVAL '35 days'),
                                                                                            (8, 'david.4eso@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'David', 'Romero Ortiz', 'ESTUDIANTE', 4, CURRENT_TIMESTAMP - INTERVAL '30 days'),
                                                                                            (9, 'laura.4eso@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Laura', 'Navarro Soto', 'ESTUDIANTE', 4, CURRENT_TIMESTAMP - INTERVAL '28 days'),
                                                                                            (10, 'hugo.3eso@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Hugo', 'Molina León', 'ESTUDIANTE', 3, CURRENT_TIMESTAMP - INTERVAL '25 days'),
                                                                                            (11, 'clara.2eso@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Clara', 'Herrera Pino', 'ESTUDIANTE', 2, CURRENT_TIMESTAMP - INTERVAL '20 days'),
                                                                                            (12, 'mario.1eso@educago.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Mario', 'Delgado Cruz', 'ESTUDIANTE', 1, CURRENT_TIMESTAMP - INTERVAL '15 days');

-- 5. EVENTOS (12: Finalizados, Publicados con casos límite, Borradores y Cancelados)
INSERT INTO eventos (id, titulo, descripcion, requisitos, inicio, fin, estado, aforo_maximo, fecha_limite_inscripcion, lugar_id, categoria_id, organizador_id, creado_en, actualizado_en) VALUES
                                                                                                                                                                                              (1, 'Feria de Ciencias 2026', 'Exposición anual de proyectos de física, química y robótica del alumnado.', 'Traer bata de laboratorio y cuaderno de campo.', CURRENT_TIMESTAMP - INTERVAL '15 days', CURRENT_TIMESTAMP - INTERVAL '15 days' + INTERVAL '4 hours', 'FINALIZADO', 120, CURRENT_TIMESTAMP - INTERVAL '16 days', 1, 1, 2, CURRENT_TIMESTAMP - INTERVAL '30 days', CURRENT_TIMESTAMP - INTERVAL '15 days'),
                                                                                                                                                                                              (2, 'Torneo Intercursos Fútbol Sala', 'Campeonato eliminatorio entre clases de ESO y Bachillerato.', 'Equipación deportiva y calzado de pista limpia.', CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '10 days' + INTERVAL '5 hours', 'FINALIZADO', 80, CURRENT_TIMESTAMP - INTERVAL '11 days', 2, 3, 4, CURRENT_TIMESTAMP - INTERVAL '25 days', CURRENT_TIMESTAMP - INTERVAL '10 days'),
                                                                                                                                                                                              (3, 'Recital de Poesía y Música', 'Encuentro literario y actuaciones acústicas en la biblioteca.', 'Ninguno.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days' + INTERVAL '2 hours', 'FINALIZADO', 35, CURRENT_TIMESTAMP - INTERVAL '6 days', 3, 2, 3, CURRENT_TIMESTAMP - INTERVAL '20 days', CURRENT_TIMESTAMP - INTERVAL '5 days'),
                                                                                                                                                                                              (4, 'Taller de Robótica Arduino (Aforo Completo)', 'Iniciación práctica a sensores y programación de placas Arduino.', 'Traer portátil propio.', CURRENT_TIMESTAMP + INTERVAL '3 days', CURRENT_TIMESTAMP + INTERVAL '3 days' + INTERVAL '2 hours', 'PUBLICADO', 2, CURRENT_TIMESTAMP + INTERVAL '2 days', 5, 1, 2, CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '7 days'),
                                                                                                                                                                                              (5, 'Charla Orientación Selectividad EBAU', 'Sesión informativa sobre notas de corte y acceso universitario para 2º Bachillerato.', 'Solo alumnado de 2º Bachillerato.', CURRENT_TIMESTAMP + INTERVAL '5 days', CURRENT_TIMESTAMP + INTERVAL '5 days' + INTERVAL '2 hours', 'PUBLICADO', 60, CURRENT_TIMESTAMP + INTERVAL '4 days', 1, 4, 3, CURRENT_TIMESTAMP - INTERVAL '6 days', CURRENT_TIMESTAMP - INTERVAL '6 days'),
                                                                                                                                                                                              (6, 'Seminario Química Orgánica (Plazo Cerrado)', 'Prácticas avanzadas de laboratorio con plazo de inscripción ya vencido.', 'Bata obligatoria y gafas de protección.', CURRENT_TIMESTAMP + INTERVAL '2 days', CURRENT_TIMESTAMP + INTERVAL '2 days' + INTERVAL '2 hours', 'PUBLICADO', 20, CURRENT_TIMESTAMP - INTERVAL '1 day', 5, 1, 3, CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '10 days'),
                                                                                                                                                                                              (7, 'Maratón Solidario Recogida de Alimentos', 'Jornada deportiva y solidaria en el patio del centro.', 'Aportar 1 kg de alimentos no perecederos.', CURRENT_TIMESTAMP + INTERVAL '23 hours', CURRENT_TIMESTAMP + INTERVAL '26 hours', 'PUBLICADO', 200, CURRENT_TIMESTAMP + INTERVAL '12 hours', 4, 5, 2, CURRENT_TIMESTAMP - INTERVAL '8 days', CURRENT_TIMESTAMP - INTERVAL '8 days'),
                                                                                                                                                                                              (8, 'Club de Debate Escolar', 'Torneo interno de oratoria y argumentación.', 'Preparar postura a favor y en contra.', CURRENT_TIMESTAMP + INTERVAL '8 days', CURRENT_TIMESTAMP + INTERVAL '8 days' + INTERVAL '3 hours', 'PUBLICADO', 40, CURRENT_TIMESTAMP + INTERVAL '7 days', 3, 4, 4, CURRENT_TIMESTAMP - INTERVAL '4 days', CURRENT_TIMESTAMP - INTERVAL '4 days'),
                                                                                                                                                                                              (9, 'Campeonato de Ajedrez Rápido', 'Partidas rápidas a 10 minutos por jugador.', 'Ninguno.', CURRENT_TIMESTAMP + INTERVAL '12 days', CURRENT_TIMESTAMP + INTERVAL '12 days' + INTERVAL '3 hours', 'PUBLICADO', 30, CURRENT_TIMESTAMP + INTERVAL '11 days', 3, 6, 2, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '3 days'),
                                                                                                                                                                                              (10, 'Festival Fin de Trimestre', 'Actuaciones musicales y entrega de premios culturales.', 'Por definir.', CURRENT_TIMESTAMP + INTERVAL '20 days', CURRENT_TIMESTAMP + INTERVAL '20 days' + INTERVAL '4 hours', 'BORRADOR', 150, CURRENT_TIMESTAMP + INTERVAL '18 days', 1, 2, 2, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days'),
                                                                                                                                                                                              (11, 'Olimpiada Matemática Interna', 'Resolución de problemas por equipos.', 'Calculadora científica.', CURRENT_TIMESTAMP + INTERVAL '15 days', CURRENT_TIMESTAMP + INTERVAL '15 days' + INTERVAL '2 hours', 'BORRADOR', 40, CURRENT_TIMESTAMP + INTERVAL '14 days', 3, 4, 3, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day'),
                                                                                                                                                                                              (12, 'Excursión Botánica al Parque', 'Actividad suspendida por previsión meteorológica.', 'Autorización firmada.', CURRENT_TIMESTAMP + INTERVAL '4 days', CURRENT_TIMESTAMP + INTERVAL '4 days' + INTERVAL '4 hours', 'CANCELADO', 50, CURRENT_TIMESTAMP + INTERVAL '2 days', 4, 1, 4, CURRENT_TIMESTAMP - INTERVAL '9 days', CURRENT_TIMESTAMP - INTERVAL '1 day');

-- 6. RESTRICCIÓN DE CURSOS EN EVENTOS (Evento 5 solo para 2º Bachillerato; Evento 8 para 4º ESO y 1º Bachillerato)
INSERT INTO eventos_cursos (evento_id, curso_id) VALUES
                                                     (5, 6),
                                                     (8, 4),
                                                     (8, 5);

-- 7. INSCRIPCIONES (14: incluye asistencia confirmada, aforo completo + lista de espera y ME_INTERESA)
INSERT INTO inscripciones (id, usuario_id, evento_id, tipo, estado, posicion_espera, asistio, creada_en) VALUES
-- Evento 1 (FINALIZADO) - Con asistencia confirmada
(1, 5, 1, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '20 days'),
(2, 6, 1, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '19 days'),
(3, 7, 1, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '18 days'),
(4, 8, 1, 'ASISTIRE', 'CON_PLAZA', NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '17 days'),
-- Evento 2 (FINALIZADO) - Con asistencia confirmada
(5, 8, 2, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '15 days'),
(6, 9, 2, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '14 days'),
(7, 10, 2, 'ASISTIRE', 'CON_PLAZA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '13 days'),
-- Evento 4 (PUBLICADO, aforo_maximo = 2) -> 2 CON_PLAZA + 2 EN_ESPERA
(8, 5, 4, 'ASISTIRE', 'CON_PLAZA', NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '6 days'),
(9, 6, 4, 'ASISTIRE', 'CON_PLAZA', NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '5 days'),
(10, 7, 4, 'ASISTIRE', 'EN_ESPERA', 1, FALSE, CURRENT_TIMESTAMP - INTERVAL '4 days'),
(11, 8, 4, 'ASISTIRE', 'EN_ESPERA', 2, FALSE, CURRENT_TIMESTAMP - INTERVAL '3 days'),
-- Evento 5 (PUBLICADO, solo 2º Bachillerato)
(12, 5, 5, 'ASISTIRE', 'CON_PLAZA', NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '2 days'),
-- Evento 7 (PUBLICADO, empieza en 23h) -> 1 CON_PLAZA + 1 ME_INTERESA
(13, 6, 7, 'ASISTIRE', 'CON_PLAZA', NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '2 days'),
(14, 9, 7, 'ME_INTERESA', NULL, NULL, FALSE, CURRENT_TIMESTAMP - INTERVAL '1 day');

-- 8. HISTORIAL DE CAMBIOS EN EVENTOS (2)
INSERT INTO cambios_evento (id, evento_id, campo, valor_anterior, valor_nuevo, autor_id, fecha) VALUES
                                                                                                    (1, 5, 'lugar', 'Biblioteca', 'Salón de Actos', 3, CURRENT_TIMESTAMP - INTERVAL '3 days'),
                                                                                                    (2, 7, 'inicio', '10:00', '11:00', 2, CURRENT_TIMESTAMP - INTERVAL '2 days');

-- 9. PUBLICACIONES DE RESULTADOS (3 en eventos FINALIZADO)
INSERT INTO publicaciones (id, evento_id, autor_id, texto, creada_en) VALUES
                                                                          (1, 1, 2, '¡Gran éxito en la Feria de Ciencias! El primer premio fue para el proyecto de brazo robótico de 2º Bachillerato.', CURRENT_TIMESTAMP - INTERVAL '14 days'),
                                                                          (2, 1, 5, 'Increíble experiencia presentando nuestro prototipo solar junto a todo el equipo.', CURRENT_TIMESTAMP - INTERVAL '14 days' + INTERVAL '2 hours'),
                                                                          (3, 2, 4, 'Enhorabuena a 4º ESO A por ganar la final del Torneo de Fútbol Sala por 4-2.', CURRENT_TIMESTAMP - INTERVAL '9 days');

-- 10. NOTIFICACIONES (12)
INSERT INTO notificaciones (id, usuario_id, tipo, mensaje, recurso, recurso_id, leida, creada_en) VALUES
                                                                                                      (1, 5, 'EVENTO_MODIFICADO', 'El evento Charla Orientación Selectividad EBAU ha cambiado de lugar a Salón de Actos.', 'EVENTO', 5, FALSE, CURRENT_TIMESTAMP - INTERVAL '3 days'),
                                                                                                      (2, 6, 'EVENTO_MODIFICADO', 'El evento Maratón Solidario Recogida de Alimentos ha cambiado su hora de inicio.', 'EVENTO', 7, FALSE, CURRENT_TIMESTAMP - INTERVAL '2 days'),
                                                                                                      (3, 9, 'EVENTO_MODIFICADO', 'El evento que sigues (Maratón Solidario) ha modificado su horario.', 'EVENTO', 7, TRUE, CURRENT_TIMESTAMP - INTERVAL '2 days'),
                                                                                                      (4, 7, 'LISTA_ESPERA', 'Estás en la posición 1 de la lista de espera para Taller de Robótica Arduino.', 'EVENTO', 4, FALSE, CURRENT_TIMESTAMP - INTERVAL '4 days'),
                                                                                                      (5, 8, 'LISTA_ESPERA', 'Estás en la posición 2 de la lista de espera para Taller de Robótica Arduino.', 'EVENTO', 4, FALSE, CURRENT_TIMESTAMP - INTERVAL '3 days'),
                                                                                                      (6, 5, 'NUEVA_PUBLICACION', 'Lucía Martínez ha publicado resultados en Feria de Ciencias 2026.', 'PUBLICACION', 1, TRUE, CURRENT_TIMESTAMP - INTERVAL '14 days'),
                                                                                                      (7, 6, 'NUEVA_PUBLICACION', 'Lucía Martínez ha publicado resultados en Feria de Ciencias 2026.', 'PUBLICACION', 1, FALSE, CURRENT_TIMESTAMP - INTERVAL '14 days'),
                                                                                                      (8, 8, 'NUEVA_PUBLICACION', 'Javier Sánchez ha publicado resultados en Torneo Intercursos Fútbol Sala.', 'PUBLICACION', 3, TRUE, CURRENT_TIMESTAMP - INTERVAL '9 days'),
                                                                                                      (9, 9, 'NUEVA_PUBLICACION', 'Javier Sánchez ha publicado resultados en Torneo Intercursos Fútbol Sala.', 'PUBLICACION', 3, FALSE, CURRENT_TIMESTAMP - INTERVAL '9 days'),
                                                                                                      (10, 10, 'EVENTO_CANCELADO', 'La actividad Excursión Botánica al Parque ha sido cancelada.', 'EVENTO', 12, FALSE, CURRENT_TIMESTAMP - INTERVAL '1 day'),
                                                                                                      (11, 11, 'RECORDATORIO_24H', 'Recuerda que mañana comienza el Maratón Solidario en el Patio Central.', 'EVENTO', 7, FALSE, CURRENT_TIMESTAMP - INTERVAL '12 hours'),
                                                                                                      (12, 12, 'RECORDATORIO_24H', 'No olvides traer tu aportación para el Maratón Solidario.', 'EVENTO', 7, TRUE, CURRENT_TIMESTAMP - INTERVAL '12 hours');

-- Reiniciar secuencias de PostgreSQL tras insertar IDs explícitos
SELECT setval('cursos_id_seq', (SELECT MAX(id) FROM cursos));
SELECT setval('categorias_id_seq', (SELECT MAX(id) FROM categorias));
SELECT setval('lugares_id_seq', (SELECT MAX(id) FROM lugares));
SELECT setval('usuarios_id_seq', (SELECT MAX(id) FROM usuarios));
SELECT setval('eventos_id_seq', (SELECT MAX(id) FROM eventos));
SELECT setval('inscripciones_id_seq', (SELECT MAX(id) FROM inscripciones));
SELECT setval('cambios_evento_id_seq', (SELECT MAX(id) FROM cambios_evento));
SELECT setval('publicaciones_id_seq', (SELECT MAX(id) FROM publicaciones));
SELECT setval('notificaciones_id_seq', (SELECT MAX(id) FROM notificaciones));