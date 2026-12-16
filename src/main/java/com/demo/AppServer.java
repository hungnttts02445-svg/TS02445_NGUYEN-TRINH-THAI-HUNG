package com.demo;

import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import com.demo.servlet.ServiceServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class AppServer {
    public static Tomcat createAndStart(int port) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(new File("target/tomcat." + port).getAbsolutePath());
        tomcat.getConnector();

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Context ctx = tomcat.addWebapp("", webappDir);

        Tomcat.addServlet(ctx, "LoginServlet", new LoginServlet());
        ctx.addServletMappingDecoded("/login", "LoginServlet");

        Tomcat.addServlet(ctx, "RegisterServlet", new RegisterServlet());
        ctx.addServletMappingDecoded("/register", "RegisterServlet");

        Tomcat.addServlet(ctx, "LogoutServlet", new LogoutServlet());
        ctx.addServletMappingDecoded("/logout", "LogoutServlet");

        Tomcat.addServlet(ctx, "ServiceServlet", new ServiceServlet());
        ctx.addServletMappingDecoded("/services", "ServiceServlet");

        tomcat.start();
        return tomcat;
    }

    public static void main(String[] args) throws LifecycleException {
        int port = Integer.parseInt(System.getProperty("port", System.getenv().getOrDefault("PORT", "8080")));
        Tomcat tomcat = createAndStart(port);
        System.out.println("Clinic Schedule Mini started at http://localhost:" + port + "/login");
        tomcat.getServer().await();
    }
}
