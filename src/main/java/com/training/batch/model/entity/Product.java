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
@Table(name = "M_PRODUCT")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /** 商品ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRODUCT_ID")
    private Integer productId;

    /** 商品コード */
    @Column(name = "PRODUCT_CODE", unique = true, nullable = false, length = 50)
    private String productCode;

    /** 商品名 */
    @Column(name = "PRODUCT_NAME", nullable = false, length = 100)
    private String productName;

    /** 単価 */
    @Column(name = "UNIT_PRICE", nullable = false)
    private Integer unitPrice;

    /** 作成日時 */
    @Column(name = "CREATED_AT", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    // @Column(name = "UPDATED_AT", columnDefinition = "DATETIME DEFAULT
    // CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    // private LocalDateTime updatedAt;

    /** 新規登録時に作成日時の未設定分を補完する。 */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        // if (updatedAt == null) {
        // updatedAt = LocalDateTime.now();
        // }
    }

    // @PreUpdate
    // protected void onUpdate() {
    // updatedAt = LocalDateTime.now();
    // }
}
