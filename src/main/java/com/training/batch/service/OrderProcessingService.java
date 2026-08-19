package com.training.batch.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /**
     * 1件の注文を処理する。
     * 支払・出荷情報を検証し、成功時は COMPLETE、失敗時は ERROR として更新する。
     *
     * @param order 対象注文
     * @return 正常処理した場合 true
     */
    @Transactional
    public boolean processOrder(Order order) {
        try {
            if (!validatePaymentInfo(order)) {
                updateOrderStatus(order, "ERROR");
                recordErrorLog(order, "OrderBatch", "PAY001", "Payment information not found", "ERROR");
                return false;
            }

            if (!validateShipmentInfo(order)) {
                updateOrderStatus(order, "ERROR");
                recordErrorLog(order, "OrderBatch", "SHIP001", "Shipment information not found", "ERROR");
                return false;
            }

            updateOrderStatus(order, "COMPLETE");
            log.info("注文処理が成功しました。ORDER_ID: {}", order.getOrderId());
            return true;
        } catch (Exception e) {
            log.error("注文処理中にエラーが発生しました。ORDER_ID: {}, エラー: {}", order.getOrderId(), e.getMessage());
            updateOrderStatus(order, "ERROR");
            recordErrorLog(order, "OrderBatch", "ERROR", e.getMessage(), "ERROR");
            return false;
        }
    }

    /**
     * 指定された注文に対して支払情報が有効かを検証する。
     *
     * @param order 対象注文
     * @return 支払情報が有効な場合 true
     */
    @Transactional(readOnly = true)
    public boolean validatePaymentInfo(Order order) {
        Optional<Payment> payment = paymentRepository.findByOrderOrderId(order.getOrderId());

        if (payment.isEmpty()) {
            log.warn("PAY001: 支払情報が存在しません。ORDER_ID: {}", order.getOrderId());
            return false;
        }

        Payment paymentData = payment.get();

        // 支払日が登録されているか確認
        if (paymentData.getPaymentDate() == null) {
            log.warn("PAY002: 支払日が登録されていません。ORDER_ID: {}", order.getOrderId());
            return false;
        }

        // 支払額が0より大きいか確認
        if (paymentData.getPaymentAmount() == null || paymentData.getPaymentAmount() <= 0) {
            log.warn("PAY003: 支払額が不正です。ORDER_ID: {}, AMOUNT: {}", order.getOrderId(), paymentData.getPaymentAmount());
            return false;
        }

        return true;
    }

    /**
     * 指定された注文に対して出荷情報が有効かを検証する。
     *
     * @param order 対象注文
     * @return 出荷情報が有効な場合 true
     */
    @Transactional(readOnly = true)
    public boolean validateShipmentInfo(Order order) {
        Optional<Shipment> shipment = shipmentRepository.findByOrderOrderId(order.getOrderId());

        if (shipment.isEmpty()) {
            log.warn("SHIP001: 送り状情報が存在しません。ORDER_ID: {}", order.getOrderId());
            return false;
        }

        Shipment shipmentData = shipment.get();

        // 追跡番号が設定されているか確認
        if (shipmentData.getTrackingNo() == null || shipmentData.getTrackingNo().isBlank()) {
            log.warn("SHIP001: 送り状番号が設定されていません。ORDER_ID: {}", order.getOrderId());
            return false;
        }

        // 出荷日が登録されているか確認
        if (shipmentData.getShipDate() == null) {
            log.warn("SHIP002: 出荷日が登録されていません。ORDER_ID: {}", order.getOrderId());
            return false;
        }

        return true;
    }

    /**
     * 注文のステータスを指定コードに更新する。
     *
     * @param order      対象注文
     * @param statusCode 更新先ステータスコード
     */
    @Transactional
    public void updateOrderStatus(Order order, String statusCode) {
        Optional<Status> status = statusRepository.findByStatusCode(statusCode);
        if (status.isPresent()) {
            // Order stores status as status code string in DB
            order.setStatus(statusCode);
            orderRepository.save(order);
            log.info("注文ステータスを更新しました。ORDER_ID: {}, 新ステータス: {}", order.getOrderId(), statusCode);
        } else {
            log.warn("ステータスが見つかりません。ステータスコード: {}", statusCode);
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
        log.error("エラーログを記録しました。ORDER_ID: {}, エラーコード: {}, エラーメッセージ: {}",
                order.getOrderId(), errorCode, errorMessage);
    }

    /**
     * PROCESSING 状態の注文が存在するかを確認する。
     *
     * @return 処理対象注文が存在する場合 true
     */
    @Transactional(readOnly = true)
    public boolean hasProcessingOrders() {
        Optional<Status> processingStatus = statusRepository.findByStatusCode("PROCESSING");
        if (processingStatus.isEmpty()) {
            log.warn("PROCESSING status not found");
            return false;
        }

        long count = orderRepository.countByStatus(processingStatus.get().getStatusCode());
        return count > 0;
    }
}
