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
@Table(name = "M_STATUS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Status {

    /** ステータスID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "STATUS_ID")
    private Integer statusId;

    /** ステータスコード */
    @Column(name = "STATUS_CODE", unique = true, nullable = false, length = 20)
    private String statusCode;

    /** ステータス名 */
    @Column(name = "STATUS_NAME", nullable = false, length = 50)
    private String statusName;

    /** 説明 */
    @Column(name = "DESCRIPTION", length = 200)
    private String description;

    /** 作成日時 */
    @Column(name = "CREATED_AT", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /** 新規登録時に作成日時の未設定分を補完する。 */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
