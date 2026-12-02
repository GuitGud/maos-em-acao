package br.org.maosemacao.infrastructure;
import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.*;
@Configuration
public class Security {
    @Bean PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder() {
            private boolean fitsBCrypt(CharSequence password) {
                return password != null && password.toString().getBytes(StandardCharsets.UTF_8).length <= 72;
            }

            @Override public String encode(CharSequence rawPassword) {
                Rule.require(fitsBCrypt(rawPassword), "A senha deve ocupar até 72 bytes em UTF-8.");
                return super.encode(rawPassword);
            }

            @Override public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return fitsBCrypt(rawPassword) && super.matches(rawPassword, encodedPassword);
            }
        };
    }
    @Bean UserDetailsService users(VolunteerRepository people) {
        return email -> {
            Volunteer v=people.volunteers().stream().filter(u->u.email().equalsIgnoreCase(email)).findFirst().orElseThrow(()->new UsernameNotFoundException("Credenciais inválidas"));
            return User.withUsername(v.email()).password(v.passwordHash()).roles(v.role()).build();
        };
    }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a->a.requestMatchers("/api/register","/api/csrf","/api/login","/","/index.html","/*.js","/*.css","/*.ico","/assets/**").permitAll().anyRequest().authenticated());
        http.csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()));
        http.formLogin(f->f.loginProcessingUrl("/api/login").usernameParameter("email")
            .successHandler((req,res,auth)->{res.setStatus(204);})
            .failureHandler((req,res,ex)->{res.setStatus(401);res.setContentType("application/json");res.getWriter().write("{\"message\":\"E-mail ou senha inválidos\"}");}));
        http.logout(l->l.logoutUrl("/api/logout").logoutSuccessHandler((req,res,auth)->res.setStatus(204)));
        http.exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->res.sendError(401)).accessDeniedHandler((req,res,ex)->res.sendError(403)));
        http.headers(h->h.contentSecurityPolicy(c->c.policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'")));
        return http.build();
    }
}
