package com.demo.testng;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/**
 * TestNG + Mockito cho ServiceServlet (BR-SVC-01 & BR-SVC-07).
 * Lưu ý: TC_NG_18 là test phát hiện Bug #2 (doPost thiếu kiểm tra đăng nhập).
 */
public class ServiceServletTestNG extends BaseServletTestNG {

    private ServiceServlet servlet() {
        return new ServiceServlet(new ClinicService(DataStore.getInstance()));
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_13 - GET /services khi chưa đăng nhập chuyển hướng /login")
    public void doGetWithoutLoginRedirects() throws Exception {
        notLoggedIn();

        servlet().doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_14 - GET /services khi đã đăng nhập nạp danh sách và forward services.jsp")
    public void doGetAuthenticatedLoadsAllServices() throws Exception {
        loggedInAsAdmin();

        servlet().doGet(request, response);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<MedicalService>> captor = ArgumentCaptor.forClass(List.class);
        verify(request).setAttribute(eq("services"), captor.capture());
        assertEquals(captor.getValue().size(), 5);
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_15 - GET /services?keyword=DV-001 lọc đúng 1 kết quả")
    public void doGetWithKeywordFiltersServices() throws Exception {
        loggedInAsAdmin();
        stubParameter("keyword", "DV-001");

        servlet().doGet(request, response);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<MedicalService>> captor = ArgumentCaptor.forClass(List.class);
        verify(request).setAttribute(eq("services"), captor.capture());
        assertEquals(captor.getValue().size(), 1);
        assertEquals(captor.getValue().get(0).getCode(), "DV-001");
        verify(request).setAttribute("keyword", "DV-001");
    }

    @Test(groups = {"smoke"},
            description = "TC_NG_16 - POST /services action=save tạo mới dịch vụ khi đã đăng nhập")
    public void doPostCreateServiceSuccess() throws Exception {
        loggedInAsAdmin();
        stubParameter("action", "save");
        stubParameter("id", "");
        stubParameter("code", "DV-200");
        stubParameter("name", "Dịch vụ TestNG");
        stubParameter("fee", "150000");
        stubParameter("quota", "20");
        stubParameter("department", "Nội khoa");

        servlet().doPost(request, response);

        verify(request).setAttribute("success", "Thêm dịch vụ mới thành công");
        assertEquals(DataStore.getInstance().findAllServices().size(), 6);
        assertNotNull(DataStore.getInstance().findServiceByCode("DV-200"));
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_17 - POST /services action=save với phí không phải số gán error")
    public void doPostInvalidNumberSetsError() throws Exception {
        loggedInAsAdmin();
        stubParameter("action", "save");
        stubParameter("code", "DV-201");
        stubParameter("name", "Dịch vụ lỗi");
        stubParameter("fee", "abc");
        stubParameter("quota", "10");
        stubParameter("department", "Nội khoa");

        servlet().doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("phải là số hợp lệ"));
        assertEquals(DataStore.getInstance().findAllServices().size(), 5);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_18 - POST /services action=delete xóa thành công khi đã đăng nhập")
    public void doPostDeleteServiceSuccess() throws Exception {
        loggedInAsAdmin();
        stubParameter("action", "delete");
        stubParameter("id", "1");

        servlet().doPost(request, response);

        verify(request).setAttribute("success", "Đã xóa dịch vụ thành công");
        assertNull(DataStore.getInstance().findServiceById(1));
        assertEquals(DataStore.getInstance().findAllServices().size(), 4);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_19 - POST /services action=save với id cập nhật đúng bản ghi")
    public void doPostUpdateServiceSuccess() throws Exception {
        loggedInAsAdmin();
        stubParameter("action", "save");
        stubParameter("id", "1");
        stubParameter("code", "DV-001");
        stubParameter("name", "Khám Nội Tổng Quát (cập nhật)");
        stubParameter("fee", "300000");
        stubParameter("quota", "35");
        stubParameter("department", "Nội khoa");

        servlet().doPost(request, response);

        verify(request).setAttribute("success", "Cập nhật dịch vụ thành công");
        assertEquals(DataStore.getInstance().findServiceById(1).getName(), "Khám Nội Tổng Quát (cập nhật)");
        assertEquals(DataStore.getInstance().findAllServices().size(), 5);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_20 - POST /services khi chưa đăng nhập phải bị chặn (BR-SVC-01) - phát hiện Bug #2")
    public void doPostWithoutLoginMustBeRejected() throws Exception {
        notLoggedIn();
        stubParameter("action", "delete");
        stubParameter("id", "1");

        servlet().doPost(request, response);

        // Đặc tả: chuyển hướng /login và KHÔNG được xóa dữ liệu
        verify(response).sendRedirect("/login");
        assertNotNull(DataStore.getInstance().findServiceById(1));
    }
}
