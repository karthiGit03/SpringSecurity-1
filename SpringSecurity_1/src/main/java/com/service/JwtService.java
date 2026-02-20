package com.service;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private String secretKey="";
	
	public JwtService() throws Exception {
		KeyGenerator keyGen=KeyGenerator.getInstance("HmacSHA256");
		SecretKey key = keyGen.generateKey();
		secretKey=Base64.getEncoder().encodeToString(key.getEncoded());
	}
	public String generateToken(String username) {
		
		Map<String, Object> claims=new HashMap<>();
		
		return Jwts.builder()
				.addClaims(claims)
				.setSubject(username)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis()+1000*60*15)) //15min
				.signWith(getKey())
				.compact();
	}

	private SecretKey getKey() {
		byte[] key=Decoders.BASE64.decode(secretKey);
		return Keys.hmacShaKeyFor(key);
	}


	 public String getUser(String token) {
	        // extract the username from jwt token
	        return extractClaim(token, Claims::getSubject);
	    }

	    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
	        final Claims claims = extractAllClaims(token);
	        return claimResolver.apply(claims);
	    }

	    private Claims extractAllClaims(String token) {
	        return Jwts.parser()
	                .verifyWith(getKey())   // correct for 0.11.5
	                .build()
	                .parseSignedClaims(token)     // parses and validates JWT
	                .getPayload();                // gets the Claims

	    }

	    public boolean validateToken(String token, UserDetails userDetails) {
	        final String userName = getUser(token);
	        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
	    }

	    private boolean isTokenExpired(String token) {
	        return extractExpiration(token).before(new Date());
	    }

	    private Date extractExpiration(String token) {
	        return extractClaim(token, Claims::getExpiration);
	    }


}
