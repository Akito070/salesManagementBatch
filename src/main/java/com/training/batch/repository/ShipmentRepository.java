package com.training.batch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.Shipment;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Integer> {

    /**
     * 注文IDに紐づく出荷情報を取得する。
     *
     * @param orderId 注文ID
     * @return 出荷情報
     */
    Optional<Shipment> findByOrderOrderId(Integer orderId);
}
