package com.mgleska.mmcqjava2.mobilepush.support;

import com.mgleska.mmcqjava2.mobilepush.model.Dispatch;
import com.mgleska.mmcqjava2.mobilepush.model.DispatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PushSchedulerTest {

    @Mock
    private DispatchRepository dispatchRepository;

    @Mock
    private PushRemoteDeliveryService deliveryService;

    @InjectMocks
    private PushScheduler pushScheduler;

    @Test
    void doesNothingWhenNoDispatchIsReady() throws InterruptedException {
        when(dispatchRepository.findReadyToSend()).thenReturn(List.of());

        pushScheduler.pushMessages();

        verifyNoInteractions(deliveryService);
        verify(dispatchRepository, never()).save(any());
    }

    @Test
    void marksDispatchesAsSentWhenDeliverySucceeds() throws InterruptedException {
        var first = new Dispatch("src", 1L, 111L, "one");
        var second = new Dispatch("src", 2L, 222L, "two");
        when(dispatchRepository.findReadyToSend()).thenReturn(List.of(first, second));
        when(deliveryService.deliver(any())).thenReturn(true);

        pushScheduler.pushMessages();

        verify(deliveryService).deliver(List.of(
            new PushRemoteDeliveryService.PushListItem(111L, "one"),
            new PushRemoteDeliveryService.PushListItem(222L, "two")
        ));
        assertThat(first.getStatus()).isEqualTo(DispatchStatusEnum.SENT);
        assertThat(second.getStatus()).isEqualTo(DispatchStatusEnum.SENT);
        assertThat(first.getRetryCount()).isEqualTo(5);
        verify(dispatchRepository).save(first);
        verify(dispatchRepository).save(second);
    }

    @Test
    void decrementsRetryCountAndKeepsStatusWhenDeliveryFails() throws InterruptedException {
        var first = new Dispatch("src", 1L, 111L, "one");
        var second = new Dispatch("src", 2L, 222L, "two");
        when(dispatchRepository.findReadyToSend()).thenReturn(List.of(first, second));
        when(deliveryService.deliver(any())).thenReturn(false);

        pushScheduler.pushMessages();

        assertThat(first.getRetryCount()).isEqualTo(4);
        assertThat(second.getRetryCount()).isEqualTo(4);
        assertThat(first.getStatus()).isEqualTo(DispatchStatusEnum.WAITING);
        assertThat(second.getStatus()).isEqualTo(DispatchStatusEnum.WAITING);
        verify(dispatchRepository).save(first);
        verify(dispatchRepository).save(second);
    }
}
