package com.example.ai.payment;

import com.example.ai.payment.controller.PaymentController;
import com.example.ai.payment.dto.PaymentRequest;
import com.example.ai.payment.dto.PaymentResponse;
import com.example.ai.payment.repository.PaymentRepository;
import com.example.ai.payment.repository.PaymentRepositoryImpl;
import com.example.ai.payment.service.PaymentService;
import com.example.ai.payment.service.PaymentServiceImpl;

import java.math.BigDecimal;

/**
 * Payment Service Application
 * 3-Layer Architecture 데모 애플리케이션
 *
 * Architecture:
 * - Presentation Layer: PaymentController (HTTP 요청/응답 처리)
 * - Business Logic Layer: PaymentService (비즈니스 로직)
 * - Data Access Layer: PaymentRepository (데이터 저장/조회)
 */
public class PaymentApplication {

    public static void main(String[] args) {
        System.out.println("=== Payment Service - 3-Layer Architecture Demo ===\n");

        // 의존성 주입 (Dependency Injection)
        // Layer 3: Data Access Layer
        PaymentRepository paymentRepository = new PaymentRepositoryImpl();

        // Layer 2: Business Logic Layer
        PaymentService paymentService = new PaymentServiceImpl(paymentRepository);

        // Layer 1: Presentation Layer
        PaymentController paymentController = new PaymentController(paymentService);

        // 데모 시나리오
        runDemo(paymentController);
    }

    private static void runDemo(PaymentController controller) {
        System.out.println("1. 결제 생성");
        System.out.println("----------------------------------------");

        // 결제 요청 생성
        PaymentRequest request = new PaymentRequest(
                "ORDER-001",
                new BigDecimal("5000"),
                "KRW",
                "CREDIT_CARD",
                "CUSTOMER-001"
        );

        // 결제 생성 API 호출
        PaymentController.ApiResponse<PaymentResponse> createResponse = controller.createPayment(request);
        if (createResponse.isSuccess()) {
            PaymentResponse payment = createResponse.getData();
            System.out.println("결제 생성 성공!");
            System.out.println("결제 ID: " + payment.getId());
            System.out.println("주문 ID: " + payment.getOrderId());
            System.out.println("금액: " + payment.getAmount() + " " + payment.getCurrency());
            System.out.println("상태: " + payment.getStatus());
            System.out.println();

            // 결제 처리
            System.out.println("2. 결제 처리");
            System.out.println("----------------------------------------");
            PaymentController.ApiResponse<PaymentResponse> processResponse =
                    controller.processPayment(payment.getId());

            if (processResponse.isSuccess()) {
                PaymentResponse processedPayment = processResponse.getData();
                System.out.println("결제 처리 완료!");
                System.out.println("상태: " + processedPayment.getStatus());
                System.out.println();
            }

            // 결제 조회
            System.out.println("3. 결제 조회");
            System.out.println("----------------------------------------");
            PaymentController.ApiResponse<PaymentResponse> getResponse =
                    controller.getPayment(payment.getId());

            if (getResponse.isSuccess()) {
                PaymentResponse foundPayment = getResponse.getData();
                System.out.println("결제 정보:");
                System.out.println("ID: " + foundPayment.getId());
                System.out.println("상태: " + foundPayment.getStatus());
                System.out.println("생성일: " + foundPayment.getCreatedAt());
                System.out.println();
            }
        } else {
            System.out.println("결제 생성 실패: " + createResponse.getMessage());
        }

        // 추가 결제 생성
        System.out.println("4. 추가 결제 생성 및 조회");
        System.out.println("----------------------------------------");

        PaymentRequest request2 = new PaymentRequest(
                "ORDER-002",
                new BigDecimal("3000"),
                "KRW",
                "MOBILE",
                "CUSTOMER-001"
        );

        controller.createPayment(request2);

        // 고객별 결제 내역 조회
        var customerPayments = controller.getPaymentsByCustomerId("CUSTOMER-001");
        if (customerPayments.isSuccess()) {
            System.out.println("고객 CUSTOMER-001의 결제 내역: " +
                    customerPayments.getData().size() + "건");
        }

        System.out.println("\n=== Demo 완료 ===");
        System.out.println("\n[Architecture 구조]");
        System.out.println("PaymentController (Presentation Layer)");
        System.out.println("    ↓");
        System.out.println("PaymentService (Business Logic Layer)");
        System.out.println("    ↓");
        System.out.println("PaymentRepository (Data Access Layer)");
    }
}
