package cl.mastermartini.api.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("API Master Martini")
            .version("1.0")
            .description("Videos, cursos, eventos, usuarios e inscripciones de la app Master Martini")
    )
}
