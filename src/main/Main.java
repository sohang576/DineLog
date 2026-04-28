package main;

import com.sun.net.httpserver.HttpServer;
import main.handler.ResturantHandler;
import main.handler.VisitHandler;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {

        // Create HTTP server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Register routes
        server.createContext("/restaurants", new ResturantHandler());
        server.createContext("/visits", new VisitHandler());

        // Start the server
        server.setExecutor(null); // default executor
        server.start();

        System.out.println("─────────────────────────────────────");
        System.out.println("  🍽️  DineLog server started!");
        System.out.println("  Running on http://localhost:8080");
        System.out.println("─────────────────────────────────────");
        System.out.println("  Routes:");
        System.out.println("  GET    /restaurants");
        System.out.println("  POST   /restaurants");
        System.out.println("  DELETE /restaurants/{id}");
        System.out.println("  GET    /restaurants/top");
        System.out.println("  GET    /restaurants/cuisine/{type}");
        System.out.println("  GET    /visits");
        System.out.println("  POST   /visits");
        System.out.println("  DELETE /visits/{id}");
        System.out.println("  GET    /visits/restaurant/{id}");
        System.out.println("  GET    /visits/rating/{min}");
        System.out.println("─────────────────────────────────────");
    }
}