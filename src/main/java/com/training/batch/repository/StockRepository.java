package com.training.batch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.Stock;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {

    /**
     * 商品IDに紐づく在庫情報を取得する。
     *
     * @param productId 商品ID
     * @return 在庫情報
     */
    Optional<Stock> findByProductProductId(Integer productId);
}
