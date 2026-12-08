package com.multiaz.apigateway.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

class JwtAuthFilterTest {

    private static final String TEST_JWT_SECRET = "OxkqedAv+B5woSU8ydR14NlkbxvtJyER1WbGOw2MAXA=";
    private static final String OTHER_ISSUER_SECRET = "FaB4+OIttZanAYOHO2YpSPGcgmLgFHcU+tW0aEkQijQ=";
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach 
    void setup() {

        jwtAuthFilter = new JwtAuthFilter();
        ReflectionTestUtils.setField(jwtAuthFilter, "jwtSecret", TEST_JWT_SECRET);

    }


    @Test 
    void shouldPassRequestWhenTokenIsSignedByAuthService() throws IOException, ServletException {

        String token = signTokenWith(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/models");

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        
        jwtAuthFilter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
    }

    @Test 
    void shouldFailRequestWhenOtherIssuerSecret() throws IOException, ServletException {

        String token = signTokenWith(OTHER_ISSUER_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/models");

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());
    }

    @Test 
    void shouldReplaceClientUserIdWithTokenSubject() throws IOException, ServletException {

        String token = signTokenWith(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");
        
        request.addHeader("Authorization", "Bearer " + token);
        request.addHeader("x-user-id", "id-other-user");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);

        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        assertEquals("id-user", forwarded.getHeader("X-User-Id"));

    }

    @Test 
    void shouldReplaceClientUserIdInAllHeaderValues() throws IOException, ServletException {

        String token = signTokenWith(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");

        request.addHeader("Authorization", "Bearer " + token);
        request.addHeader("x-user-id", "id-other-user");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);
        
        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        assertEquals(List.of("id-user"), Collections.list(forwarded.getHeaders("X-User-Id")));

    }

    @Test
    void shouldListUserIdHeaderOnlyOnce() throws IOException, ServletException {

        String token = signTokenWith(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");

        request.addHeader("Authorization", "Bearer " + token);
        request.addHeader("x-user-id", "id-user-id");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);

        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        assertEquals(1, Collections.list(forwarded.getHeaderNames()).stream().filter(name -> name.equalsIgnoreCase("x-user-id")).count());

    } 

    @Test
    void shouldListUserIdHeaderWhenClientDoesNotSendIt() throws IOException, ServletException {

        String token = signTokenWith(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);

        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        assertEquals(1, Collections.list(forwarded.getHeaderNames()).stream().filter(name -> name.equalsIgnoreCase("x-user-id")).count());

    }

    @Test
    void shouldRejectValidTokenWithoutSubject() throws IOException, ServletException{

        String token = signTokenWithoutSub(TEST_JWT_SECRET);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());

    }

    @Test
    void shouldRejectValidTokenWithoutAuthorization() throws IOException, ServletException {


        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/predictions");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtAuthFilter.doFilter(request, response, chain);


        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());

    }

    // Simula el comportamiento de JwtService del servicio AUTH-SERVICE     
    private String signTokenWith(String secret) {

        SecretKey secretKey =  Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

        return Jwts.builder()
            .subject("id-user")
            .expiration(new Date(new Date().getTime() + 100000))
            .signWith(secretKey)
            .compact();
        
    }

    private String signTokenWithoutSub(String secret) {

        SecretKey secretKey =  Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

        return Jwts.builder()
            .expiration(new Date(new Date().getTime() + 100000))
            .signWith(secretKey)
            .compact();
        
    }


}
