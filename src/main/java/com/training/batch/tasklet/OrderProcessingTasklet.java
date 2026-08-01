package com.training.batch.tasklet;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.training.batch.model.entity.BatchHistory;
import com.training.batch.model.entity.Order;
import com.training.batch.model.entity.Status;
import com.training.batch.repository.BatchHistoryRepository;
import com.training.batch.repository.OrderRepository;
import com.training.batch.repository.StatusRepository;
import com.training.batch.service.OrderProcessingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 注文処理バッチの実行主体。
 * 対象注文を取得し、支払・出荷の確認結果に応じてステータス更新とエラー記録を行う。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProcessingTasklet implements Tasklet {

    private final OrderRepository orderRepository;
    private final StatusRepository statusRepository;
    private final OrderProcessingService orderProcessingService;
    private final BatchHistoryRepository batchHistoryRepository;

    private static final String BATCH_NAME = "OrderBatch";
    private static final int BATCH_SIZE = 100;

    /**
     * バッチ処理のメインロジック。
     * PROCESSING 状態の注文をページ単位で取得し、支払・出荷確認を実施する。
     *
     * @param contribution Step の実行状態
     * @param chunkContext 実行コンテキスト
     * @return 処理完了を示す RepeatStatus
     * @throws Exception 処理中に例外が発生した場合
     */
    @Override
    @Transactional
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("=== 注文バッチ 開始 ===");

        LocalDateTime startTime = LocalDateTime.now();
        int totalCount = 0;
        int successCount = 0;
        int errorCount = 0;
        StringBuilder message = new StringBuilder();

        try {
            // PROCESSING 状態のステータス情報を取得する
            Optional<Status> processingStatus = statusRepository.findByStatusCode("PROCESSING");

            if (processingStatus.isEmpty()) {
                log.error("M_STATUS テーブルに PROCESSING ステータスが存在しません");
                message.append("PROCESSING status not found");
                saveBatchHistory(startTime, "ERROR", totalCount, successCount, errorCount, message.toString());
                return RepeatStatus.FINISHED;
            }

            // 100件単位でページネーションしながら注文を処理する
            int pageNum = 0;
            Page<Order> orders;

            do {
                Pageable pageable = PageRequest.of(pageNum, BATCH_SIZE);
                orders = orderRepository.findByStatus(processingStatus.get().getStatusCode(), pageable);

                // 1件ずつ注文を処理し、成功/失敗をカウントする
                for (Order order : orders.getContent()) {
                    totalCount++;

                    try {
                        // 支払情報が存在し、妥当かどうかを確認する
                        if (!orderProcessingService.validatePaymentInfo(order)) {
                            errorCount++;
                            orderProcessingService.updateOrderStatus(order, "ERROR");
                            orderProcessingService.recordErrorLog(order, BATCH_NAME, "PAY001",
                                    "Payment information not found", "ERROR");
                            continue;
                        }

                        // 出荷情報が存在し、妥当かどうかを確認する
                        if (!orderProcessingService.validateShipmentInfo(order)) {
                            errorCount++;
                            orderProcessingService.updateOrderStatus(order, "ERROR");
                            orderProcessingService.recordErrorLog(order, BATCH_NAME, "SHIP001",
                                    "Shipment information not found", "ERROR");
                            continue;
                        }

                        // 正常に処理できた場合は完了ステータスへ更新する
                        orderProcessingService.updateOrderStatus(order, "COMPLETE");
                        successCount++;
                        log.info("注文処理が成功しました。ORDER_ID: {}", order.getOrderId());

                    } catch (Exception e) {
                        errorCount++;
                        log.error("注文処理中にエラーが発生しました。ORDER_ID: {}, エラー: {}", order.getOrderId(),
                                e.getMessage());
                        orderProcessingService.updateOrderStatus(order, "ERROR");
                        orderProcessingService.recordErrorLog(order, BATCH_NAME, "ERROR",
                                e.getMessage(), "ERROR");
                    }
                }

                pageNum++;
            } while (orders.hasNext());

            String result = (errorCount == 0) ? "SUCCESS" : "PARTIAL_ERROR";
            message.append(String.format("Total: %d, Success: %d, Error: %d", totalCount, successCount, errorCount));

            saveBatchHistory(startTime, result, totalCount, successCount, errorCount, message.toString());
            log.info("=== 注文バッチ 完了 ===");

            return RepeatStatus.FINISHED;

        } catch (Exception e) {
            log.error("注文バッチで致命的なエラーが発生しました", e);
            message.append("Fatal error: ").append(e.getMessage());
            saveBatchHistory(startTime, "ERROR", totalCount, successCount, errorCount, message.toString());
            throw e;
        }
    }

    /**
     * バッチ実行履歴を記録する。
     *
     * @param startTime    バッチ開始時刻
     * @param result       実行結果
     * @param totalCount   対象件数
     * @param successCount 成功件数
     * @param errorCount   失敗件数
     * @param message      実行メッセージ
     */
    private void saveBatchHistory(LocalDateTime startTime, String result, int totalCount,
            int successCount, int errorCount, String message) {
        LocalDateTime endTime = LocalDateTime.now();

        BatchHistory history = BatchHistory.builder()
                .batchName(BATCH_NAME)
                .startTime(startTime)
                .endTime(endTime)
                .result(result)
                .totalCount(totalCount)
                .successCount(successCount)
                .errorCount(errorCount)
                .message(message)
                .build();

        batchHistoryRepository.save(history);
        log.info("バッチ履歴を保存しました。結果: {}", result);
    }
}
