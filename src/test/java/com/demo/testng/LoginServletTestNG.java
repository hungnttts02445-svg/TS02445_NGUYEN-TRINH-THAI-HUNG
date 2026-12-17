package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho LoginServlet (BR-AUTH-04).
 */
public class LoginServletTestNG extends BaseServletTestNG {

    private LoginServlet loginServlet;

    private LoginServlet servlet() {
        if (loginServlet == null) {
            loginServlet = new LoginServlet(new AuthService(DataStore.getInstance()));
        }
        return loginServlet;
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_01 - GET /login khi chưa đăng nhập forward tới login.jsp")
    public void doGetWithoutSessionForwardsLoginPage() throws Exception {
        notLoggedIn();

        servlet().doGet(request, response);

        verify(dispatcher).forward(request, response);
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_02 - GET /login khi đã đăng nhập chuyển hướng /services")
    public void doGetWithSessionRedirectsToServices() throws Exception {
        loggedInAsAdmin();

        servlet().doGet(request, response);

        verify(response).sendRedirect("/services");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_03 - GET /login?registered=true hiển thị thông báo đăng ký thành công")
    public void doGetWithRegisteredFlagSetsSuccessMessage() throws Exception {
        notLoggedIn();
        stubParameter("registered", "true");

        servlet().doGet(request, response);

        verify(request).setAttribute(eq("success"), contains("Đăng ký tài khoản thành công"));
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_04 - POST /login thành công lưu currentUser vào session và chuyển hướng /services")
    public void doPostSuccessCreatesSessionAndRedirects() throws Exception {
        notLoggedInButCanCreateSession();
        stubLoginForm("admin", "Admin123");

        servlet().doPost(request, response);

        User admin = DataStore.getInstance().findUserByUsername("admin");
        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/services");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_05 - POST /login sai mật khẩu gán error và forward login.jsp")
    public void doPostWrongPasswordSetsError() throws Exception {
        stubLoginForm("admin", "SaiMatKhau1");

        servlet().doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
        verify(session, never()).setAttribute(eq("currentUser"), any());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_06 - POST /login tài khoản bị khóa gán error 'Tài khoản đã bị khóa'")
    public void doPostLockedAccountSetsError() throws Exception {
        stubLoginForm("locked", "Locked123");

        servlet().doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
