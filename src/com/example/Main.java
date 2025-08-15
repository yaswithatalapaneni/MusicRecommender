package com.example;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import java.awt.Desktop;
import java.net.URI;

public class Main {
    public static void main(String[] args) throws Exception {
        Server server = new Server(8080);

        ServletContextHandler handler = new ServletContextHandler(ServletContextHandler.SESSIONS);
        handler.setContextPath("/");

        // Register servlet
        handler.addServlet(new ServletHolder(new MusicServlet()), "/recommend");

        // Serve static files from /web
        handler.setResourceBase("web");
        handler.addServlet(DefaultServlet.class, "/");

        server.setHandler(handler);
        server.start();

        // Auto-open browser
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI("http://localhost:8080/index.html"));
                System.out.println("Opening browser at http://localhost:8080/index.html");
            } else {
                System.out.println("Desktop not supported. Open: http://localhost:8080/index.html");
            }
        } catch (Exception e) {
            System.out.println("Couldn't auto-open the browser. Open manually: http://localhost:8080/index.html");
        }

        server.join();
    }
}
