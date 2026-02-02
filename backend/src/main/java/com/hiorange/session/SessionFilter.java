package com.hiorange.session;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class SessionFilter extends OncePerRequestFilter {

    public static final String COOKIE_NAME = "session_id";
    public static final String REQUEST_ATTR_SESSION_ID = "sessionId";

    private final SessionService sessionService;

    public SessionFilter(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String sessionId = readSessionIdFromCookie(request);
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            sessionService.getOrCreate(sessionId);
            Cookie cookie = new Cookie(COOKIE_NAME, sessionId);
            cookie.setPath("/");
            cookie.setMaxAge(-1); // session cookie
            response.addCookie(cookie);
        } else {
            sessionService.getOrCreate(sessionId);
        }
        request.setAttribute(REQUEST_ATTR_SESSION_ID, sessionId);
        filterChain.doFilter(request, response);
    }

    private String readSessionIdFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if (COOKIE_NAME.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}
