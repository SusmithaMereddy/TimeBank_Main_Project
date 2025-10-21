package com.timebank.timebank_application.backend.security;

import com.timebank.timebank_application.backend.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * A custom filter that executes once per request. Its job is to:
 * 1. Parse the JWT from the Authorization header.
 * 2. Validate the token.
 * 3. If the token is valid, load the user details and set the user as authenticated
 *    in Spring Security's context.
 * This allows the user to access protected endpoints for the duration of the request.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * The core logic of the filter.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 1. Attempt to extract the JWT from the request's Authorization header.
            String jwt = getJwtFromRequest(request);

            // 2. Validate the token.
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // 3. If the token is valid, get the username from the token.
                String username = tokenProvider.getUsernameFromJWT(jwt);

                // 4. Load the user's details from the database using the username.
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 5. Create an authentication object using the user details and their authorities.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                // 6. Attach additional details from the request (like IP address) to the authentication object.
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 7. THE MOST IMPORTANT STEP: Set the authentication object in the SecurityContext.
                // This tells Spring Security that the current user is authenticated.
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        // 8. Always proceed with the filter chain, regardless of authentication success.
        filterChain.doFilter(request, response);
    }

    /**
     * A helper method to extract the JWT from the "Authorization" header.
     * The expected format is "Bearer <token>".
     *
     * @param request The incoming HTTP request.
     * @return The JWT string, or null if not found or malformed.
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        // Check if the header exists and is in the correct "Bearer " format.
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // Return the token part of the string (after "Bearer ").
            return bearerToken.substring(7);
        }

        return null;
    }
}