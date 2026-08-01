package com.training.batch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    /**
     * 注文IDに紐づく支払情報を取得する。
     *
     * @param orderId 注文ID
     * @return 支払情報
     */
    Optional<Payment> findByOrderOrderId(Integer orderId);
}
