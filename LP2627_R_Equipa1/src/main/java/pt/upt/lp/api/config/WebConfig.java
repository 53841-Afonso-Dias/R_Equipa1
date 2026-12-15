package pt.upt.lp.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Só a API exige login; o Swagger (/swagger-ui.html) fica livre.
        registry.addInterceptor(new AutenticacaoInterceptor()).addPathPatterns("/api/**");
    }
}
