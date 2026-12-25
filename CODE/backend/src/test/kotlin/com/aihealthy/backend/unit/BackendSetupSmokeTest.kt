package com.aihealthy.backend.unit

import com.aihealthy.backend.AiHealthyBackendApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import kotlin.test.Test
import kotlin.test.assertNotNull

class BackendSetupSmokeTest {

    @Test
    fun `application entry point is annotated with SpringBootApplication`() {
        val annotation = AiHealthyBackendApplication::class.java
            .getAnnotation(SpringBootApplication::class.java)
        assertNotNull(annotation)
    }
}
