package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

/**
 * TestNG + Mockito cho RegisterServlet (BR-AUTH-04).
 */
public class RegisterServletTestNG extends BaseServletTestNG {

    private RegisterServlet servlet() {
        return new RegisterServlet(new AuthService(DataStore.getInstance()));
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_07 - GET /register forward tới register.jsp")
    public void doGetForwardsRegisterPage() throws Exception {
        servlet().doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_08 - POST /register hợp lệ lưu tài khoản và chuyển hướng /login?registered=true")
    public void doPostSuccessRedirectsToLogin() throws Exception {
        stubRegisterForm("newmember", "newmember@clinic.vn", "New123", "New123");

        servlet().doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
        verify(dispatcher, never()).forward(request, response);
        assertEquals(DataStore.getInstance().findUserByUsername("newmember").getRole(), "USER");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_09 - POST /register trùng username gán error và forward register.jsp")
    public void doPostDuplicateUsernameSetsError() throws Exception {
        stubRegisterForm("admin", "other@clinic.vn", "New123", "New123");

        servlet().doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("Tên đăng nhập đã tồn tại"));
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_10 - POST /register xác nhận mật khẩu sai gán error và forward register.jsp")
    public void doPostPasswordMismatchSetsError() throws Exception {
        stubRegisterForm("newmember", "newmember@clinic.vn", "New123", "New124");

        servlet().doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("Xác nhận mật khẩu không khớp"));
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
