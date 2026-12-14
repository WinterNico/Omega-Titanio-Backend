package com.example.backend.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.backend.model.Rol;
import com.example.backend.model.Usuario;
import com.example.backend.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    private static final String CLAVE = "clave-de-prueba-solo-para-tests-no-usar-en-produccion";

    @Mock
    private UsuarioRepository usuarioRepository;

    private JwtService jwtService;
    private JwtAuthFilter filtro;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(CLAVE, 900000, 604800000);
        filtro = new JwtAuthFilter(jwtService, usuarioRepository);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void elRolSeLeeDeLaBaseDeDatosYNoDelToken() throws Exception {
        Usuario usuario = usuario(Rol.ADMIN);
        String token = jwtService.generarAccessToken(usuario);

        // Después de emitir el token, el admin le baja el rol a CLIENTE en la BD
        usuario.setRol(Rol.CLIENTE);
        when(usuarioRepository.findByCorreoIgnoreCase("pedro@duoc.cl")).thenReturn(Optional.of(usuario));

        filtro.doFilter(peticionCon(token), new MockHttpServletResponse(), new MockFilterChain());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("ROLE_CLIENTE", auth.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void siElUsuarioYaNoExisteNoQuedaAutenticado() throws Exception {
        String token = jwtService.generarAccessToken(usuario(Rol.ADMIN));
        when(usuarioRepository.findByCorreoIgnoreCase("pedro@duoc.cl")).thenReturn(Optional.empty());

        filtro.doFilter(peticionCon(token), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void sinClaveOClaveCortaElBackendNoArranca() {
        assertThrows(IllegalStateException.class, () -> new JwtService(null, 1, 1));
        assertThrows(IllegalStateException.class, () -> new JwtService("", 1, 1));
        assertThrows(IllegalStateException.class, () -> new JwtService("corta", 1, 1));
    }

    private MockHttpServletRequest peticionCon(String token) {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/usuarios");
        req.addHeader("Authorization", "Bearer " + token);
        return req;
    }

    private Usuario usuario(Rol rol) {
        Usuario u = new Usuario();
        u.setCorreo("pedro@duoc.cl");
        u.setRol(rol);
        return u;
    }
}
