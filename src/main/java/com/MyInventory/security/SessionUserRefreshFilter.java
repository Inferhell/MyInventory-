package com.myinventory.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Vuelve a cargar el usuario de la sesión en cada petición, para que
 * desactivarlo o cambiarle el rol tenga efecto inmediato.
 */
class SessionUserRefreshFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;

    SessionUserRefreshFilter(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication current =
                SecurityContextHolder.getContext().getAuthentication();

        if (current != null && current.getPrincipal() instanceof UserDetails) {
            refresh(current.getName(), request);
        }

        filterChain.doFilter(request, response);
    }

    private void refresh(String email, HttpServletRequest request) {

        UserDetails user = null;

        try {
            user = userDetailsService.loadUserByUsername(email);
        } catch (UsernameNotFoundException ignored) {
            // El usuario ya no existe con ese correo.
        }

        if (user == null || !user.isEnabled()) {

            SecurityContextHolder.clearContext();

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            return;
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        user,
                        null,
                        user.getAuthorities()
                )
        );

        SecurityContextHolder.setContext(context);
    }
}
