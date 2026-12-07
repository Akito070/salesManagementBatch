package com.training.batch.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.batch.constant.OrderLogMessages;
import com.training.batch.constant.OrderProcessingConstants;
import com.training.batch.constant.OrderStatusCode;
import com.training.batch.model.entity.ErrorLog;
import com.training.batch.model.entity.Order;
import com.training.batch.model.entity.Payment;
import com.training.batch.model.entity.Shipment;
import com.training.batch.model.entity.Status;
import com.training.batch.repository.ErrorLogRepository;
import com.training.batch.repository.OrderRepository;
import com.training.batch.repository.PaymentRepository;
import com.training.batch.repository.ShipmentRepository;
import com.training.batch.repository.StatusRepository;
import com.training.batch.validation.PaymentValidationError;
import com.training.batch.validation.ShipmentValidationError;
import com.training.batch.validation.ValidationIssue;
import com.training.batch.validation.ValidationResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 注文処理バッチの業務ロジックを担当するサービス。
 * 支払情報・出荷情報の検証、注文状態の更新、エラーログの登録を行う。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProcessingService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;
    private final ErrorLogRepository errorLogRepository;
    private final StatusRepository statusRepository;
    private static final String BATCH_NAME = "OrderBatch";

    /**
     * 1件の注文を処理する。
     * 支払・出荷情報を検証し、成功時は COMPLETE、失敗時は ERROR として更新する。
     *
     * @param order 対象注文
     * @return 処理が成功した場合は true、失敗した場合は false
     */
    @Transactional
    public boolean processOrder(Order order) {
        try {
            // 支払情報の検証を行い、結果に応じてステータス更新とエラーログ記録を行う
            ValidationResult paymentResult = validatePaymentInfo(order);
            if (paymentResult.hasErrors()) {
                updateOrderStatus(order, OrderStatusCode.ERROR);
                for (ValidationIssue issue : paymentResult.getIssues()) {
                    recordErrorLog(order, BATCH_NAME, issue.errorCode(), issue.errorMessage(),
                            issue.severity().name());
                }
                return false;
            }

            // 出荷情報の検証を行い、結果に応じてステータス更新とエラーログ記録を行う
            ValidationResult shipmentResult = validateShipmentInfo(order);
            if (shipmentResult.hasErrors()) {
                updateOrderStatus(order, OrderStatusCode.ERROR);
                for (ValidationIssue issue : shipmentResult.getIssues()) {
                    recordErrorLog(order, BATCH_NAME, issue.errorCode(), issue.errorMessage(),
                            issue.severity().name());
                }
                return false;
            }

            updateOrderStatus(order, OrderStatusCode.COMPLETE);
            log.info(OrderLogMessages.ORDER_PROCESSING_SUCCESS, order.getOrderId());
            return true;
        } catch (Exception e) {
            log.error(OrderLogMessages.ORDER_PROCESSING_ERROR, order.getOrderId(), e.getMessage());
            updateOrderStatus(order, OrderStatusCode.ERROR);
            recordErrorLog(order, BATCH_NAME, OrderStatusCode.ERROR, e.getMessage(), OrderStatusCode.ERROR);
            return false;
        }
    }

    /**
     * 指定された注文に対して支払情報が有効かを検証する。
     *
     * @param order 対象注文
     * @return 支払情報の検証結果
     */
    @Transactional(readOnly = true)
    public ValidationResult validatePaymentInfo(Order order) {

        // 支払情報を取得する
        Optional<Payment> payment = paymentRepository.findByOrderOrderId(order.getOrderId());

        // 支払情報が存在するか確認
        if (payment.isEmpty()) {
            return ValidationResult.failure(PaymentValidationError.PAYMENT_INFO_NOT_FOUND.toIssue());
        }

        // 支払情報が存在する場合、支払日と支払額の検証を行う
        Payment paymentData = payment.get();

        // 支払日が登録されているか確認
        if (paymentData.getPaymentDate() == null) {
            return ValidationResult.failure(PaymentValidationError.PAYMENT_DATE_MISSING.toIssue());
        }

        // 支払額が0より大きいか確認
        if (paymentData.getPaymentAmount() == null || paymentData.getPaymentAmount() <= 0) {
            return ValidationResult.failure(PaymentValidationError.PAYMENT_AMOUNT_INVALID.toIssue());
        }

        return ValidationResult.success();

    }

    /**
     * 指定された注文に対して出荷情報が有効かを検証する。
     *
     * @param order 対象注文
     * @return 出荷情報の検証結果
     */
    @Transactional(readOnly = true)
    public ValidationResult validateShipmentInfo(Order order) {
        Optional<Shipment> shipment = shipmentRepository.findByOrderOrderId(order.getOrderId());

        if (shipment.isEmpty()) {
            return ValidationResult.failure(ShipmentValidationError.SHIPMENT_INFO_NOT_FOUND.toIssue());
        }

        // 取得した出荷情報を検証する
        Shipment shipmentData = shipment.get();

        // 追跡番号が設定されているか確認
        if (shipmentData.getTrackingNo() == null || shipmentData.getTrackingNo().isBlank()) {
            return ValidationResult.failure(ShipmentValidationError.TRACKING_NO_NOT_FOUND.toIssue());
        }

        // 出荷日が登録されているか確認
        if (shipmentData.getShipDate() == null) {
            return ValidationResult.failure(ShipmentValidationError.SHIPMENT_DATE_MISSING.toIssue());
        }

        return ValidationResult.success();
    }

    /**
     * 注文のステータスを指定コードに更新する。
     *
     * @param order      対象注文
     * @param statusCode 更新先ステータスコード
     */
    @Transactional
    public void updateOrderStatus(Order order, String statusCode) {
        // 注文情報のステータスをもとに、ステータスマスタを取得する。
        Optional<Status> status = statusRepository.findByStatusCode(statusCode);
        // ステータスマスタが存在する場合、注文情報のステータスを更新する。
        if (status.isPresent()) {
            // ステータスを更新して保存する
            order.setStatus(statusCode);
            orderRepository.save(order);
            log.info(OrderLogMessages.ORDER_STATUS_UPDATED, order.getOrderId(), statusCode);
        } else {
            log.warn(OrderLogMessages.STATUS_NOT_FOUND, statusCode);
        }
    }

    /**
     * バッチ処理中に発生したエラーをエラーログとして保存する。
     *
     * @param order        対象注文
     * @param batchName    実行中のバッチ名
     * @param errorCode    エラーコード
     * @param errorMessage エラーメッセージ
     * @param errorLevel   エラーレベル
     */
    @Transactional
    public void recordErrorLog(Order order, String batchName, String errorCode, String errorMessage,
            String errorLevel) {
        ErrorLog errorLog = ErrorLog.builder()
                .order(order)
                .batchName(batchName)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .errorLevel(errorLevel)
                .errorDate(LocalDateTime.now())
                .build();

        errorLogRepository.save(errorLog);
        log.error(OrderLogMessages.ERROR_LOG_RECORDING, order.getOrderId(), batchName, errorCode, errorMessage,
                errorLevel);
    }

    /**
     * PROCESSING 状態の注文が存在するかを確認する。
     *
     * @return 処理対象注文が存在する場合 true
     */
    @Transactional(readOnly = true)
    public boolean hasProcessingOrders() {
        Optional<Status> processingStatus = statusRepository
                .findByStatusCode(OrderProcessingConstants.StatusCode.PROCESSING);
        if (processingStatus.isEmpty()) {
            log.warn(OrderLogMessages.STATUS_NOT_FOUND, "PROCESSING");
            return false;
        }

        long count = orderRepository.countByStatus(processingStatus.get().getStatusCode());
        return count > 0;
    }
}
