package com.acerlong.acerlong_vws;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Prueba de arranque completo: requiere MySQL en ejecucion. Quite @Disabled para ejecutarla. */
@Disabled("Requiere MySQL en localhost:3306")
@SpringBootTest
class AcerlongVwsApplicationTests {

    @Test
    void contextLoads() {
    }
}
