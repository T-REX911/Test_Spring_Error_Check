package com.smartTeck.SpringJWT_03.util;

import com.smartTeck.SpringJWT_03.service.CustomUserDetailsService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtService {
    //private final String SECRET_KEY = "======================Thumula=Spring===========================";
    //private final String SECRET_KEY = "467496097cac4e44c7734af1dc853b02543ab5b7e9b1d5b525f2ae194c7858ccb88f016bd9d4839bc7c474931fca12f4ba69166d64f1e43d6e2ed8d8f0a3ad02";
    @Autowired
    CustomUserDetailsService customUserDetailsService;
    @Value("${jwt.app.jwtSecret}")
    private String SECRET_KEY;

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    }
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                //to increase the length
                .claim("role", "ADMIN")
                .claim("tenantId", "tenant_12345")
                .claim("permissions", List.of("read", "write", "delete"))
                //end of length increase
                .claim("roles",customUserDetailsService.loadUserByUsername(username).getAuthorities())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 hours
                //.signWith(SignatureAlgorithm.HS256, SECRET_KEY)  //old mothods
                .signWith(getSignKey(), SignatureAlgorithm.HS256) //HS256
                .compact();
    }

    public String extractUsername(String token) {
        /*Jwt parse = Jwts.parserBuilder().setSigningKey(SECRET_KEY).build().parse(token);
        return parse.toString();*/

        /*return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token)
                .getBody().getSubject();*///working

        return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token)
                .getBody().getSubject();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        /*Date expiration = Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token)
                .getBody().getExpiration();*///working

        Date expiration = Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token)
                .getBody().getExpiration();

        return expiration.before(new Date());
    }
}
