package com.jamesleeh.hikebike;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class Bootstrap implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        event.getServletContext().setAttribute("app", new AppContext());
    }
    @Override public void contextDestroyed(ServletContextEvent event) {
        Object app = event.getServletContext().getAttribute("app");
        if (app instanceof AppContext context) context.close();
    }
}
