# Thư mục minh chứng sử dụng AI (Y6)

Thư mục này lưu nhật ký quá trình làm việc với AI cho bài Assignment SOF309 — Clinic Schedule Mini.
Mỗi file tương ứng một giai đoạn, ghi lại **bối cảnh → prompt gốc → kết quả AI sinh ra → phần sinh viên chỉnh sửa và lý do**.

| File | Giai đoạn |
| :--- | :--- |
| `01_test_design_ai.md` | Dùng Gen AI + RAG (`BUSINESS_RULES.md`) để sinh Test Plan & 96 Test Case |
| `02_junit_script_ai.md` | Sinh JUnit 5 cho `AuthService`, `ClinicService`, `BillingService` |
| `03_testng_script_ai.md` | Sinh TestNG + Mockito cho 4 servlet, chia group `smoke`/`regression` |
| `04_selenium_pom_ai.md` | Sinh Page Object Model + 9 test Selenium, Extent Report, screenshot |
| `05_debug_and_ci_ai.md` | Phân tích stack trace (Tomcat/JSP/Selenium) và sinh GitHub Actions workflow |
| `06_code_review_ai.md` | AI review code test, sinh viên tiếp thu / bác bỏ từng góp ý |

---

## Mẫu ghi chép chung

```markdown
# Nhật ký AI: [Tên nội dung]

## 1. Ngữ cảnh & Mục tiêu
- Cần làm gì, áp dụng cho chức năng nào.

## 2. Prompt đã gửi cho AI
> "Nội dung prompt..."

## 3. Kết quả AI sinh ra (Raw Output)
[Dán kết quả gốc của AI]

## 4. Chỉnh sửa của sinh viên & lý do
- Điểm AI làm sai/thiếu: ...
- Code/tài liệu hoàn thiện sau khi sửa: ...
```

## Công cụ AI đã sử dụng

- ChatGPT (GPT-4o/5) — thiết kế test case, giải thích stack trace.
- Claude — sinh code test, review code.
- GitHub Copilot Chat trong VS Code — gợi ý nhanh khi viết Page Object.

> Mọi nội dung AI sinh ra đều được sinh viên đọc lại, chạy thực tế và chỉnh sửa trước khi đưa vào bài nộp.
