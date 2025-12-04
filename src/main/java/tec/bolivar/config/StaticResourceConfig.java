package tec.bolivar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    // Carpeta física donde se guardan las imágenes
    @Value("${app.upload.dir:C:/productos}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Convierte la ruta absoluta a URI (ej: file:/C:/productos/)
        String location = Paths.get(uploadDir).toAbsolutePath().toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }

        // Alias principal: /uploads/**  -> apunta solo a C:/productos
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);

        // Alias alternativo: /images/** -> busca primero en resources/static/images,
        // y luego en la carpeta física C:/productos
        registry.addResourceHandler("/images/**")
                .addResourceLocations(
                        "classpath:/static/images/",
                        location
                );
    }
}
