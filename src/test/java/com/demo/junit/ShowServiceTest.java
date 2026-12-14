package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cho ShowService (JUnit 5) — bám sát BR-SHOW-02 đến BR-SHOW-08.
 */
public class ShowServiceTest {

    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService();
    }

    @Test
    @DisplayName("TC_JU_07: Tạo suất chiếu mới thành công (chuẩn hóa mã chữ hoa & biên seats = 0)")
    void testCreateShowSuccess() {
        MovieShow created = showService.create("  mv-099 ", "Dune: Part Two", 120_000, 0, "Sci-Fi");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("MV-099", created.getCode());
        assertEquals(0, created.getSeats());
    }

    @Test
    @DisplayName("TC_JU_08: Tạo suất chiếu thất bại khi trùng mã hoặc mã sai định dạng")
    void testCreateShowInvalidOrDuplicateCode() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("mv-001", "Duplicate Code", 90_000, 50, "Action"));
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("AB", "Too Short Code", 90_000, 50, "Action"));
    }

    @ParameterizedTest
    @DisplayName("TC_JU_09: Kiểm tra giá trị biên cho giá vé và số ghế trống")
    @CsvSource({
            "0, 50",
            "-1000, 50",
            "5000001, 50",
            "100000, -1",
            "100000, 501"
    })
    void testCreateShowInvalidPriceOrSeatsBoundaries(double price, int seats) {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-777", "Boundary Movie", price, seats, "Drama"));
    }

    @Test
    @DisplayName("TC_JU_10: Cập nhật suất chiếu thành công (giữ nguyên mã của chính mình) và báo lỗi khi ID không tồn tại")
    void testUpdateShowSuccessAndNotFound() {
        MovieShow existing = showService.findById(1);
        assertNotNull(existing);

        MovieShow updated = showService.update(1, existing.getCode(), "Updated Title", 150_000, 120, "Action");
        assertEquals("Updated Title", updated.getTitle());
        assertEquals(150_000, updated.getTicketPrice());

        assertThrows(IllegalArgumentException.class,
                () -> showService.update(9999, "MV-999", "Ghost Movie", 100_000, 10, "Horror"));
    }

    @Test
    @DisplayName("TC_JU_11: Xóa suất chiếu thành công và tìm kiếm không phân biệt hoa thường")
    void testDeleteAndSearchShows() {
        List<MovieShow> allBefore = showService.findAll();
        showService.delete(1);
        assertEquals(allBefore.size() - 1, showService.findAll().size());
        assertThrows(IllegalArgumentException.class, () -> showService.delete(1));

        List<MovieShow> allWhenEmpty = showService.search("   ");
        assertEquals(allBefore.size() - 1, allWhenEmpty.size());

        List<MovieShow> found = showService.search("mv-002");
        assertEquals(1, found.size());
        assertEquals("MV-002", found.get(0).getCode());
    }
}
