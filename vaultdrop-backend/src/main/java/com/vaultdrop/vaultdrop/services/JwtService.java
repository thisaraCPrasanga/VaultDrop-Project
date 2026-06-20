package com.vaultdrop.vaultdrop.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class JwtService {


    private String secret="mySecretKeyForJWT12345678901234567890";

    /*
     * 🔐 JWT SECRET KEY
     *
     * This is the secret key used to:
     * 1. SIGN JWT tokens (when creating token)
     * 2. VERIFY JWT tokens (when validating token)
     *
     * 🧠 How it works:
     * - When user logs in, server creates a JWT using this secret.
     * - Later, when user sends the token, server uses the SAME secret
     *   to check if the token is valid or tampered.
     *
     * ⚠️ Important rules:
     * - This secret should NEVER be shared publicly.
     * - It should NOT be hardcoded in production code.
     * - It should be stored in environment variables or config files.
     *
     * 🔄 Does it change?
     * - Normally NO (kept stable for long time).
     * - If you change it, ALL existing JWT tokens become invalid.
     *   → Users will be logged out automatically.
     *
     * 🏢 Production best practice:
     * jwt.secret=${JWT_SECRET}
     *
     * (So different environments can use different secure secrets)
     */


    @Value("${jwt.expiration:300000}")
    private Long expiration;


    @Value("604800000")
    private Long refreshExpiration;


    private Key getSigningKey(){
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String username){
        Map<String,Object> claims = new HashMap<>();
        claims.put("type","access");

        return Jwts.builder()
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+expiration))
                .setSubject(username)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String username){
        Map<String, Object> claims = new HashMap<>();  //claims used to store custom data to jwt
        claims.put("type","refresh");

        return Jwts.builder()
                .setSubject(username)
                // Add custom claims (extra data)
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+refreshExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername (String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public Boolean validateToken(String token){
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        }catch (Exception e){
            log.error("Invalid token",e);
            return false;
        }
    }

    public  boolean isTokenExpired(String token){
        try{
            var expired = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();
            return expired.before(new Date());
        }catch (Exception e){
            return true;
        }
    }
}



//
///**
// * Generates a JWT token for the authenticated user.
// *
// * JWT Structure:
// * Header.Payload.Signature
// *
// * Example Flow:
// * 1. User logs in successfully.
// * 2. Username/email is passed to this method.
// * 3. JWT is created with user information and expiration time.
// * 4. Token is signed using HS256 and a secret key.
// * 5. Generated token is returned to the client.
// */
//public String generateToken(String username) {
//
//    return Jwts.builder()
//
//            // Stores the identity of the token owner.
//            // Usually email or username.
//            // Saved as the "sub" (subject) claim.
//            .setSubject(username)
//
//            // Stores the token creation time.
//            // Saved as the "iat" (issued at) claim.
//            .setIssuedAt(new Date())
//
//            // Stores when the token becomes invalid.
//            // Saved as the "exp" (expiration) claim.
//            // Current time + configured expiration period.
//            .setExpiration(
//                    new Date(System.currentTimeMillis() + expiration)
//            )
//
//            // Creates a digital signature using:
//            // 1. Secret key
//            // 2. HS256 algorithm
//            //
//            // This prevents attackers from modifying
//            // token contents.
//            .signWith(
//                    getSigningKey(),
//                    SignatureAlgorithm.HS256
//            )
//
//            // Converts JWT object into a compact String:
//            // Header.Payload.Signature
//            .compact();
//}

//
///**
// * Extracts the username/email stored inside a JWT token.
// *
// * Validation Steps:
// * 1. Read token header.
// * 2. Verify token signature using secret key.
// * 3. Verify token structure.
// * 4. Verify expiration date.
// * 5. Read payload claims.
// * 6. Return the subject (username/email).
// */
//public String extractUsername(String token) {
//
//    return Jwts.parserBuilder()
//
//            // Secret key used to verify token signature.
//            .setSigningKey(getSigningKey())
//
//            // Builds the JWT parser.
//            .build()
//
//            // Parses and validates the token.
//            // Throws exception if:
//            // - Signature is invalid
//            // - Token expired
//            // - Token malformed
//            .parseClaimsJws(token)
//
//            // Returns the payload section (claims).
//            .getBody()
//
//            // Returns the subject ("sub" claim).
//            // This is the username/email stored when
//            // the token was created.
//            .getSubject();
//}
//
///**
// * Validates a JWT token.
// *
// * Validation checks:
// * 1. Token signature is correct.
// * 2. Token has not expired.
// * 3. Token format is valid.
// * 4. Token was signed using our secret key.
// *
// * Returns:
// * true  -> token is valid
// * false -> token is invalid, expired, or tampered with
// */
//public boolean validateToken(String token) {
//
//    try {
//
//        // Parse and validate the JWT token.
//        // This automatically checks:
//        // - Signature validity
//        // - Expiration date
//        // - Token structure
//        Jwts.parserBuilder()
//                .setSigningKey(getSigningKey())
//                .build()
//                .parseClaimsJws(token);
//
//        // No exception means token is valid.
//        return true;
//
//    } catch (Exception e) {
//
//        // Any exception means validation failed.
//        // Examples:
//        // - ExpiredJwtException
//        // - SignatureException
//        // - MalformedJwtException
//        // - IllegalArgumentException
//        return false;
//    }
//}