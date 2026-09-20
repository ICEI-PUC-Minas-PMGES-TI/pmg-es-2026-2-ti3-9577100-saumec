package br.com.saumec.comum;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Libera o React para chamar esta API.
 *
 * O navegador, por seguranca, bloqueia um site de chamar um endereço
 * diferente do seu. Como o React roda na porta 5173 e a API na 8080,
 * precisamos avisar aqui que essa chamada e permitida.
 *
 * Se um dia o front rodar em outro endereço, e so acrescentar na lista.
 */
@Configuration
public class ConfiguracaoCors implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }

}
