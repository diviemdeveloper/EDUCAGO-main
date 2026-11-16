package es.safareyes.educago;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "DB_URL=jdbc:postgresql://127.0.0.1:5438/educago",
        "DB_USER=educago_user",
        "DB_PASSWORD=educago_pass",
        "JWT_SECRET=CambiaEstaClaveSecretaPorUnaDeAlMenos32Caracteres2026"
})
class EducagoApplicationTests {

    @Test
    void contextLoads() {
    }
}