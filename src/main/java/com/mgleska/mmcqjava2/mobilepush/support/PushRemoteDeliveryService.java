package com.mgleska.mmcqjava2.mobilepush.support;

import com.mgleska.mmcqjava2.shared.annotation.SkipCoverageAkaGenerated;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Slf4j
@SkipCoverageAkaGenerated
public class PushRemoteDeliveryService {

    public record PushListItem(
        long phoneNumber,
        String message
    ) {}

    private final Random random = new Random();

    public boolean deliver(List<PushListItem> list) throws InterruptedException {

        Thread.sleep(4000);

        // simulated fail for 25% of deliveries
        var number = random.nextInt(1, 9);
        if (number <= 2) {
            log.warn(
                "Bulk push failed for numbers: {}",
                list.stream().map(item -> String.valueOf(item.phoneNumber)).collect(Collectors.joining (","))
            );
            return false;
        }

        return true;
    }
}
