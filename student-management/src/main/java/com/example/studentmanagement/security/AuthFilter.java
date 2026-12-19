package com.example.studentmanagement.security;

import com.example.studentmanagement.controller.AuthController;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Redirects unauthenticated page visits to /login.html and guards /api/students/**. */
@Component
public class AuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(AuthController.SESSION_USER_ID) != null;

        if (path.equals("/") || path.equals("/index.html")) {
            response.setHeader("Cache-Control", "no-store");
            if (!loggedIn) {
                response.sendRedirect("/login.html");
                return;
            }
        } else if (path.equals("/login.html")) {
            response.setHeader("Cache-Control", "no-store");
            if (loggedIn) {
                response.sendRedirect("/");
                return;
            }
        } else if (path.startsWith("/api/students")) {
            response.setHeader("Cache-Control", "no-store");
            if (!loggedIn) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"message\":\"Please sign in to continue\"}");
                return;
            }
        } else if (path.equals("/app.js") && !loggedIn) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        chain.doFilter(request, response);
    }
}

