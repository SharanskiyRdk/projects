package ru.itis.servlets.welcome;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/home")
public class WelcomePageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("WelcomePageServlet: doGet called");
        req.getSession(true).setAttribute("errors", null);

        String path = "/WEB-INF/views/welcome.jsp";
        System.out.println("Forwarding to: " + path);

        req.getRequestDispatcher(path).forward(req, resp);
    }
}