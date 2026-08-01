package com.training.batch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.batch.model.entity.BatchHistory;

@Repository
public interface BatchHistoryRepository extends JpaRepository<BatchHistory, Integer> {
}
