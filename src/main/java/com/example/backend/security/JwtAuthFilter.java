package com.example.backend.security;

import com.example.backend.model.Usuario;
import com.example.backend.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// Se ejecutara por cada peticion, antes de llegar a los controladores
// No es @Component a proposito, lo registra el SecurityConfig asi no se ejecuta dos veces
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository){
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")){
            String token = header.substring(7); // esto quita el "Bearer "

            try {
                Claims claims = jwtService.validar(token);
                // Solo access tokens sirven para entrar a la API
                if (JwtService.TIPO_ACCESS.equals(claims.get("tipo", String.class))){
                    // El token solo dice QUIÉN es (correo). El rol se lee SIEMPRE desde la BD:
                    // si el admin cambia el rol o borra al usuario, se aplica en la siguiente petición.
                    Optional<Usuario> usuario = usuarioRepository.findByCorreoIgnoreCase(claims.getSubject());
                    if (usuario.isPresent()) {
                        Usuario u = usuario.get();
                        var autenticacion = new UsernamePasswordAuthenticationToken(
                                u.getCorreo(),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name())));
                        SecurityContextHolder.getContext().setAuthentication(autenticacion);
                    }
                }
            } catch (JwtException | IllegalArgumentException e) {
                // Se limpia el contexto
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response); // Esto para que las rutas publicas puedan pasar
    }
}
