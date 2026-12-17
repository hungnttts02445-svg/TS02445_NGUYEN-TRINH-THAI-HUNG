package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho LogoutServlet (BR-AUTH-04 mục 5).
 */
public class LogoutServletTestNG extends BaseServletTestNG {

    @Test(groups = {"smoke"},
            description = "TC_NG_11 - GET /logout có session gọi invalidate và chuyển hướng /login")
    public void logoutInvalidatesSession() throws Exception {
        loggedInAsAdmin();

        new LogoutServlet().doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_12 - GET /logout không có session vẫn chuyển hướng /login")
    public void logoutWithoutSessionStillRedirects() throws Exception {
        notLoggedIn();

        new LogoutServlet().doGet(request, response);

        verify(session, never()).invalidate();
        verify(response).sendRedirect("/login");
    }
}
