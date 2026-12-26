package com.jamesleeh.hikebike;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/workouts/*")
public class DetailServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String[] parts = req.getPathInfo() == null ? new String[0] : req.getPathInfo().split("/");
        if (parts.length != 3) { res.sendError(404); return; }
        Workout workout = ListServlet.app(req).store().find(parts[1], parts[2]);
        if (workout == null) { res.sendError(404); return; }
        req.setAttribute("workout", workout);
        req.setAttribute("imageUrl", ListServlet.app(req).imageUrl(workout.imageKey()));
        req.getRequestDispatcher("/WEB-INF/views/detail.jsp").forward(req, res);
    }
}
