package ru.itis.filters;

import ru.itis.model.UserEntity;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private final List<String> protectedUrls = Arrays.asList(
            "/trainer",
            "/watch",
            "/profile",
            "/check-variant",
            "/result",
            "/main"
    );

    private final List<String> publicUrls = Arrays.asList(
            "/login",
            "/register",
            "/subjects",
            "/error",
            "/css/",
            "/js/",
            "/images/",
            "/download-file",
            "/home"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        System.out.println("AuthFilter: Checking access for " + path);

        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

        boolean isPublicUrl = isPublicUrl(path);

        boolean requiresAuth = requiresAuth(path);

        if (requiresAuth && !isLoggedIn) {
            System.out.println("AuthFilter: Access denied to " + path + " - user not logged in");

            String redirectUrl = httpRequest.getRequestURL().toString();
            String queryString = httpRequest.getQueryString();
            if (queryString != null) {
                redirectUrl += "?" + queryString;
            }

            session = httpRequest.getSession(true);
            session.setAttribute("redirectAfterLogin", redirectUrl);

            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        if (isLoggedIn && (path.equals("/login") || path.equals("/register"))) {
            System.out.println("AuthFilter: Logged in user trying to access auth pages - redirecting to main");
            httpResponse.sendRedirect(contextPath + "/main");
            return;
        }

        System.out.println("AuthFilter: Access granted to " + path);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private boolean requiresAuth(String path) {
        return protectedUrls.stream().anyMatch(path::startsWith);
    }

    private boolean isPublicUrl(String path) {
        return publicUrls.stream().anyMatch(path::startsWith) ||
                path.equals("/") ||
                path.startsWith("/WEB-INF/");
    }
}