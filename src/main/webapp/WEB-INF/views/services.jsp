<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Quản lý Dịch vụ Khám — Clinic Schedule Mini</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f8fafc; margin: 0; padding: 24px; color: #1e293b; }
        .container { max-width: 1040px; margin: 0 auto; }
        .topbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; background: #fff; padding: 14px 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); margin-bottom: 20px; }
        .grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
        label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 4px; }
        input { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 4px; }
        .actions { margin-top: 14px; display: flex; gap: 8px; }
        button, .btn { padding: 8px 14px; border: none; border-radius: 4px; cursor: pointer; font-weight: 600; text-decoration: none; font-size: 14px; }
        .btn-primary { background: #2563eb; color: #fff; }
        .btn-secondary { background: #64748b; color: #fff; }
        .btn-danger { background: #dc2626; color: #fff; }
        .btn-edit { background: #f59e0b; color: #fff; }
        .alert-error { background: #fee2e2; color: #b91c1c; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        .alert-success { background: #dcfce7; color: #15803d; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        table { width: 100%; border-collapse: collapse; background: #fff; }
        th, td { padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; font-size: 14px; }
        th { background: #f1f5f9; }
        .search-bar { display: flex; gap: 8px; margin-bottom: 14px; }
        .search-bar input { max-width: 320px; }
    </style>
</head>
<body>
<div class="container">
    <div class="topbar">
        <div>
            <strong>Clinic Schedule Mini</strong> —
            <span id="welcome-user">Xin chào, ${sessionScope.currentUser.username}</span>
        </div>
        <a id="btn-logout" class="btn btn-secondary" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
    </div>

    <c:if test="${not empty error}">
        <div id="error-msg" class="alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert-success">${success}</div>
    </c:if>

    <div class="panel">
        <h2 style="margin-top:0;font-size:18px;">Thông tin Dịch vụ Khám</h2>
        <form id="service-form" method="post" action="${pageContext.request.contextPath}/services">
            <input type="hidden" name="action" value="save"/>
            <!-- Seeded Bug #3: đặt name="serviceId" trong khi ServiceServlet.doPost() đọc req.getParameter("id") -->
            <input type="hidden" id="service-id" name="serviceId" value=""/>
            <div class="grid">
                <div>
                    <label for="code">Mã dịch vụ</label>
                    <input id="code" name="code" type="text" placeholder="DV-006" required/>
                </div>
                <div>
                    <label for="name">Tên dịch vụ</label>
                    <input id="name" name="name" type="text" placeholder="Đo Điện Tâm Đồ" required/>
                </div>
                <div>
                    <label for="fee">Phí dịch vụ (VNĐ)</label>
                    <input id="fee" name="fee" type="number" step="any" required/>
                </div>
                <div>
                    <label for="quota">Định mức lượt</label>
                    <input id="quota" name="quota" type="number" required/>
                </div>
                <div>
                    <label for="department">Chuyên khoa</label>
                    <input id="department" name="department" type="text" placeholder="Tim mạch" required/>
                </div>
            </div>
            <div class="actions">
                <button id="btn-save" type="submit" class="btn-primary">Lưu dịch vụ</button>
                <button id="btn-reset" type="button" class="btn-secondary" onclick="resetServiceForm()">Làm mới</button>
            </div>
        </form>
    </div>

    <div class="panel">
        <form id="search-form" class="search-bar" method="get" action="${pageContext.request.contextPath}/services">
            <input id="search-input" name="keyword" type="text" value="${keyword}" placeholder="Tìm theo mã, tên dịch vụ hoặc chuyên khoa..."/>
            <button id="btn-search" type="submit" class="btn-primary">Tìm kiếm</button>
        </form>

        <table id="service-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Mã dịch vụ</th>
                <th>Tên dịch vụ</th>
                <th>Phí dịch vụ</th>
                <th>Định mức</th>
                <th>Chuyên khoa</th>
                <th>Thao tác</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${services}">
                <tr data-service-code="${item.code}">
                    <td>${item.id}</td>
                    <td>${item.code}</td>
                    <td>${item.name}</td>
                    <td>${item.fee}</td>
                    <td>${item.quota}</td>
                    <td>${item.department}</td>
                    <td style="display:flex;gap:6px;">
                        <button id="btn-edit-${item.id}" type="button" class="btn-edit"
                                onclick="editService('${item.id}', '${item.code}', '${item.name}', '${item.fee}', '${item.quota}', '${item.department}')">
                            Sửa
                        </button>
                        <form method="post" action="${pageContext.request.contextPath}/services" style="margin:0;">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${item.id}"/>
                            <button id="btn-delete-${item.id}" type="submit" class="btn-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script>
    function editService(id, code, name, fee, quota, department) {
        document.getElementById('service-id').value = id;
        document.getElementById('code').value = code;
        document.getElementById('name').value = name;
        document.getElementById('fee').value = fee;
        document.getElementById('quota').value = quota;
        document.getElementById('department').value = department;
    }

    function resetServiceForm() {
        document.getElementById('service-id').value = '';
        document.getElementById('service-form').reset();
    }
</script>
</body>
</html>
