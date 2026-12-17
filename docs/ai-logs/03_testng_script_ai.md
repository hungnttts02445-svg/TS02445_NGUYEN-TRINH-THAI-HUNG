# Nhật ký AI: Sinh TestNG + Mockito cho Servlet

## 1. Ngữ cảnh & Mục tiêu

- Viết test TestNG cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet` (tối thiểu 8 TC, thực tế 20 TC ID).
- Mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` bằng Mockito.
- Chia group: `smoke` (9 TC) chạy CI nhanh, `regression` (11 TC) gồm case bug #2.
- Case BR-SVC-01: POST `/services` khi chưa đăng nhập phải bị chặn → phải giữ expected theo đặc tả dù code đang sai.

## 2. Prompt đã gửi cho AI

> "Sinh TestNG test dùng Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` cho 4 servlet trong package `com.demo.servlet`. Tạo `BaseServletTestNG` có helper `loggedInAs(User)`, `notLoggedIn()`, `stubLoginForm()`, `stubRegisterForm()`. Mỗi test reset `DataStore`. Chia group `smoke`/`regression`, tối thiểu 3 case smoke. Thêm case: `ServiceServlet.doPost` với `action=delete&id=1` nhưng **không có session** phải `sendRedirect("/login")` và không được xóa dữ liệu."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```java
public class BaseServletTestNG {
    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected HttpSession session;

    @BeforeMethod
    public void setUp() {
        DataStore.getInstance().reset();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(null);
    }
}

@Test(groups = "regression")
public void doPostWithoutLoginMustBeRejected() {
    when(request.getParameter("action")).thenReturn("delete");
    when(request.getParameter("id")).thenReturn("1");

    new ServiceServlet().doPost(request, response);

    verify(response).sendRedirect("/login");
    assertNull(DataStore.getInstance().findServiceById(1));
}
```

## 4. Chỉnh sửa của sinh viên & lý do

- **Thiếu stub `getContextPath()`**: AI gọi `sendRedirect(request.getContextPath() + "/login")` → mock trả `null` → URL thành `"null/login"`. Thêm `when(request.getContextPath()).thenReturn("")` trong `setUp()`.
- **Dùng chung `DataStore` giữa các method**: test xóa `DV-001` làm test sau thiếu dữ liệu. Thêm `DataStore.getInstance().reset()` vào `@BeforeMethod`.
- **AI verify quá chặt**: `verify(response, times(1)).setCharacterEncoding("UTF-8")` làm fail khi servlet gọi nhiều lần. Đổi sang `verify(response).setCharacterEncoding("UTF-8")` hoặc bỏ verify không cần thiết.
- **Case bug #2**: AI đề xuất "sửa assertion cho khớp code" (không redirect, dữ liệu bị xóa). **Không đồng ý** — đặc tả BR-SVC-01 yêu cầu chặn; giữ nguyên expected, test Fail đúng bug.
- **Bổ sung case AI thiếu**: `GET /login?registered=true` (success message), `LogoutServlet` không có session, `ServiceServlet.doPost` fee không phải số.
- **Chia group**: đánh `smoke` cho 9 case luồng chính (login GET/POST, register GET/POST, logout có session, services GET chưa/đã login, create) để CI chạy nhanh.

**Kết quả chạy thật:**

```text
mvn test -Ptestng
Tests run: 20, Failures: 1, Errors: 0, Skipped: 0
Fail: ServiceServletTestNG.doPostWithoutLoginMustBeRejected -> Bug #2

mvn test -Ptestng -Dgroups=smoke
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
```
