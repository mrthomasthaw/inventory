package com.mrthaw.inventory_backend;

import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import com.mrthaw.inventory_backend.inventory.stock_balance.repo.StockBalanceRepo;
import com.mrthaw.inventory_backend.inventory.stock_balance.service.StockBalanceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

//@Transactional
@SpringBootTest
public class StockBalanceTest {

    @Autowired
    private StockBalanceRepo stockBalanceRepo;

    @Autowired
    private StockBalanceService stockBalanceService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void concurrentTest() {
        List<StockBalance> stocks = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(3L, Arrays.asList(5L));

        for(StockBalance stockBalance : stocks){
            System.out.println(stockBalance);
        }

        ExecutorService executorService = Executors.newFixedThreadPool(2);


        for(int i = 0; i < 2; i++){
            transactionTemplate.execute((status)-> {
                executorService.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + ".... running .....");
                    stockBalanceService.updateStockBalanceAvailableQty(3L, List.of(
                            new GoodsReceivedEventItem(5L, null, BigDecimal.valueOf(10))
                    ));
                });

                return "okay";
            });

        }

        for(StockBalance stockBalance : stocks){
            assertThat(stockBalance.getAvailableQty()).isEqualTo(35);
        }

        executorService.shutdown();

        try{
            boolean await = executorService.awaitTermination(60L, TimeUnit.SECONDS);
        }
        catch (InterruptedException e){
            e.printStackTrace();
        }

    }
}
