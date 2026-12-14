# Danh sách Test Case — Cinema Ticket Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **15** | `AuthService`, `ShowService`, `TicketPricingService` (phát hiện Bug #1) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **10** (5 `smoke`) | 4 Servlet + Mockito + Extent Report (phát hiện Bug #2) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **8** | Register (2), Login (2), Shows CRUD & Search (4) + Screenshot (phát hiện Bug #3) |
| **Tổng cộng** | **≥ 28** | **33** | **30 Pass / 3 Fail (đúng 3 Seeded Bugs theo `BUSINESS_RULES.md`)** |

---

## 2. JUnit 5 Test Cases (`AuthService`, `ShowService`, `TicketPricingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | `username="  ADMIN ", password="Admin123"` | Trả về `User` (`admin`, `role="ADMIN"`, `active=true`) | Trả về đúng `User` `admin` | Pass |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu hoặc rỗng | `("admin","WrongPass1")`, `("","Admin123")`, `("admin",null)` | Trả về `null` | Trả về `null` | Pass |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException` | Pass |
| TC_JU_04 | Đăng ký tài khoản mới thành công | `new_user1`, `new_user1@cinema.vn`, `Pass123` | Tạo `User` mới (`id > 0`, `role="USER"`, `active=true`) | Tạo thành công | Pass |
| TC_JU_05 | Giá trị biên mật khẩu (`isValidPassword`) | `@CsvSource`: 5 ký tự, 6 ký tự, thiếu chữ, thiếu số, có khoảng trắng, 32/33 ký tự | Trả về `true`/`false` đúng quy tắc `BR-AUTH-03` | Khớp 7/7 bộ dữ liệu biên | Pass |
| TC_JU_06 | Đăng ký thất bại khi vi phạm đầu vào | Username < 3, trùng `admin`, email sai, confirmPassword lệch | Ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` | Pass |
| TC_JU_07 | Tạo suất chiếu mới thành công (biên `seats = 0`) | `code="  mv-099 "`, `price=120000`, `seats=0` | Chuẩn hóa `MV-099`, lưu thành công với `seats = 0` | Lưu thành công `MV-099` | Pass |
| TC_JU_08 | Tạo suất chiếu thất bại khi trùng/sai mã | `code="mv-001"` (trùng), `code="AB"` (< 3 ký tự) | Ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` | Pass |
| TC_JU_09 | Giá trị biên giá vé & số ghế trống | `@CsvSource`: `price` (`0`, `-1000`, `5000001`), `seats` (`-1`, `501`) | Ném `IllegalArgumentException` | Khớp 5/5 bộ dữ liệu biên | Pass |
| TC_JU_10 | Cập nhật suất chiếu & báo lỗi ID không tồn tại | `update(1, ...)` giữ nguyên mã; `update(9999, ...)` | Cập nhật thành công ID 1; ném `IllegalArgumentException` với ID 9999 | Đúng như mong đợi | Pass |
| TC_JU_11 | Xóa suất chiếu & tìm kiếm không phân biệt hoa thường | `delete(1)`, `search("   ")`, `search("mv-002")` | Xóa thành công, `search("mv-002")` trả 1 dòng `MV-002` | Đúng như mong đợi | Pass |
| TC_JU_12 | Giảm giá số lượng (Bulk Discount) | `@CsvSource`: 3 vé (0%), 4 vé (10%), 8 vé (15%) | `300000`, `360000`, `680000` | Khớp 3/3 bậc số lượng | Pass |
| TC_JU_13 | Mã `POPCORN20` dưới ngưỡng, trong ngưỡng & chạm trần | `3x100k`, `6x100k`, `10x200k` | `300000`, `432000`, `1550000` (trần 150k) | Khớp toàn bộ | Pass |
| TC_JU_14 | Mã `MEMBER10` chạm trần tối đa 80.000 (`BR-PRICE-03`) | `price=200000`, `qty=10`, `promo="MEMBER10"` (`afterBulk=1700000`) | Giảm tối đa `80000` → **`1620000`** | Trả về **`1530000`** (quên áp trần `PROMO_MEMBER_CAP` — **Bug #1**) | **Fail** |
| TC_JU_15 | Đầu vào tính giá không hợp lệ / mã KM sai | `price=0`, `qty=0`, `promo="INVALID_CODE"` | Ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :---: | :--- | :--- | :--- | :--- | :---: |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward về `/WEB-INF/views/login.jsp` | Forward đúng `login.jsp` | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập (`BR-AUTH-01`) | `session.getAttribute("currentUser") != null` | Redirect sang `/shows` | Không redirect, vẫn forward về `login.jsp` (**Bug #2**) | **Fail** |
| TC_NG_03 | `smoke` | `LoginServlet.doPost` đăng nhập thành công | `authService.login(...)` trả `User` | Lưu `currentUser` vào session & redirect `/shows` | Lưu session & redirect `/shows` | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai thông tin | `authService.login(...)` trả `null` | Set `error` & forward `login.jsp` | Set `error` & forward `login.jsp` | Pass |
| TC_NG_05 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `authService.login(...)` ném `IllegalStateException` | Set `error="Tài khoản đã bị khóa"` & forward `login.jsp` | Đúng như mong đợi | Pass |
| TC_NG_06 | `smoke` | `RegisterServlet.doPost` đăng ký thành công | `authService.register(...)` thành công | Set `success` & forward `login.jsp` | Set `success` & forward `login.jsp` | Pass |
| TC_NG_07 | `regression` | `RegisterServlet.doPost` dữ liệu sai | `authService.register(...)` ném `IllegalArgumentException` | Giữ `username`/`email`, set `error`, forward `register.jsp` | Đúng như mong đợi | Pass |
| TC_NG_08 | `smoke` | `LogoutServlet.doGet` đăng xuất | `session != null` | Gọi `session.invalidate()` & redirect `/login` | Gọi `invalidate()` & redirect `/login` | Pass |
| TC_NG_09 | `smoke` | `ShowServlet.doGet` khi chưa đăng nhập (`BR-SHOW-01`) | `session == null` | Redirect `/login`, không gọi `showService.findAll()` | Redirect `/login`, không gọi service | Pass |
| TC_NG_10 | `regression` | `ShowServlet.doPost` thêm suất chiếu mới | Đã đăng nhập, `id=""`, tham số hợp lệ | Gọi `showService.create(...)`, set `success`, forward `shows.jsp` | Đúng như mong đợi | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `shows.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_SE_01 | Đăng ký tài khoản mới thành công | Mở `/register` → nhập `usr_<timestamp>`, email, `Pass123` → bấm `#btn-register` | Chuyển `login.jsp`, hiển thị `#success-msg` | Hiển thị `"Đăng ký thành công! Vui lòng đăng nhập."` | Pass |
| TC_SE_02 | Đăng ký thất bại khi mật khẩu không khớp | Mở `/register` → nhập `Pass123` & `Wrong123` → bấm `#btn-register` | Hiển thị `#error-msg` và giữ lại `username`, `email` | Hiển thị đúng lỗi và giữ nguyên input | Pass |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` → nhập `admin` / `Admin123` → bấm `#btn-login` | Chuyển `/shows`, hiển thị `#welcome-user` chứa `admin` | Chuyển `/shows`, hiển thị `Xin chào, admin` | Pass |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | Mở `/login` → nhập `locked` / `Locked123` → bấm `#btn-login` | Hiển thị `#error-msg` = `"Tài khoản đã bị khóa"` | Hiển thị đúng thông báo khóa | Pass |
| TC_SE_05 | Thêm suất chiếu mới với mã động | Đăng nhập → điền form `MV-<timestamp>` → bấm `#btn-save` | Hiển thị `#success-msg` và có dòng `tr[data-show-code]` mới | Thêm thành công, hiển thị trên bảng | Pass |
| TC_SE_06 | Sửa suất chiếu vừa tạo (`BR-SHOW-07`) | Bấm nút Sửa trên dòng vừa tạo → đổi tên phim `"After Update"` → bấm `#btn-save` | Cập nhật đúng bản ghi, hiển thị `#success-msg` | Cập nhật thành công | Pass |
| TC_SE_07 | Xóa suất chiếu vừa tạo | Bấm nút Xóa trên dòng vừa tạo | Hiển thị `#success-msg`, dòng biến mất khỏi bảng | Xóa thành công | Pass |
| TC_SE_08 | Tìm kiếm suất chiếu `MV-001` (`BR-SHOW-08`) | Gõ `MV-001` vào `#search-input` → bấm `#btn-search` | Bảng chỉ hiển thị **1 dòng** `MV-001` | Bảng trả về toàn bộ danh sách (do `shows.jsp` đặt `name="q"` thay vì `name="keyword"` — **Bug #3**) | **Fail** |
