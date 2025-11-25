package com.example.variant_a;

import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import com.example.variant_a.config.DatabaseConfig;
import com.example.variant_a.resource.CategoryResource;
import com.example.variant_a.resource.ItemResource;
import com.example.variant_a.service.ServiceLocator;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class Application {

    public static final String BASE_URI = "http://0.0.0.0:8080/api/";

    public static HttpServer startServer() {
        final ResourceConfig rc = new ResourceConfig()
                .packages("com.example.variant_a")
                .register(CategoryResource.class)
                .register(ItemResource.class);

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Starting Variant A REST API...");
        
        // Initialize database connection
        EntityManagerFactory emf = DatabaseConfig.getEntityManagerFactory();
        EntityManager em = emf.createEntityManager();
        
        // Initialize ServiceLocator with EntityManager
        ServiceLocator.initialize(em);
        System.out.println("ServiceLocator initialized successfully");

        // Start HTTP server
        final HttpServer server = startServer();
        System.out.println(String.format("Jersey app started with WADL available at "
                + "%sapplication.wadl", BASE_URI));
        System.out.println("API Endpoints:");
        System.out.println("  GET    " + BASE_URI + "categories");
        System.out.println("  GET    " + BASE_URI + "categories/{id}");
        System.out.println("  POST   " + BASE_URI + "categories");
        System.out.println("  PUT    " + BASE_URI + "categories/{id}");
        System.out.println("  DELETE " + BASE_URI + "categories/{id}");
        System.out.println("  GET    " + BASE_URI + "items");
        System.out.println("  GET    " + BASE_URI + "items?categoryId={id}");
        System.out.println("  GET    " + BASE_URI + "items/{id}");
        System.out.println("  POST   " + BASE_URI + "items");
        System.out.println("  PUT    " + BASE_URI + "items/{id}");
        System.out.println("  DELETE " + BASE_URI + "items/{id}");
        System.out.println("\nPress Enter to stop the server...");
        
        System.in.read();
        
        System.out.println("Shutting down...");
        server.shutdownNow();
        em.close();
        DatabaseConfig.close();
        System.out.println("Server stopped successfully");
    }
}
