package com.vetclinic;

import com.vetclinic.config.DBConnection;
import com.vetclinic.web.DashboardServlet;
import com.vetclinic.web.OwnerServlet;
import com.vetclinic.web.PetServlet;
import com.vetclinic.web.TreatmentServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Embedded Apache Tomcat 9 launcher for the javax.servlet Veterinary Clinic Web App.
 * Serves at http://localhost:8080 (override port via PORT env var or first argument).
 */
public class WebMain {

    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);

        File docBase = new File("webapp");
        if (!docBase.exists()) {
            docBase.mkdirs();
        }
        File tempDir = new File("bin/tomcat-tmp");
        tempDir.mkdirs();

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(tempDir.getAbsolutePath());
        tomcat.setPort(port);
        // Required in Tomcat 9 embedded so the HTTP/1.1 connector initializes
        tomcat.getConnector();

        Context ctx = tomcat.addContext("", docBase.getAbsolutePath());

        // Static CSS servlet (avoids prefix-mapping quirks)
        Tomcat.addServlet(ctx, "cssServlet", new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                Path cssPath = Path.of("webapp", "assets", "style.css");
                if (!Files.exists(cssPath)) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                resp.setContentType("text/css; charset=UTF-8");
                resp.getOutputStream().write(Files.readAllBytes(cssPath));
            }
        });
        ctx.addServletMappingDecoded("/assets/style.css", "cssServlet");

        // Core javax.servlet controllers
        Tomcat.addServlet(ctx, "dashboardServlet", new DashboardServlet());
        ctx.addServletMappingDecoded("/", "dashboardServlet");
        ctx.addServletMappingDecoded("/dashboard", "dashboardServlet");

        Tomcat.addServlet(ctx, "ownerServlet", new OwnerServlet());
        ctx.addServletMappingDecoded("/owners", "ownerServlet");

        Tomcat.addServlet(ctx, "petServlet", new PetServlet());
        ctx.addServletMappingDecoded("/pets", "petServlet");

        Tomcat.addServlet(ctx, "treatmentServlet", new TreatmentServlet());
        ctx.addServletMappingDecoded("/treatments", "treatmentServlet");

        System.out.println("===================================================");
        System.out.println(" Veterinary Clinic Management System (javax Web)");
        System.out.println(" Server : Apache Tomcat 9 (javax.servlet 4.0)");
        System.out.println(" URL    : http://localhost:" + port);
        System.out.println(" MySQL  : " + (DBConnection.testConnection() ? "CONNECTED" : "DISCONNECTED"));
        System.out.println(" Press Ctrl+C to stop the server.");
        System.out.println("===================================================");

        tomcat.start();
        tomcat.getServer().await();
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0) {
            try {
                return Integer.parseInt(args[0].trim());
            } catch (NumberFormatException ignored) {
            }
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                return Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 8080;
    }
}
