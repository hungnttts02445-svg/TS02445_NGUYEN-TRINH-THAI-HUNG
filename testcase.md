# Danh sách Test Case — Clinic Schedule Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | ... | Service & Phân vùng/Giá trị biên |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | ... | Servlet + Mockito |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | ... | E2E UI + Screenshot |
| **Tổng cộng** | **≥ 28** | **...** | |

---

## 2. JUnit 5 Test Cases (`AuthService`, `ClinicService`, `BillingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | `username="admin", password="Admin123"` | Trả về đối tượng `User` có `role="ADMIN"` | ... | ... |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward về `/WEB-INF/views/login.jsp` | ... | ... |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `services.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công trên trình duyệt | Nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/services`, hiển thị `#welcome-user` | ... | ... |
