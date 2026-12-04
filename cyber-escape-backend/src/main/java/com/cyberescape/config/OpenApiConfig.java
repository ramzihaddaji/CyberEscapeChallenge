package com.cyberescape.config;

import com.cyberescape.util.ApiHeaders;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cyberEscapeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cyber Escape Challenge API")
                        .version("1.0.0")
                        .description("API REST du mini-jeu d'évasion numérique. Les routes de session exigent l'en-tête "
                                + ApiHeaders.SESSION_TOKEN + " renvoyé par POST /api/game/start."))
                .components(new Components().addSecuritySchemes("sessionToken",
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER).name(ApiHeaders.SESSION_TOKEN)))
                .addSecurityItem(new SecurityRequirement().addList("sessionToken"));
    }
}
