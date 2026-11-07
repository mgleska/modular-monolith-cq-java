package com.mgleska.mmcqjava2.mailer.action.command;

import com.mgleska.mmcqjava2.mailer.model.Dispatch;
import com.mgleska.mmcqjava2.mailer.model.DispatchRepository;
import com.mgleska.mmcqjava2.mailer.support.DispatchQueueItem;
import com.mgleska.mmcqjava2.mailer.support.DispatchStatusEnum;
import com.mgleska.mmcqjava2.mailer.support.RabbitConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendMailTest {

    @Mock
    private DispatchRepository dispatchRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private SendMail sendMail;

    private void stubSaveAssigningId(long id) {
        when(dispatchRepository.save(any(Dispatch.class))).thenAnswer(invocation -> {
            Dispatch saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", id);
            return saved;
        });
    }

    @Test
    void savesDispatchPublishesItToQueueAndReturnsReferenceId() {
        stubSaveAssigningId(55L);
        var dto = new SendMail.ParamDto("Src", 3L, "a@b.com", "Hi");

        var result = sendMail.handle(dto);

        var dispatchCaptor = ArgumentCaptor.forClass(Dispatch.class);
        verify(dispatchRepository).save(dispatchCaptor.capture());
        var dispatch = dispatchCaptor.getValue();
        assertThat(dispatch.getSource()).isEqualTo("Src");
        assertThat(dispatch.getSourceId()).isEqualTo(3L);
        assertThat(dispatch.getRecipient()).isEqualTo("a@b.com");
        assertThat(dispatch.getMessage()).isEqualTo("Hi");
        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatusEnum.QUEUE);

        verify(rabbitTemplate).convertAndSend(
            RabbitConfig.EXCHANGE_NAME, RabbitConfig.ROUTING_KEY, new DispatchQueueItem(55L)
        );
        assertThat(result.referenceId()).isEqualTo(55L);
    }

    @Test
    void stillReturnsReferenceIdWhenQueueIsUnavailable() {
        stubSaveAssigningId(56L);
        doThrow(new AmqpConnectException(new RuntimeException("down")))
            .when(rabbitTemplate).convertAndSend(any(String.class), any(String.class), any(Object.class));
        var dto = new SendMail.ParamDto("Src", 4L, "c@d.com", "Yo");

        var result = sendMail.handle(dto);

        verify(dispatchRepository).save(any(Dispatch.class));
        assertThat(result.referenceId()).isEqualTo(56L);
    }
}
