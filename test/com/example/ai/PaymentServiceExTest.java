package com.example.ai;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.assertj.core.api.Assertions.*;

import java.util.stream.Stream;

/**
 * PaymentServiceEx 클래스에 대한 단위 테스트.
 * <p>
 * VIP, VVIP, BASIC 할인 정책 검증 및 예외 상황 테스트를 포함합니다.
 * </p>
 */
@DisplayName("PaymentServiceEx 테스트")
class PaymentServiceExTest {

    private PaymentServiceEx paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceEx();
    }

    @Nested
    @DisplayName("VIP 할인 테스트")
    class VipDiscountTest {

        @Test
        @DisplayName("VIP 회원은 10% 할인을 받는다")
        void applyVipDiscount() {
            // given
            double originalPrice = 10000.0;
            String userType = "VIP";

            // when
            double discountedPrice = paymentService.applyDiscount(originalPrice, userType);

            // then
            assertThat(discountedPrice).isEqualTo(9000.0);
        }

        @ParameterizedTest(name = "가격 {0}원에 VIP 할인 적용 시 {1}원")
        @CsvSource({
            "10000, 9000",
            "5000, 4500",
            "1000, 900",
            "100, 90",
            "50.5, 45.45"
        })
        @DisplayName("다양한 가격에 대한 VIP 할인 검증")
        void applyVipDiscountWithVariousPrices(double price, double expected) {
            // when
            double result = paymentService.applyDiscount(price, "VIP");

            // then
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("BASIC 할인 테스트")
    class BasicDiscountTest {

        @Test
        @DisplayName("BASIC 회원은 할인을 받지 않는다")
        void applyBasicDiscount() {
            // given
            double originalPrice = 10000.0;
            String userType = "BASIC";

            // when
            double discountedPrice = paymentService.applyDiscount(originalPrice, userType);

            // then
            assertThat(discountedPrice).isEqualTo(10000.0);
        }

        @ParameterizedTest(name = "가격 {0}원에 BASIC 할인 적용 시 {0}원 (할인 없음)")
        @ValueSource(doubles = {10000, 5000, 1000, 100, 50.5})
        @DisplayName("다양한 가격에 대한 BASIC 할인 검증 (할인 없음)")
        void applyBasicDiscountWithVariousPrices(double price) {
            // when
            double result = paymentService.applyDiscount(price, "BASIC");

            // then
            assertThat(result).isEqualTo(price);
        }
    }

    @Nested
    @DisplayName("VVIP 할인 테스트 (현재 미구현)")
    class VvipDiscountTest {

        @Test
        @DisplayName("VVIP 회원은 20% 할인을 받아야 한다 (현재 미지원)")
        void applyVvipDiscount() {
            // given
            double originalPrice = 10000.0;
            String userType = "VVIP";

            // when
            double discountedPrice = paymentService.applyDiscount(originalPrice, userType);

            // then
            // 현재 구현에서는 VVIP를 지원하지 않아 할인이 적용되지 않음
            assertThat(discountedPrice).isEqualTo(10000.0);
            
            // TODO: 전략 패턴 적용 후 아래와 같이 변경 필요
            // assertThat(discountedPrice).isEqualTo(8000.0);
        }
    }

    @Nested
    @DisplayName("예외 상황 테스트")
    class ExceptionTest {

        @Test
        @DisplayName("잘못된 등급 입력 시 할인이 적용되지 않는다")
        void applyDiscountWithInvalidUserType() {
            // given
            double originalPrice = 10000.0;
            String invalidUserType = "GOLD";

            // when
            double result = paymentService.applyDiscount(originalPrice, invalidUserType);

            // then
            assertThat(result).isEqualTo(originalPrice);
            
            // TODO: 향후 개선 - 잘못된 등급 시 예외 발생
            // assertThatThrownBy(() -> paymentService.applyDiscount(originalPrice, invalidUserType))
            //     .isInstanceOf(IllegalArgumentException.class)
            //     .hasMessageContaining("Invalid user type");
        }

        @Test
        @DisplayName("null 등급 입력 시 NullPointerException 발생")
        void applyDiscountWithNullUserType() {
            // given
            double originalPrice = 10000.0;
            String nullUserType = null;

            // when & then
            assertThatThrownBy(() -> paymentService.applyDiscount(originalPrice, nullUserType))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("가격이 0일 때 정상 처리된다")
        void applyDiscountWithZeroPrice() {
            // given
            double zeroPrice = 0.0;

            // when
            double vipResult = paymentService.applyDiscount(zeroPrice, "VIP");
            double basicResult = paymentService.applyDiscount(zeroPrice, "BASIC");

            // then
            assertThat(vipResult).isEqualTo(0.0);
            assertThat(basicResult).isEqualTo(0.0);
        }

        @Test
        @DisplayName("음수 가격은 검증되어야 한다 (현재 미구현)")
        void applyDiscountWithNegativePrice() {
            // given
            double negativePrice = -1000.0;

            // when
            double result = paymentService.applyDiscount(negativePrice, "VIP");

            // then
            // 현재는 음수 검증이 없어 음수 결과가 반환됨
            assertThat(result).isEqualTo(-900.0);
            
            // TODO: 향후 개선 - 음수 가격 시 예외 발생
            // assertThatThrownBy(() -> paymentService.applyDiscount(negativePrice, "VIP"))
            //     .isInstanceOf(IllegalArgumentException.class)
            //     .hasMessageContaining("Price must be non-negative");
        }
    }

    @Nested
    @DisplayName("경계값 테스트")
    class BoundaryTest {

        @ParameterizedTest(name = "극단적인 가격 {0}원 테스트")
        @ValueSource(doubles = {Double.MIN_VALUE, Double.MAX_VALUE, 0.01, 999999999.99})
        @DisplayName("극단적인 가격 값에 대한 처리 검증")
        void applyDiscountWithExtremePrices(double price) {
            // when
            double vipResult = paymentService.applyDiscount(price, "VIP");
            double basicResult = paymentService.applyDiscount(price, "BASIC");

            // then
            assertThat(vipResult).isLessThanOrEqualTo(price);
            assertThat(basicResult).isEqualTo(price);
        }
    }

    @Nested
    @DisplayName("통합 시나리오 테스트")
    class IntegrationTest {

        @Test
        @DisplayName("여러 회원 등급에 대한 할인 적용 시나리오")
        void multipleUserTypeDiscountScenario() {
            // given
            double price = 10000.0;

            // when
            double vipPrice = paymentService.applyDiscount(price, "VIP");
            double basicPrice = paymentService.applyDiscount(price, "BASIC");
            double unknownPrice = paymentService.applyDiscount(price, "UNKNOWN");

            // then
            assertThat(vipPrice).isLessThan(price);
            assertThat(basicPrice).isEqualTo(price);
            assertThat(unknownPrice).isEqualTo(price);
            assertThat(vipPrice).isLessThan(basicPrice);
        }

        @RepeatedTest(value = 5, name = "반복 테스트 {currentRepetition}/{totalRepetitions}")
        @DisplayName("동일한 입력에 대해 일관된 결과 반환")
        void consistentResultForSameInput() {
            // given
            double price = 10000.0;
            String userType = "VIP";

            // when
            double result1 = paymentService.applyDiscount(price, userType);
            double result2 = paymentService.applyDiscount(price, userType);

            // then
            assertThat(result1).isEqualTo(result2);
        }
    }

    @AfterEach
    void tearDown() {
        paymentService = null;
    }
}
