package com.mayank.moneymanager.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.function.Function;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
   @Value("${app.jwt.secret}")
   private String jwtSecret;
   @Value("${app.jwt.expiration}")
   private long jwtExpiration;

   public String generateToken(String email) {
      return Jwts.builder().subject(email).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + this.jwtExpiration)).signWith(this.getSigningKey()).compact();
   }

   public String extractUsername(String token) {
      return (String)this.extractClaim(token, Claims::getSubject);
   }

   public Date extractExpiration(String token) {
      return (Date)this.extractClaim(token, Claims::getExpiration);
   }

   public boolean isTokenValid(String token, String email) {
      return this.extractUsername(token).equals(email) && !this.isTokenExpired(token);
   }

   public boolean isTokenValid(String token, UserDetails userDetails) {
      return this.extractUsername(token).equals(userDetails.getUsername()) && !this.isTokenExpired(token);
   }

   private boolean isTokenExpired(String token) {
      return this.extractExpiration(token).before(new Date());
   }

   private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
      Claims claims = this.extractAllClaims(token);
      return (T)claimsResolver.apply(claims);
   }

   private Claims extractAllClaims(String token) {
      return (Claims)Jwts.parser().verifyWith(this.getSigningKey()).build().parseSignedClaims(token).getPayload();
   }

   private SecretKey getSigningKey() {
      byte[] keyBytes = (byte[])Decoders.BASE64.decode(this.jwtSecret);
      return Keys.hmacShaKeyFor(keyBytes);
   }
}
