package com.training.batch.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_ERROR_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorLog {

    /** エラーログID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ERROR_ID")
    private Integer errorId;

    /** 注文情報（ORDER_ID） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDER_ID", referencedColumnName = "ORDER_ID", nullable = false)
    private Order order;

    /** バッチ名 */
    @Column(name = "BATCH_NAME", nullable = false, length = 100)
    private String batchName;

    /** エラーコード */
    @Column(name = "ERROR_CODE", nullable = false, length = 20)
    private String errorCode;

    /** エラーメッセージ */
    @Column(name = "ERROR_MESSAGE", nullable = false, length = 500)
    private String errorMessage;

    /** エラーレベル */
    @Column(name = "ERROR_LEVEL", nullable = false, length = 20)
    private String errorLevel; // INFO, WARN, ERROR, FATAL

    /** エラー発生日時 */
    @Column(name = "ERROR_DATE", nullable = false)
    private LocalDateTime errorDate;

    /** 作成日時 */
    @Column(name = "CREATED_AT", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /** 新規登録時に日時項目の未設定分を補完する。 */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (errorDate == null) {
            errorDate = LocalDateTime.now();
        }
    }
}
