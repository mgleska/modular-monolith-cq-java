package com.mgleska.mmcqjava2.mobilepush.action.command;

import com.mgleska.mmcqjava2.mobilepush.model.Dispatch;
import com.mgleska.mmcqjava2.mobilepush.model.DispatchRepository;
import com.mgleska.mmcqjava2.mobilepush.support.DispatchStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendPushTest {

    @Mock
    private DispatchRepository dispatchRepository;

    @InjectMocks
    private SendPush sendPush;

    @Test
    void savesWaitingDispatchWithGivenDataAndReturnsItsId() {
        when(dispatchRepository.save(any(Dispatch.class))).thenAnswer(invocation -> {
            Dispatch saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 77L);
            return saved;
        });
        var dto = new SendPush.ParamDto("OfferChanged", 5L, 48123456789L, "Hello");

        var result = sendPush.handle(dto);

        var captor = ArgumentCaptor.forClass(Dispatch.class);
        verify(dispatchRepository).save(captor.capture());
        var dispatch = captor.getValue();
        assertThat(dispatch.getSource()).isEqualTo("OfferChanged");
        assertThat(dispatch.getSourceId()).isEqualTo(5L);
        assertThat(dispatch.getPhoneNumber()).isEqualTo(48123456789L);
        assertThat(dispatch.getMessage()).isEqualTo("Hello");
        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatusEnum.WAITING);
        assertThat(result.referenceId()).isEqualTo(77L);
    }
}
