package es.safareyes.educago;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.safareyes.educago.modelo.*;
import es.safareyes.educago.repositorios.*;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "DB_URL=jdbc:postgresql://127.0.0.1:5438/educago",
        "DB_USER=educago_user",
        "DB_PASSWORD=educago_pass",
        "JWT_SECRET=CambiaEstaClaveSecretaPorUnaDeAlMenos32Caracteres2026"
})
class EducagoIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Autowired
    private ICursoRepository cursoRepository;

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private ILugarRepository lugarRepository;

    @Autowired
    private IEventoRepository eventoRepository;

    @Autowired
    private ICambioEventoRepository cambioEventoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private Curso cursoDam;
    private Categoria categoria;
    private Lugar lugar;
    private Lugar lugar2;
    private Usuario organizador;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();

        cursoDam = cursoRepository.save(Curso.builder().nombre("2º DAM Test").build());
        Curso cursoDaw = cursoRepository.save(Curso.builder().nombre("2º DAW Test").build());

        categoria = categoriaRepository.save(Categoria.builder()
                .nombre("Tecnología Test")
                .icono("code")
                .color("#2563EB")
                .build());

        lugar = lugarRepository.save(Lugar.builder()
                .nombre("Aula Magna Test")
                .aforoMaximo(50)
                .build());

        lugar2 = lugarRepository.save(Lugar.builder()
                .nombre("Salón de Actos Test")
                .aforoMaximo(40)
                .build());

        organizador = usuarioRepository.save(Usuario.builder()
                .email("org.test@educago.es")
                .password(passwordEncoder.encode("Password123!"))
                .nombre("Laura")
                .apellidos("Organizadora")
                .rol(Rol.ORGANIZADOR)
                .build());

        usuarioRepository.save(Usuario.builder()
                .email("org2.test@educago.es")
                .password(passwordEncoder.encode("Password123!"))
                .nombre("Carlos")
                .apellidos("Ajeno")
                .rol(Rol.ORGANIZADOR)
                .build());

        usuarioRepository.save(Usuario.builder()
                .email("alumno.dam@educago.es")
                .password(passwordEncoder.encode("Password123!"))
                .nombre("Ana")
                .apellidos("DAM")
                .rol(Rol.ESTUDIANTE)
                .curso(cursoDam)
                .build());

        usuarioRepository.save(Usuario.builder()
                .email("alumno.daw@educago.es")
                .password(passwordEncoder.encode("Password123!"))
                .nombre("Luis")
                .apellidos("DAW")
                .rol(Rol.ESTUDIANTE)
                .curso(cursoDaw)
                .build());
    }

    private String obtenerToken(String email) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "password": "Password123!"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    @DisplayName("Registro y login devuelven JWT válido; acceso sin token devuelve 401")
    void flujoAutenticacionYSeguridad() throws Exception {
        String registroJson = """
                {
                  "email": "nuevo.alumno@educago.es",
                  "password": "Password123!",
                  "nombre": "Mario",
                  "apellidos": "Nuevo",
                  "cursoId": %d
                }
                """.formatted(cursoDam.getId());

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"));

        mockMvc.perform(get("/api/v1/notificaciones"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("RBAC y propiedad: estudiante recibe 403 en crear/lugares; organizador ajeno 403 al editar")
    void controlRolesYPropiedad() throws Exception {
        String tokenEstudiante = obtenerToken("alumno.dam@educago.es");
        String tokenOrg1 = obtenerToken("org.test@educago.es");
        String tokenOrg2 = obtenerToken("org2.test@educago.es");

        mockMvc.perform(get("/api/v1/lugares")
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isForbidden());

        LocalDateTime inicio = LocalDateTime.now().plusDays(5);
        LocalDateTime fin = inicio.plusHours(2);
        LocalDateTime limite = inicio.minusHours(2);

        String eventoJson = """
                {
                  "titulo": "Taller Spring Boot",
                  "descripcion": "Sesión práctica",
                  "requisitos": "Portátil",
                  "inicio": "%s",
                  "fin": "%s",
                  "aforoMaximo": 20,
                  "fechaLimiteInscripcion": "%s",
                  "lugarId": %d,
                  "categoriaId": %d,
                  "cursosIds": [%d]
                }
                """.formatted(
                inicio.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                fin.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                limite.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                lugar.getId(), categoria.getId(), cursoDam.getId()
        );

        mockMvc.perform(post("/api/v1/eventos")
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson))
                .andExpect(status().isForbidden());

        MvcResult creado = mockMvc.perform(post("/api/v1/eventos")
                        .header("Authorization", "Bearer " + tokenOrg1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andReturn();

        long eventoId = objectMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/eventos/" + eventoId)
                        .header("Authorization", "Bearer " + tokenOrg2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("RN-01 solapamiento de lugar devuelve 409; RN-03 restricción de curso devuelve 403")
    void reglasNegocioSolapamientoYCurso() throws Exception {
        String tokenOrg = obtenerToken("org.test@educago.es");
        String tokenDaw = obtenerToken("alumno.daw@educago.es");

        LocalDateTime inicio = LocalDateTime.now().plusDays(3);
        LocalDateTime fin = inicio.plusHours(2);

        Evento eventoDam = eventoRepository.save(Evento.builder()
                .titulo("Charla Exclusiva DAM")
                .descripcion("Solo DAM")
                .inicio(inicio)
                .fin(fin)
                .estado(EstadoEvento.PUBLICADO)
                .aforoMaximo(10)
                .fechaLimiteInscripcion(inicio.minusHours(1))
                .lugar(lugar)
                .categoria(categoria)
                .organizador(organizador)
                .cursos(Set.of(cursoDam))
                .build());

        String solapadoJson = """
                {
                  "titulo": "Evento Solapado",
                  "descripcion": "Choca en horario",
                  "inicio": "%s",
                  "fin": "%s",
                  "aforoMaximo": 10,
                  "fechaLimiteInscripcion": "%s",
                  "lugarId": %d,
                  "categoriaId": %d,
                  "cursosIds": []
                }
                """.formatted(
                inicio.plusMinutes(30).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                fin.plusMinutes(30).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                inicio.minusHours(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                lugar.getId(), categoria.getId()
        );

        mockMvc.perform(post("/api/v1/eventos")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solapadoJson))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/eventos/" + eventoDam.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDaw)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("RN-05 aforo lleno pasa a EN_ESPERA y cancelar (/me) promociona automáticamente al siguiente")
    void listaEsperaYPromocionAutomatica() throws Exception {
        String tokenDam = obtenerToken("alumno.dam@educago.es");
        String tokenDaw = obtenerToken("alumno.daw@educago.es");

        LocalDateTime inicio = LocalDateTime.now().plusDays(4);
        Evento eventoAforo1 = eventoRepository.save(Evento.builder()
                .titulo("Workshop 1 Plaza")
                .descripcion("Aforo limitado")
                .inicio(inicio)
                .fin(inicio.plusHours(2))
                .estado(EstadoEvento.PUBLICADO)
                .aforoMaximo(1)
                .fechaLimiteInscripcion(inicio.minusHours(1))
                .lugar(lugar)
                .categoria(categoria)
                .organizador(organizador)
                .cursos(Set.of())
                .build());

        mockMvc.perform(post("/api/v1/eventos/" + eventoAforo1.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CON_PLAZA"));

        mockMvc.perform(post("/api/v1/eventos/" + eventoAforo1.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDaw)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("EN_ESPERA"))
                .andExpect(jsonPath("$.posicionEspera").value(1));

        mockMvc.perform(delete("/api/v1/eventos/" + eventoAforo1.getId() + "/inscripciones/me")
                        .header("Authorization", "Bearer " + tokenDam))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", "Bearer " + tokenDaw))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("LISTA_ESPERA"));
    }

    @Test
    @DisplayName("RN-02 transiciones de estado válidas/inválidas y notificación al cancelar evento publicado")
    void cicloVidaEstadosYCancelacion() throws Exception {
        String tokenOrg = obtenerToken("org.test@educago.es");
        String tokenDam = obtenerToken("alumno.dam@educago.es");

        LocalDateTime inicio = LocalDateTime.now().plusDays(6);
        Evento borrador = eventoRepository.save(Evento.builder()
                .titulo("Jornada Ciberseguridad")
                .descripcion("Charla técnica")
                .inicio(inicio)
                .fin(inicio.plusHours(2))
                .estado(EstadoEvento.BORRADOR)
                .aforoMaximo(30)
                .fechaLimiteInscripcion(inicio.minusHours(1))
                .lugar(lugar)
                .categoria(categoria)
                .organizador(organizador)
                .cursos(Set.of())
                .build());

        mockMvc.perform(patch("/api/v1/eventos/" + borrador.getId() + "/estado")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "estado": "FINALIZADO" }
                                """))
                .andExpect(status().is(422));

        mockMvc.perform(patch("/api/v1/eventos/" + borrador.getId() + "/estado")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "estado": "PUBLICADO" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PUBLICADO"));

        mockMvc.perform(post("/api/v1/eventos/" + borrador.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/v1/eventos/" + borrador.getId() + "/estado")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "estado": "CANCELADO" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", "Bearer " + tokenDam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("EVENTO_CANCELADO"));
    }

    @Test
    @DisplayName("RN-08 y RN-09 asistencia y publicación de resultados en evento FINALIZADO")
    void controlAsistenciaYPublicacionResultados() throws Exception {
        String tokenOrg = obtenerToken("org.test@educago.es");
        String tokenDam = obtenerToken("alumno.dam@educago.es");
        String tokenDaw = obtenerToken("alumno.daw@educago.es");

        LocalDateTime inicio = LocalDateTime.now().plusDays(8);
        Evento evento = eventoRepository.save(Evento.builder()
                .titulo("Hackathon Educación")
                .descripcion("Desarrollo rápido")
                .inicio(inicio)
                .fin(inicio.plusHours(3))
                .estado(EstadoEvento.PUBLICADO)
                .aforoMaximo(1)
                .fechaLimiteInscripcion(inicio.minusHours(1))
                .lugar(lugar)
                .categoria(categoria)
                .organizador(organizador)
                .cursos(Set.of())
                .build());

        MvcResult resDam = mockMvc.perform(post("/api/v1/eventos/" + evento.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long inscripcionDamId = objectMapper.readTree(resDam.getResponse().getContentAsString()).get("id").asLong();

        MvcResult resDaw = mockMvc.perform(post("/api/v1/eventos/" + evento.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDaw)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long inscripcionDawId = objectMapper.readTree(resDaw.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/eventos/" + evento.getId() + "/inscripciones/" + inscripcionDamId + "/asistencia")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "asistio": true }
                                """))
                .andExpect(status().is(422));

        mockMvc.perform(patch("/api/v1/eventos/" + evento.getId() + "/estado")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "estado": "FINALIZADO" }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/eventos/" + evento.getId() + "/inscripciones/" + inscripcionDawId + "/asistencia")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "asistio": true }
                                """))
                .andExpect(status().is(422));

        mockMvc.perform(patch("/api/v1/eventos/" + evento.getId() + "/inscripciones/" + inscripcionDamId + "/asistencia")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "asistio": true }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asistio").value(true));

        mockMvc.perform(post("/api/v1/eventos/" + evento.getId() + "/publicaciones")
                        .header("Authorization", "Bearer " + tokenDam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "contenido": "¡Gran experiencia y primer premio para nuestro equipo!" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    @DisplayName("RN-06 edición de fecha/lugar en evento PUBLICADO registra historial y notifica a inscritos")
    void auditoriaCambiosCriticosYNotificacion() throws Exception {
        String tokenOrg = obtenerToken("org.test@educago.es");
        String tokenDam = obtenerToken("alumno.dam@educago.es");

        LocalDateTime inicioOriginal = LocalDateTime.now().plusDays(9);
        LocalDateTime finOriginal = inicioOriginal.plusHours(2);

        Evento eventoPublicado = eventoRepository.save(Evento.builder()
                .titulo("Conferencia IA")
                .descripcion("Aplicaciones prácticas")
                .inicio(inicioOriginal)
                .fin(finOriginal)
                .estado(EstadoEvento.PUBLICADO)
                .aforoMaximo(40)
                .fechaLimiteInscripcion(inicioOriginal.minusHours(2))
                .lugar(lugar)
                .categoria(categoria)
                .organizador(organizador)
                .cursos(Set.of())
                .build());

        mockMvc.perform(post("/api/v1/eventos/" + eventoPublicado.getId() + "/inscripciones")
                        .header("Authorization", "Bearer " + tokenDam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "tipo": "ASISTIRE" }
                                """))
                .andExpect(status().isCreated());

        LocalDateTime nuevoInicio = inicioOriginal.plusHours(3);
        LocalDateTime nuevoFin = finOriginal.plusHours(3);

        String edicionJson = """
                {
                  "titulo": "Conferencia IA",
                  "descripcion": "Aplicaciones prácticas",
                  "requisitos": null,
                  "inicio": "%s",
                  "fin": "%s",
                  "aforoMaximo": 40,
                  "fechaLimiteInscripcion": "%s",
                  "lugarId": %d,
                  "categoriaId": %d,
                  "cursosIds": []
                }
                """.formatted(
                nuevoInicio.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                nuevoFin.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                inicioOriginal.minusHours(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                lugar2.getId(),
                categoria.getId()
        );

        mockMvc.perform(put("/api/v1/eventos/" + eventoPublicado.getId())
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(edicionJson))
                .andExpect(status().isOk());

        List<CambioEvento> cambios = cambioEventoRepository.findAll();
        assertTrue(cambios.stream().anyMatch(c -> c.getEvento().getId().equals(eventoPublicado.getId()) && "inicio".equals(c.getCampo())));
        assertTrue(cambios.stream().anyMatch(c -> c.getEvento().getId().equals(eventoPublicado.getId()) && "lugar".equals(c.getCampo())));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", "Bearer " + tokenDam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("EVENTO_MODIFICADO"));
    }
}