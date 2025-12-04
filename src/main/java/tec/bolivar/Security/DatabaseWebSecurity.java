package tec.bolivar.Security;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class DatabaseWebSecurity {

    private final CustomLoginSuccessHandler customLoginSuccessHandler;

    // 🔗 Inyectamos el handler en el constructor
    public DatabaseWebSecurity(CustomLoginSuccessHandler customLoginSuccessHandler) {
        this.customLoginSuccessHandler = customLoginSuccessHandler;
    }

    // 🔐 Bean que ahora es explícitamente JdbcUserDetailsManager
    @Bean
    public JdbcUserDetailsManager jdbcUserDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);

        // Usuarios desde tabla `usuario`
        users.setUsersByUsernameQuery(
            "SELECT username, password, estatus = 1 AS enabled " +
            "FROM usuario " +
            "WHERE username = ?"
        );

        // Roles / perfiles
        users.setAuthoritiesByUsernameQuery(
            "SELECT u.username, CONCAT('ROLE_', p.nombre) AS authority " +
            "FROM usuario u " +
            "INNER JOIN usuarioperfil up ON u.id = up.usuario_id " +
            "INNER JOIN perfil p ON p.id = up.perfil_id " +
            "WHERE u.username = ?"
        );

        return users;
    }

    // Password encoder (solo pruebas)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/", "/index", "/login",
                        "/registro-cliente",
                        "/css/**", "/js/**",
                        "/img/**",          // si algún día usas /img
                        "/images/**",      // 👈 AQUÍ está lo importante
                        "/webjars/**")
                    .permitAll()

                .requestMatchers("/usuarios/**")
                    .hasRole("ADMINISTRADOR")

                .requestMatchers("/empleados/**")
                    .hasAnyRole("ADMINISTRADOR", "SUPERVISOR")

                .requestMatchers("/clientes/**")
                    .hasAnyRole("ADMINISTRADOR", "CAJERO")

                .requestMatchers("/productos/**")
                    .hasAnyRole("ADMINISTRADOR", "SUPERVISOR")

                .requestMatchers("/mesas/**")
                    .hasAnyRole("ADMINISTRADOR", "SUPERVISOR", "CAJERO")

                .requestMatchers("/reservas/**")
                    .hasAnyRole("ADMINISTRADOR", "SUPERVISOR", "CAJERO")

                .requestMatchers("/cliente/reservas/**")
                    .hasRole("CLIENTE")

                .requestMatchers(HttpMethod.GET,
                        "/pedidos", "/pedidos/**",
                        "/pedido/*",
                        "/pedidos/*/ticket")
                    .hasAnyRole("ADMINISTRADOR", "CAJERO", "MESERO", "COCINERO")

                .requestMatchers("/pedido/crear")
                    .hasAnyRole("ADMINISTRADOR", "CAJERO", "MESERO")

                .requestMatchers(HttpMethod.POST, "/pedido/guardar")
                    .hasAnyRole("ADMINISTRADOR", "CAJERO", "MESERO")

                .requestMatchers(HttpMethod.POST, "/pedido/eliminar/**")
                    .hasAnyRole("ADMINISTRADOR", "CAJERO", "MESERO")

                // Cualquier otra ruta: autenticado
                .anyRequest().authenticated()
            )

            // ⬇️ Login con handler personalizado
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(customLoginSuccessHandler)
                .permitAll()
            )

            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}
