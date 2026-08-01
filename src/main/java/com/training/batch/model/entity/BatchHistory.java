package com.training.batch.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_BATCH_HISTORY")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchHistory {

    /** バッチ履歴ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BATCH_HISTORY_ID")
    private Integer batchHistoryId;

    /** バッチ名 */
    @Column(name = "BATCH_NAME", nullable = false, length = 50)
    private String batchName;

    /** 開始日時 */
    @Column(name = "START_TIME", nullable = false)
    private LocalDateTime startTime;

    /** 終了日時 */
    @Column(name = "END_TIME")
    private LocalDateTime endTime;

    /** 実行結果 */
    @Column(name = "RESULT", nullable = false, length = 20)
    private String result; // SUCCESS, ERROR

    /** 処理件数 */
    @Column(name = "TOTAL_COUNT", columnDefinition = "INT DEFAULT 0")
    private Integer totalCount;

    /** 成功件数 */
    @Column(name = "SUCCESS_COUNT", columnDefinition = "INT DEFAULT 0")
    private Integer successCount;

    /** エラー件数 */
    @Column(name = "ERROR_COUNT", columnDefinition = "INT DEFAULT 0")
    private Integer errorCount;

    /** 実行メッセージ */
    @Column(name = "MESSAGE", length = 500)
    private String message;

    /** 作成日時 */
    @Column(name = "CREATED_AT", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /** 新規登録時に日時と件数の未設定分を補完する。 */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (totalCount == null) {
            totalCount = 0;
        }
        if (successCount == null) {
            successCount = 0;
        }
        if (errorCount == null) {
            errorCount = 0;
        }
    }
}
