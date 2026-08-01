package com.training.batch.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_ORDER")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    /** 注文ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ORDER_ID")
    private Integer orderId;

    /** 顧客ID */
    @Column(name = "CUSTOMER_ID", nullable = false)
    private Integer customerId;

    /** 注文日時 */
    @Column(name = "ORDER_DATE", nullable = false)
    private LocalDateTime orderDate;

    /** 注文ステータス */
    @Column(name = "STATUS")
    private String status;

    /** 注文合計金額 */
    @Column(name = "TOTAL_AMOUNT", nullable = false)
    private Integer totalAmount;

}
