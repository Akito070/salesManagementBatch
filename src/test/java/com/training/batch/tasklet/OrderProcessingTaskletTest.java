package com.training.batch.tasklet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.training.batch.model.entity.Order;
import com.training.batch.model.entity.Status;
import com.training.batch.repository.BatchHistoryRepository;
import com.training.batch.repository.OrderRepository;
import com.training.batch.repository.StatusRepository;
import com.training.batch.service.OrderProcessingService;

@ExtendWith(MockitoExtension.class)
class OrderProcessingTaskletTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private StatusRepository statusRepository;

    @Mock
    private OrderProcessingService orderProcessingService;

    @Mock
    private BatchHistoryRepository batchHistoryRepository;

    @InjectMocks
    private OrderProcessingTasklet tasklet;

    @Test
    void execute_shouldDelegateOrderProcessingToService() throws Exception {
        Status processingStatus = new Status();
        processingStatus.setStatusCode("PROCESSING");

        Order order = new Order();
        order.setOrderId(10);
        order.setStatus("PROCESSING");

        Page<Order> page = new PageImpl<>(List.of(order));

        when(statusRepository.findByStatusCode("PROCESSING")).thenReturn(Optional.of(processingStatus));
        when(orderRepository.findByStatus(eq("PROCESSING"), any(Pageable.class))).thenReturn(page);
        when(orderProcessingService.processOrder(order)).thenReturn(true);

        RepeatStatus result = tasklet.execute(null, null);

        assertEquals(RepeatStatus.FINISHED, result);
        verify(orderProcessingService, times(1)).processOrder(order);
        verify(batchHistoryRepository, times(1)).save(any());
    }
}
