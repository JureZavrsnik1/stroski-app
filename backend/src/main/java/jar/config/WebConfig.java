package jar.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final PrijavaInterceptor prijavaInterceptor;

    public WebConfig(PrijavaInterceptor prijavaInterceptor) {
        this.prijavaInterceptor = prijavaInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(prijavaInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/registracija", "/api/auth/prijava");
    }
}
