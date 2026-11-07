package com.mgleska.mmcqjava2.mobilepush.support;

import com.mgleska.mmcqjava2.mobilepush.model.DispatchRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@ConditionalOnWebApplication
@Slf4j
public class PushScheduler {

    private final DispatchRepository dispatchRepository;
    private final PushRemoteDeliveryService deliveryService;

    public PushScheduler(DispatchRepository dispatchRepository, PushRemoteDeliveryService deliveryService) {
        this.dispatchRepository = dispatchRepository;
        this.deliveryService = deliveryService;
    }

    @Scheduled(fixedRate = 3000, initialDelay = 2000)
    @Async
    @Transactional
    public void pushMessages() throws InterruptedException {

        var list = dispatchRepository.findReadyToSend();
        if (list.isEmpty()) return;

        log.info(
            "Push delivery for refIds: {}",
            list.stream().map(item -> String.valueOf(item.getId())).collect(Collectors.joining (","))
        );

        var params = list.stream().map(item -> new PushRemoteDeliveryService.PushListItem(item.getPhoneNumber(), item.getMessage())).toList();
        var delivered = deliveryService.deliver(params);

        if (delivered) {
            for(var item : list) {
                item.setStatus(DispatchStatusEnum.SENT);
                dispatchRepository.save(item);
            }
        }
        else {
            log.warn(
                "Failed push delivery for refIds: {}",
                list.stream().map(item -> String.valueOf(item.getId())).collect(Collectors.joining (","))
            );
            for(var item : list) {
                item.setRetryCount(item.getRetryCount() - 1);
                dispatchRepository.save(item);
            }
        }
    }
}
