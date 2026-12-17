package com.demo.selenium.base;

import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import com.demo.servlet.ServiceServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URI;

/**
 * Tự khởi động AppServer (Embedded Tomcat) trên cùng JVM nếu cổng kiểm thử chưa có server.
 * Nhờ vậy bộ Selenium có thể chạy độc lập bằng "mvn test -Pselenium" mà không cần bật tay.
 *
 * Lưu ý: lớp này cấu hình lại Tomcat (giống AppServer) nhưng set parent classloader cho webapp
 * để JSP (Jasper) nhìn thấy được các thư viện nằm trên classpath của Maven Surefire.
 */
public final class AppServerBootstrap {

    private static final Object LOCK = new Object();
    private static boolean started = false;
    private static Tomcat tomcat;

    private AppServerBootstrap() {
    }

    public static void ensureStarted() {
        synchronized (LOCK) {
            if (started) {
                return;
            }
            if (isServerUp()) {
                started = true;
                return;
            }
            try {
                tomcat = startTomcat(TestConfig.port());
                Runtime.getRuntime().addShutdownHook(new Thread(AppServerBootstrap::stopQuietly,
                        "clinic-appserver-shutdown"));
                if (!waitUntilUp(30_000)) {
                    throw new IllegalStateException("AppServer không phản hồi tại " + TestConfig.baseUrl());
                }
                started = true;
            } catch (Exception e) {
                throw new IllegalStateException("Không thể khởi động AppServer cho Selenium: " + e.getMessage(), e);
            }
        }
    }

    private static Tomcat startTomcat(int port) throws Exception {
        Tomcat server = new Tomcat();
        server.setPort(port);
        server.setBaseDir(new File("target/tomcat." + port).getAbsolutePath());
        server.getConnector();

        Context context = server.addWebapp("", new File("src/main/webapp").getAbsolutePath());
        context.setParentClassLoader(AppServerBootstrap.class.getClassLoader());

        Tomcat.addServlet(context, "LoginServlet", new LoginServlet());
        context.addServletMappingDecoded("/login", "LoginServlet");

        Tomcat.addServlet(context, "RegisterServlet", new RegisterServlet());
        context.addServletMappingDecoded("/register", "RegisterServlet");

        Tomcat.addServlet(context, "LogoutServlet", new LogoutServlet());
        context.addServletMappingDecoded("/logout", "LogoutServlet");

        Tomcat.addServlet(context, "ServiceServlet", new ServiceServlet());
        context.addServletMappingDecoded("/services", "ServiceServlet");

        server.start();
        return server;
    }

    private static boolean isServerUp() {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(TestConfig.baseUrl() + "/login")
                    .toURL().openConnection();
            connection.setConnectTimeout(1_500);
            connection.setReadTimeout(3_000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("GET");
            int status = connection.getResponseCode();
            connection.disconnect();
            return status >= 200 && status < 400;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean waitUntilUp(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            if (isServerUp()) {
                return true;
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private static void stopQuietly() {
        if (tomcat == null) {
            return;
        }
        try {
            tomcat.stop();
            tomcat.destroy();
        } catch (Exception ignored) {
            // JVM đang tắt
        }
    }
}
