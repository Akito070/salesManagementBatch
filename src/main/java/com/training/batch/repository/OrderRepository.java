package com.training.batch.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * 指定ステータスの注文をページ単位で取得する。
     *
     * @param status   注文ステータス
     * @param pageable 取得ページ条件
     * @return 注文一覧
     */
    Page<Order> findByStatus(String status, Pageable pageable);

    /**
     * 指定ステータスの注文件数を取得する。
     *
     * @param status 注文ステータス
     * @return 注文件数
     */
    long countByStatus(String status);
}
