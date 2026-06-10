package com.mayank.moneymanager.security;

import com.mayank.moneymanager.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.Generated;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {
   private final UserDetailsService userDetailsService;
   private final JwtUtil jwtUtil;

   protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
      String authHeader = request.getHeader("Authorization");
      String email = null;
      String jwt = null;

      try {
         if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            email = this.jwtUtil.extractUsername(jwt);
         }

         if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);
            if (this.jwtUtil.isTokenValid(jwt, userDetails)) {
               UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, (Object)null, userDetails.getAuthorities());
               authToken.setDetails((new WebAuthenticationDetailsSource()).buildDetails(request));
               SecurityContextHolder.getContext().setAuthentication(authToken);
            }
         }
      } catch (IllegalArgumentException | JwtException var9) {
         response.setStatus(401);
         response.getWriter().write("Invalid or expired JWT token");
         return;
      }

      filterChain.doFilter(request, response);
   }

   @Generated
   public JwtRequestFilter(final UserDetailsService userDetailsService, final JwtUtil jwtUtil) {
      this.userDetailsService = userDetailsService;
      this.jwtUtil = jwtUtil;
   }
}
