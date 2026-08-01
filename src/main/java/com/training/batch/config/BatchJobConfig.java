package com.training.batch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.training.batch.tasklet.OrderProcessingTasklet;

import lombok.RequiredArgsConstructor;

/**
 * Spring Batch のジョブ定義クラス。
 * 注文処理バッチの Job と Step を登録し、起動時に実行できるようにする。
 */
@Configuration
@RequiredArgsConstructor
public class BatchJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final OrderProcessingTasklet orderProcessingTasklet;

    /**
     * 注文処理バッチの Job を作成する。
     *
     * @return 注文処理を実行する Job
     */
    @Bean
    public Job orderProcessingJob() {
        return new JobBuilder("orderProcessingJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(orderProcessingStep())
                .build();
    }

    /**
     * 注文処理を実行する Step を作成する。
     *
     * @return 注文処理用 Step
     */
    @Bean
    public Step orderProcessingStep() {
        return new StepBuilder("orderProcessingStep", jobRepository)
                .tasklet(orderProcessingTasklet, transactionManager)
                .build();
    }
}
