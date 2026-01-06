package ru.itis.filters;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class ErrorHandlingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            // Логируем ошибку
            e.printStackTrace();

            // Перенаправляем на страницу ошибки
            req.setAttribute("statusCode", 500);
            req.setAttribute("errorMessage", e.getMessage());
            req.getRequestDispatcher("/error").forward(req, resp);
        }
    }
}