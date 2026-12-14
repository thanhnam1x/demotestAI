package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cho AuthService (JUnit 5) — bám sát BR-AUTH-01 đến BR-AUTH-04.
 */
public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản hợp lệ (admin / Admin123)")
    void testLoginSuccess() {
        User user = authService.login("  ADMIN ", "Admin123");
        assertNotNull(user, "Phải trả về đối tượng User khi đăng nhập đúng");
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu hoặc rỗng")
    void testLoginInvalidCredentials() {
        assertNull(authService.login("admin", "WrongPass1"));
        assertNull(authService.login("", "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccountThrowsException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04: Đăng ký tài khoản mới thành công với dữ liệu hợp lệ")
    void testRegisterSuccess() {
        User created = authService.register("new_user1", "new_user1@cinema.vn", "Pass123", "Pass123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user1", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @DisplayName("TC_JU_05: Kiểm tra giá trị biên cho mật khẩu hợp lệ / không hợp lệ")
    @CsvSource({
            "'ab123', false",
            "'ab1234', true",
            "'123456', false",
            "'abcdef', false",
            "'abc 123', false",
            "'a1234567890123456789012345678901', true",
            "'a12345678901234567890123456789012', false"
    })
    void testIsValidPasswordBoundaries(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_06: Đăng ký thất bại khi trùng username, sai email hoặc mật khẩu xác nhận không khớp")
    void testRegisterInvalidCases() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ab", "a@b.com", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("admin", "unique@cinema.vn", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_u", "invalid-email", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_u", "valid_u@cinema.vn", "Pass123", "Other123"));
    }
}
