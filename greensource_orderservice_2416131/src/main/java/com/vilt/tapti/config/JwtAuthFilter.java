package com.vilt.tapti.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

//@Component
//public class JwtAuthFilter extends OncePerRequestFilter {
//
//    private final JwtUtil jwtUtil;
//
//    public JwtAuthFilter(JwtUtil jwtUtil) {
//        this.jwtUtil = jwtUtil;
//    }
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String authHeader = request.getHeader("Authorization");
//        String token = null;
//
//        if (authHeader != null && authHeader.startsWith("Bearer ")) {
//            token = authHeader.substring(7);
//        }
//
////        if (token != null && jwtUtil.validateToken(token)) {
////            String username = jwtUtil.extractUsername(token);
////            String role = jwtUtil.extractRole(token);
////
////            UsernamePasswordAuthenticationToken authToken =
////                    new UsernamePasswordAuthenticationToken(
////                            new User(username, "", List.of(() -> role)),
////                            null,
////                            List.of(() -> role)
////                    );
////            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
////
////            SecurityContextHolder.getContext().setAuthentication(authToken);
////        }
//        if (token != null && jwtUtil.validateToken(token)) {
//            String userId = jwtUtil.extractUsername(token); // actually the userId as string
//            String role = jwtUtil.extractRole(token);
//
//            UsernamePasswordAuthenticationToken authToken =
//                    new UsernamePasswordAuthenticationToken(
//                            userId,  // principal → will store userId
//                            null,
//                            List.of(() -> "ROLE_" + role.toUpperCase()) // Spring expects "ROLE_"
//                    );
//
//            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//            SecurityContextHolder.getContext().setAuthentication(authToken);
//        }
//
//
//        filterChain.doFilter(request, response);
//    }
//}
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtUtil.validateToken(token)) {
                String userId = jwtUtil.extractUsername(token); // actually the userId
                String role = jwtUtil.extractRole(token);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userId,  // principal = userId
                                null,
                                List.of(() -> "ROLE_" + role.toUpperCase())
                        );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
