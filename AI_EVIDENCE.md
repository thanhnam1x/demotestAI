# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm chứng toàn diện hệ thống **Cinema Ticket Mini** so với đặc tả chuẩn `BUSINESS_RULES.md`, đảm bảo phát hiện trung thực mọi sai lệch (Bug) mà không chỉnh sửa code DEV trong `src/main/`.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5 — 15 TC):** `AuthService`, `ShowService`, `TicketPricingService`.
  - **Servlet Test (TestNG + Mockito — 10 TC, 5 `smoke`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`.
  - **UI E2E Test (Selenium POM — 8 TC):** `register.jsp`, `login.jsp`, `shows.jsp` (CRUD & Tìm kiếm).
- **Môi trường:** Java 17, Maven 3.9+, Embedded Tomcat 10.1 (`AppServer`), Chrome / Headless Chrome (`--headless=new`).
- **Chiến lược dữ liệu test:** Reset `DataStore.getInstance().reset()` trước mỗi Unit Test; gắn timestamp cho `username` (`usr_<6 số>`) và mã suất chiếu (`MV-<6 số>`) trong Selenium để chạy lặp nhiều lần không bị trùng dữ liệu.
- **Tiêu chí hoàn thành:** Đạt **33 Test Cases** (≥ 28 yêu cầu), `mvn test -Ptestng -Dgroups=smoke` và workflow GitHub Actions chạy xanh, xuất đủ Surefire Report, Extent Report, Screenshot và báo cáo đầy đủ 3 bug phát hiện được.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:**
  > *"Nạp `BUSINESS_RULES.md` làm ngữ cảnh chuẩn. Hãy áp dụng Phân vùng tương đương và Phân tích giá trị biên để thiết kế tối thiểu 28 Test Case chia rõ 3 phần: JUnit 5 (Service), TestNG + Mockito (Servlet có group smoke), và Selenium POM (Register, Login, CRUD & Search)."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh đủ 33 Test Case bao phủ đầy đủ mã quy tắc `BR-AUTH-01..05`, `BR-SHOW-01..08`, `BR-PRICE-01..04`.
  - Sinh viên đối soát lại định dạng mã suất chiếu (`^[A-Z0-9-]{3,15}$`) và bổ sung case biên `seats = 0`, `ticketPrice = 5_000_001`, mật khẩu 32/33 ký tự và trần `MEMBER10` (`80.000 VNĐ`).

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > *"Sinh 3 lớp JUnit 5 (`AuthServiceTest`, `ShowServiceTest`, `TicketPricingServiceTest`) trong `com.demo.junit` có `@BeforeEach` gọi `DataStore.getInstance().reset()`, `@ParameterizedTest` + `@CsvSource` và `assertThrows` bám sát `BUSINESS_RULES.md`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Tạo 15 phương thức kiểm thử (gồm các bộ `@ParameterizedTest`), phát hiện **Bug #1** tại `TicketPricingService.calculateTotal` khi dùng mã `MEMBER10` trên đơn hàng lớn (`1.700.000 VNĐ`).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > *"Viết bộ test TestNG + Mockito trong `com.demo.testng` kiểm thử `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`, phân nhóm `smoke` (≥ 3 TC) và `regression`, kèm `TestNGExtentListener` xuất Extent Report HTML vào `target/extent-reports/testng-report.html`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Đã tạo 10 TC (5 `smoke`, 5 `regression`), cấu hình `testng.xml` gắn `TestNGExtentListener`.
  - Khi chạy thực tế phát hiện **Bug #2** tại `LoginServlet.doGet()` không redirect sang `/shows` khi đã có `currentUser` trong session.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > *"Xây dựng khung Selenium Page Object Model trong `com.demo.selenium.pages` (`LoginPage`, `RegisterPage`, `ShowsPage`) dùng `WebDriverWait` (không dùng `Thread.sleep`), và viết `AuthSeleniumTest`, `ShowsSeleniumTest` kế thừa `SeleniumTestBase` có chụp screenshot vào `screenshots/` và xuất `target/extent-reports/selenium-report.html`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Dùng dữ liệu động có timestamp (`usr_<6 số>`, `MV-<6 số>`) để đảm bảo chạy lặp nhiều lần không bị lỗi trùng dữ liệu trên `AppServer`.
  - Phát hiện **Bug #3** trên `shows.jsp` khi tìm kiếm `"MV-001"` không lọc được kết quả.

### Giai đoạn 5: Đối soát Bug thực tế, CI/CD & Code Review
- **Cấu hình CI/CD (`.github/workflows/test.yml`):**
  - Chạy cổng kiểm soát `mvn test -Ptestng -Dgroups=smoke` (Pass 100%), chạy tiếp full JUnit/TestNG/Selenium (khởi động nền `AppServer` + `--headless=new`) và upload toàn bộ `target/surefire-reports/`, `target/extent-reports/`, `screenshots/` lên Artifacts (`cinema-test-reports`).
- **AI Code Review:** Tách `SeleniumTestBase` dùng chung cho `AuthSeleniumTest` và `ShowsSeleniumTest` để tránh lặp code khởi tạo `ChromeDriver` & chụp màn hình.
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 — `TicketPricingService.java` (Vi phạm `BR-PRICE-03`):** Với mã `MEMBER10`, code tính `promoDiscount = afterBulk * 0.10` mà quên áp dụng trần tối đa `PROMO_MEMBER_CAP = 80_000`. Ví dụ `afterBulk = 1.700.000` trả về `1.530.000` thay vì `1.620.000` (`TC_JU_14` Fail).
  2. **Bug #2 — `LoginServlet.java` (Vi phạm `BR-AUTH-01`):** Phương thức `doGet()` không kiểm tra `session.getAttribute("currentUser") != null` để `sendRedirect("/shows")` khi người dùng đã đăng nhập (`TC_NG_02` Fail).
  3. **Bug #3 — `shows.jsp` (Vi phạm `BR-SHOW-08`):** Thẻ `<input id="search-input" name="q">` đặt sai tên tham số là `q`, trong khi `ShowServlet.doGet()` đọc `req.getParameter("keyword")`, dẫn đến chức năng tìm kiếm trên giao diện không lọc dữ liệu (`TC_SE_08` Fail).
