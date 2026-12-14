package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cho TicketPricingService (JUnit 5) — bám sát BR-PRICE-01 đến BR-PRICE-04.
 */
public class TicketPricingServiceTest {

    private TicketPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new TicketPricingService();
    }

    @ParameterizedTest
    @DisplayName("TC_JU_12: Tính tiền theo bậc giảm giá số lượng (1–3: 0%, 4–7: 10%, >=8: 15%)")
    @CsvSource({
            "100000, 3, '', 300000",
            "100000, 4, '', 360000",
            "100000, 8, '', 680000"
    })
    void testBulkDiscountTiers(double price, int qty, String promo, double expected) {
        assertEquals(expected, pricingService.calculateTotal(price, qty, promo));
    }

    @Test
    @DisplayName("TC_JU_13: Áp dụng mã POPCORN20 dưới ngưỡng 400k, trong ngưỡng và chạm trần 150k")
    void testPromoPopcorn20Boundaries() {
        // afterBulk = 300.000 (< 400.000) -> không giảm thêm
        assertEquals(300_000, pricingService.calculateTotal(100_000, 3, "POPCORN20"));
        // afterBulk = 540.000 (>= 400.000), giảm 20% = 108.000 (< 150.000) -> 432.000
        assertEquals(432_000, pricingService.calculateTotal(100_000, 6, "popcorn20"));
        // afterBulk = 1.700.000, 20% = 340.000 -> chạm trần 150.000 -> 1.550.000
        assertEquals(1_550_000, pricingService.calculateTotal(200_000, 10, "POPCORN20"));
    }

    @Test
    @DisplayName("TC_JU_14: Kiểm tra trần giảm giá tối đa 80.000 VNĐ của mã MEMBER10 (BR-PRICE-03 — Phát hiện Bug #1)")
    void testPromoMember10MaxCap() {
        // afterBulk = 1.700.000; theo BR-PRICE-03 giảm 10% nhưng tối đa 80.000 -> 1.620.000
        assertEquals(1_620_000, pricingService.calculateTotal(200_000, 10, "MEMBER10"),
                "BR-PRICE-03: Mã MEMBER10 phải bị giới hạn trần tối đa 80.000 VNĐ");
    }

    @Test
    @DisplayName("TC_JU_15: Đầu vào không hợp lệ hoặc mã khuyến mãi sai ném IllegalArgumentException")
    void testInvalidPricingInputs() {
        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateTotal(0, 2, null));
        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateTotal(100_000, 0, null));
        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateTotal(100_000, 2, "INVALID_CODE"));
    }
}
