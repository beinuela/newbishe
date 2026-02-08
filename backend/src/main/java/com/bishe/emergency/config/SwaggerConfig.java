package com.bishe.emergency.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI 閰嶇疆
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("搴旀€ョ墿璧勭鐞嗙郴缁?API")
                        .version("1.0.0")
                        .description("搴旀€ョ墿璧勭鐞嗙郴缁熺殑RESTful API鏂囨。锛屽寘鎷渶姹傜鐞嗐€佹櫤鑳藉垎閰嶃€侀厤閫佽窡韪瓑鍔熻兘")
                        .contact(new Contact()
                                .name("Emergency Supply Team")
                                .email("support@emergency-supply.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
