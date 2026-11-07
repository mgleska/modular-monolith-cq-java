package com.mgleska.mmcqjava2.mailer.support;

import com.mgleska.mmcqjava2.mailer.model.Dispatch;
import com.mgleska.mmcqjava2.mailer.model.DispatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RabbitReceiverTest {

    @Mock
    private DispatchRepository dispatchRepository;

    @Mock
    private RemoteDeliveryService remoteDeliveryService;

    @InjectMocks
    private RabbitReceiver rabbitReceiver;

    @Test
    void ignoresMessageWhenDispatchNotFound() throws Exception {
        when(dispatchRepository.findById(1L)).thenReturn(Optional.empty());

        rabbitReceiver.processMessage(new DispatchQueueItem(1L));

        verifyNoInteractions(remoteDeliveryService);
        verify(dispatchRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void ignoresMessageWhenDispatchAlreadySent() throws Exception {
        var dispatch = new Dispatch("src", 1L, "a@b.com", "msg");
        dispatch.setStatus(DispatchStatusEnum.SENT);
        when(dispatchRepository.findById(2L)).thenReturn(Optional.of(dispatch));

        rabbitReceiver.processMessage(new DispatchQueueItem(2L));

        verifyNoInteractions(remoteDeliveryService);
        verify(dispatchRepository, never()).save(org.mockito.ArgumentMatchers.any());
        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatusEnum.SENT);
    }

    @Test
    void marksDispatchSentWhenDeliverySucceeds() throws Exception {
        var dispatch = new Dispatch("src", 1L, "a@b.com", "msg");
        when(dispatchRepository.findById(3L)).thenReturn(Optional.of(dispatch));
        when(remoteDeliveryService.deliver("a@b.com", "msg")).thenReturn(true);

        rabbitReceiver.processMessage(new DispatchQueueItem(3L));

        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatusEnum.SENT);
        InOrder order = inOrder(dispatchRepository, remoteDeliveryService);
        order.verify(dispatchRepository).save(dispatch);
        order.verify(remoteDeliveryService).deliver("a@b.com", "msg");
        order.verify(dispatchRepository).save(dispatch);
    }

    @Test
    void throwsRetryExceptionAndLeavesDispatchSendingWhenDeliveryFails() throws Exception {
        var dispatch = new Dispatch("src", 1L, "a@b.com", "msg");
        when(dispatchRepository.findById(4L)).thenReturn(Optional.of(dispatch));
        when(remoteDeliveryService.deliver("a@b.com", "msg")).thenReturn(false);
        var item = new DispatchQueueItem(4L);

        assertThatThrownBy(() -> rabbitReceiver.processMessage(item)).isInstanceOf(RetryException.class);

        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatusEnum.SENDING);
        verify(dispatchRepository).save(dispatch);
    }
}
