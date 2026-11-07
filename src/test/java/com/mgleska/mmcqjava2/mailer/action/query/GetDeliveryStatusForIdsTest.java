package com.mgleska.mmcqjava2.mailer.action.query;

import com.mgleska.mmcqjava2.mailer.action.enums.DeliveryStatusEnum;
import com.mgleska.mmcqjava2.mailer.model.DispatchRepository;
import com.mgleska.mmcqjava2.mailer.support.DispatchStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetDeliveryStatusForIdsTest {

    @Mock
    private DispatchRepository dispatchRepository;

    @InjectMocks
    private GetDeliveryStatusForIds getDeliveryStatusForIds;

    @Test
    void returnsEmptyMapWhenNothingFound() {
        var ids = List.of(1L, 2L);
        when(dispatchRepository.findByIds(ids)).thenReturn(List.of());

        var result = getDeliveryStatusForIds.handle(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void mapsSentToDeliveredAndOtherStatusesToInProgress() {
        var ids = List.of(1L, 2L, 3L, 4L);
        when(dispatchRepository.findByIds(ids)).thenReturn(List.of(
            new DispatchRepository.IdStatusDto(1L, DispatchStatusEnum.SENT),
            new DispatchRepository.IdStatusDto(2L, DispatchStatusEnum.QUEUE),
            new DispatchRepository.IdStatusDto(3L, DispatchStatusEnum.SENDING)
        ));

        var result = getDeliveryStatusForIds.handle(ids);

        assertThat(result)
            .hasSize(3)
            .containsEntry(1L, DeliveryStatusEnum.DELIVERED)
            .containsEntry(2L, DeliveryStatusEnum.IN_PROGRESS)
            .containsEntry(3L, DeliveryStatusEnum.IN_PROGRESS)
            .doesNotContainKey(4L);
    }
}
