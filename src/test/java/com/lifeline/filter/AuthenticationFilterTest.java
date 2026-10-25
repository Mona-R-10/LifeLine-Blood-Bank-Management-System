package com.lifeline.filter;

import com.lifeline.model.Admin;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private FilterChain chain;

    @Test
    @DisplayName("Should redirect unauthenticated request to /login")
    void testUnauthenticatedRedirect() throws Exception {
        AuthenticationFilter filter = new AuthenticationFilter();

        when(request.getSession(false)).thenReturn(null);
        when(request.getContextPath()).thenReturn("/lifeline");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/lifeline/login?error=session_expired");
        verify(chain, never()).doFilter(request, response);
        verify(response).setHeader("X-Content-Type-Options", "nosniff");
        verify(response).setHeader("X-Frame-Options", "SAMEORIGIN");
    }

    @Test
    @DisplayName("Should allow authenticated admin request through filter chain")
    void testAuthenticatedAccessAllowed() throws Exception {
        AuthenticationFilter filter = new AuthenticationFilter();

        Admin admin = new Admin(1, "admin", "Admin User", "admin@lifeline.org", "ADMIN", "ACTIVE");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("adminUser")).thenReturn(admin);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
