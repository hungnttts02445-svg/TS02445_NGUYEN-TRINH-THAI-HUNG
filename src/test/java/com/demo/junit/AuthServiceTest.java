package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service cho module Xác thực (BR-AUTH-01 -> BR-AUTH-03).
 * Mọi test đều reset DataStore để dữ liệu CSV luôn ở trạng thái gốc.
 */
@DisplayName("AuthService - Unit Test")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService(DataStore.getInstance());
    }

    @Nested
    @DisplayName("BR-AUTH-01: Đăng nhập")
    class Login {

        @Test
        @DisplayName("TC_JU_01 - Đăng nhập thành công với admin/Admin123 trả về role ADMIN")
        void loginSuccessAsAdmin() {
            User user = authService.login("admin", "Admin123");

            assertNotNull(user);
            assertEquals("admin", user.getUsername());
            assertEquals("ADMIN", user.getRole());
            assertTrue(user.isActive());
        }

        @Test
        @DisplayName("TC_JU_02 - Đăng nhập thành công với staff/Staff123 trả về role USER")
        void loginSuccessAsStaff() {
            User user = authService.login("staff", "Staff123");

            assertNotNull(user);
            assertEquals("USER", user.getRole());
        }

        @Test
        @DisplayName("TC_JU_03 - Username được trim trước khi tìm kiếm")
        void loginTrimsUsername() {
            assertNotNull(authService.login("  admin  ", "Admin123"));
        }

        @Test
        @DisplayName("TC_JU_04 - Sai mật khẩu trả về null")
        void loginWrongPasswordReturnsNull() {
            assertNull(authService.login("admin", "admin123"));
        }

        @Test
        @DisplayName("TC_JU_05 - Không tồn tại username trả về null")
        void loginUnknownUserReturnsNull() {
            assertNull(authService.login("ghost", "Admin123"));
        }

        @ParameterizedTest(name = "TC_JU_06 - username=[{0}], password=[{1}] -> null")
        @CsvSource(value = {
                "'', Admin123",
                "'   ', Admin123",
                "admin, ''",
                "admin, '   '"
        })
        @DisplayName("TC_JU_06 - Username/password null hoặc rỗng trả về null")
        void loginBlankCredentialsReturnsNull(String username, String password) {
            assertNull(authService.login(username, password));
        }

        @Test
        @DisplayName("TC_JU_07 - Username null trả về null")
        void loginNullUsernameReturnsNull() {
            assertNull(authService.login(null, "Admin123"));
        }

        @Test
        @DisplayName("TC_JU_08 - Tài khoản bị khóa ném IllegalStateException")
        void loginLockedAccountThrows() {
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> authService.login("locked", "Locked123"));
            assertEquals("Tài khoản đã bị khóa", ex.getMessage());
        }

        @Test
        @DisplayName("TC_JU_09 - Tài khoản bị khóa nhưng sai mật khẩu chỉ trả về null (không lộ trạng thái)")
        void loginLockedAccountWrongPasswordReturnsNull() {
            assertNull(authService.login("locked", "SaiMatKhau1"));
        }
    }

    @Nested
    @DisplayName("BR-AUTH-02: Quy tắc mật khẩu")
    class PasswordRule {

        @ParameterizedTest(name = "TC_JU_10 - password=[{0}] hợp lệ")
        @ValueSource(strings = {
                "Abc123",                                                            // biên dưới 6
                "A1b2c3",
                "admin123",
                "Aa1bbbbbbbbbbbbbbbbbbbbbbbbbbbbb"                                  // biên trên 32
        })
        @DisplayName("TC_JU_10 - Mật khẩu hợp lệ (6-32 ký tự, có chữ + số)")
        void validPasswords(String password) {
            assertTrue(authService.isValidPassword(password));
        }

        @ParameterizedTest(name = "TC_JU_11 - password=[{0}] không hợp lệ")
        @NullSource
        @ValueSource(strings = {
                "Ab123",                  // 5 ký tự - dưới biên
                "Aa1bbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",  // 33 ký tự - trên biên
                "abcdef",                 // không có số
                "123456",                 // không có chữ
                "Abc 123",                // chứa khoảng trắng
                "Abc\t123"                // chứa tab
        })
        @DisplayName("TC_JU_11 - Mật khẩu không hợp lệ")
        void invalidPasswords(String password) {
            assertFalse(authService.isValidPassword(password));
        }
    }

    @Nested
    @DisplayName("BR-AUTH-03: Đăng ký tài khoản")
    class Register {

        @Test
        @DisplayName("TC_JU_12 - Đăng ký thành công gán role USER, active=true và lưu DataStore")
        void registerSuccess() {
            User user = authService.register("newuser", "newuser@clinic.vn", "New123", "New123");

            assertNotNull(user);
            assertTrue(user.getId() > 0);
            assertEquals("newuser", user.getUsername());
            assertEquals("newuser@clinic.vn", user.getEmail());
            assertEquals("USER", user.getRole());
            assertTrue(user.isActive());
            assertNotNull(authService.login("newuser", "New123"));
        }

        @Test
        @DisplayName("TC_JU_13 - Username và email được trim trước khi lưu")
        void registerTrimsInput() {
            User user = authService.register("  trimguy  ", "  trim@clinic.vn  ", "Trim123", "Trim123");

            assertEquals("trimguy", user.getUsername());
            assertEquals("trim@clinic.vn", user.getEmail());
        }

        @Test
        @DisplayName("TC_JU_14 - Username trùng (không phân biệt hoa/thường) ném IllegalArgumentException")
        void registerDuplicateUsernameThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> authService.register("ADMIN", "other@clinic.vn", "Abc123", "Abc123"));
            assertEquals("Tên đăng nhập đã tồn tại", ex.getMessage());
        }

        @ParameterizedTest(name = "TC_JU_15 - username=[{0}] không hợp lệ")
        @NullSource
        @ValueSource(strings = {
                "ab",                       // 2 ký tự - dưới biên
                "abc def",                  // khoảng trắng
                "user@name",                // ký tự đặc biệt
                "user-name",                // dấu gạch ngang không được phép
                "aaaaaaaaaaaaaaaaaaaaa"     // 21 ký tự - trên biên
        })
        @DisplayName("TC_JU_15 - Username sai định dạng ném IllegalArgumentException")
        void registerInvalidUsernameThrows(String username) {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register(username, "valid@clinic.vn", "Abc123", "Abc123"));
        }

        @ParameterizedTest(name = "TC_JU_16 - email=[{0}] không hợp lệ")
        @NullSource
        @ValueSource(strings = {
                "abc",
                "a@b",
                "a b@clinic.vn",
                "a@b@clinic.vn",
                "a@clinic"
        })
        @DisplayName("TC_JU_16 - Email sai định dạng ném IllegalArgumentException")
        void registerInvalidEmailThrows(String email) {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register("validuser", email, "Abc123", "Abc123"));
        }

        @Test
        @DisplayName("TC_JU_17 - Email đã được sử dụng ném IllegalArgumentException")
        void registerDuplicateEmailThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> authService.register("newuser", "admin@clinic.vn", "Abc123", "Abc123"));
            assertEquals("Email đã được sử dụng", ex.getMessage());
        }

        @Test
        @DisplayName("TC_JU_18 - Mật khẩu yếu ném IllegalArgumentException")
        void registerWeakPasswordThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register("newuser", "new@clinic.vn", "abcdef", "abcdef"));
        }

        @Test
        @DisplayName("TC_JU_19 - Xác nhận mật khẩu không khớp ném IllegalArgumentException")
        void registerConfirmMismatchThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> authService.register("newuser", "new@clinic.vn", "Abc123", "Abc124"));
            assertEquals("Xác nhận mật khẩu không khớp", ex.getMessage());
        }

        @Test
        @DisplayName("TC_JU_20 - confirmPassword null ném IllegalArgumentException")
        void registerNullConfirmThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register("newuser", "new@clinic.vn", "Abc123", null));
        }

        @Test
        @DisplayName("TC_JU_21 - Đăng ký thất bại không tạo bản ghi mới trong DataStore")
        void registerFailureDoesNotPersist() {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register("ab", "new@clinic.vn", "Abc123", "Abc123"));
            assertNull(DataStore.getInstance().findUserByUsername("ab"));
            assertNull(DataStore.getInstance().findUserByEmail("new@clinic.vn"));
        }
    }
}
