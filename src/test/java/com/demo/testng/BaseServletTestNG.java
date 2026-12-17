package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Lớp cơ sở mock toàn bộ HttpServletRequest / HttpServletResponse / HttpSession / RequestDispatcher.
 * Mỗi test method được reset DataStore + mock mới để đảm bảo tính độc lập.
 */
public abstract class BaseServletTestNG {

    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUpServletEnvironment() throws Exception {
        DataStore.getInstance().reset();

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    /** Giả lập người dùng đã đăng nhập (session tồn tại + currentUser). */
    protected void loggedInAs(User user) {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);
    }

    /** Giả lập người dùng đã đăng nhập bằng tài khoản mặc định admin. */
    protected void loggedInAsAdmin() {
        loggedInAs(DataStore.getInstance().findUserByUsername("admin"));
    }

    /** Giả lập chưa đăng nhập (không có session). */
    protected void notLoggedIn() {
        when(request.getSession(false)).thenReturn(null);
    }

    /** Giả lập chưa đăng nhập nhưng servlet có thể tạo session mới khi đăng nhập thành công. */
    protected void notLoggedInButCanCreateSession() {
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
    }

    protected void stubParameter(String name, String value) {
        when(request.getParameter(name)).thenReturn(value);
    }

    protected void stubLoginForm(String username, String password) {
        stubParameter("username", username);
        stubParameter("password", password);
    }

    protected void stubRegisterForm(String username, String email, String password, String confirmPassword) {
        stubParameter("username", username);
        stubParameter("email", email);
        stubParameter("password", password);
        stubParameter("confirmPassword", confirmPassword);
    }
}
