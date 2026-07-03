package ufrn.br.miniaturas.config;



import jakarta.servlet.FilterChain;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    //ativa o BCryPt (em resumo, o cara é muito seguro pq usa sequencia HASH)
    @Bean
    public PasswordEncoder passwordEncoder (){
       return new BCryptPasswordEncoder();
    }


    //configurar usuarios

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder){

        UserDetails administrador = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        UserDetails usuario = User.builder()
                .username("usuario")
                .password(passwordEncoder.encode("123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(administrador, usuario);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // restringe as rotas apenas
                        .requestMatchers("/cadastro/**", "/salvar/**", "/apagar/**", "/restaurar/**", "/admin/**").hasRole("ADMIN")

                        // qualquer outro usuario pode ter acesso ao resto logando
                        .anyRequest().authenticated()
                )
                // usa a tela de login do SpringSecurity (eu não sei se dá pra trocar pra uma feita por a gente, esse eu usei como ref o projeto de Taniro)
                .formLogin(form -> form
                        .permitAll() // qualquer um é permitido fazer login
                )
                //libera pra não travar as requisições POST
                .csrf(csrf -> csrf.disable());

                // isso daqui trata a exceção la do usuario pro admin. Procura um pouco sobre, bia


        return http.build();

}

}
