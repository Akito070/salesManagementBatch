package com.training.batch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.Status;

@Repository
public interface StatusRepository extends JpaRepository<Status, Integer> {

    /**
     * ステータスコードに一致するステータス情報を取得する。
     *
     * @param statusCode ステータスコード
     * @return ステータス情報
     */
    Optional<Status> findByStatusCode(String statusCode);
}
