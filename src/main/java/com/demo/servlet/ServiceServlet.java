package com.demo.servlet;

import com.demo.model.MedicalService;
import com.demo.service.ClinicService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class ServiceServlet extends HttpServlet {
    private final ClinicService clinicService;

    public ServiceServlet() {
        this(new ClinicService());
    }

    public ServiceServlet(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<MedicalService> services = (keyword == null || keyword.trim().isEmpty())
                ? clinicService.findAll()
                : clinicService.search(keyword);
        req.setAttribute("services", services);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/services.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Seeded Bug #2: Thiếu kiểm tra isAuthenticated(req) trong doPost()
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                clinicService.delete(id);
                req.setAttribute("success", "Đã xóa dịch vụ thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String name = req.getParameter("name");
                String department = req.getParameter("department");

                double fee;
                int quota;
                try {
                    fee = Double.parseDouble(req.getParameter("fee"));
                    quota = Integer.parseInt(req.getParameter("quota"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Phí dịch vụ và định mức lượt phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    clinicService.create(code, name, fee, quota, department);
                    req.setAttribute("success", "Thêm dịch vụ mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    clinicService.update(id, code, name, fee, quota, department);
                    req.setAttribute("success", "Cập nhật dịch vụ thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("services", clinicService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/services.jsp").forward(req, resp);
    }
}
