package com.jamesleeh.hikebike;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Year;

@WebServlet("/workouts")
public class ListServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String year = req.getParameter("year");
        if (year == null || !year.matches("\\d{4}")) year = "2027";
        req.setAttribute("year", year);
        req.setAttribute("currentYear", Year.now().getValue());
        req.setAttribute("workouts", app(req).store().forYear(year));
        req.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(req, res);
    }
    static AppContext app(HttpServletRequest req) { return (AppContext) req.getServletContext().getAttribute("app"); }
}
