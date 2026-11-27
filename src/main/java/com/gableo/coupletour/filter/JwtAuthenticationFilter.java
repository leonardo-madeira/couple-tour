package com.gableo.coupletour.filter;

import com.gableo.coupletour.dto.ApiErrorDTO;
import com.gableo.coupletour.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !uri.startsWith("/api/")
                || uri.startsWith("/api/auth/")
                || HttpMethod.OPTIONS.matches(request.getMethod())
                || (HttpMethod.GET.matches(request.getMethod()) && uri.equals("/api/pronomes"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String token = extrairToken(request);

        if (token == null) {
            responderNaoAutorizado(response, "Token de autenticação ausente.");
            return;
        }

        try {
            io.jsonwebtoken.Claims claims = jwtService.validarETerClaims(token);
            request.setAttribute("usuarioId", claims.getSubject());
            request.setAttribute("usuarioNome", claims.get("nome"));
            request.setAttribute("usuarioEmail", claims.get("email"));
            request.setAttribute("usuarioPronome", claims.get("pronome"));
            request.setAttribute("usuarioUniqueToken", claims.get("unique_token"));
        } catch (Exception e) {
            responderNaoAutorizado(response, "Token inválido ou expirado.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extrairToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private void responderNaoAutorizado(HttpServletResponse response, String mensagem) throws IOException {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader("WWW-Authenticate", "Bearer");
        objectMapper.writeValue(response.getWriter(), ApiErrorDTO.of(status.value(), status.getReasonPhrase(), mensagem));
    }
}
