package com.lifeline.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Filter generating and enforcing Anti-CSRF (Cross-Site Request Forgery) tokens
 * for all state-changing HTTP requests.
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = "/*")
public class CsrfFilter implements Filter {

    public static final String CSRF_PARAM_NAME = "csrfToken";
    public static final String CSRF_SESSION_ATTR = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(true);
        String sessionToken = (String) session.getAttribute(CSRF_SESSION_ATTR);

        if (sessionToken == null) {
            byte[] tokenBytes = new byte[24];
            RANDOM.nextBytes(tokenBytes);
            sessionToken = HexFormat.of().formatHex(tokenBytes);
            session.setAttribute(CSRF_SESSION_ATTR, sessionToken);
        }

        // Expose token to request attributes so JSPs can easily render it in forms
        httpRequest.setAttribute(CSRF_PARAM_NAME, sessionToken);

        String method = httpRequest.getMethod();
        // Enforce CSRF token verification on state-altering requests
        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
            String requestToken = httpRequest.getParameter(CSRF_PARAM_NAME);

            // Allow /login to establish initial session if needed, but verify token if present
            String servletPath = httpRequest.getServletPath();
            boolean isLogin = "/login".equalsIgnoreCase(servletPath);

            if (!isLogin) {
                if (requestToken == null || !sessionToken.equals(requestToken)) {
                    httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF security token.");
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
