package com.mgleska.mmcqjava2.user.action.command;

import com.mgleska.mmcqjava2.mailer.action.command.SendMail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailDemoCmdTest {

    @Mock
    private SendMail sendMail;

    @InjectMocks
    private MailDemoCmd mailDemoCmd;

    @Test
    void sendsMailWithDemoSourceAndGivenRecipientAndMessage() {
        when(sendMail.handle(org.mockito.ArgumentMatchers.any())).thenReturn(new SendMail.ResultDto(42L));

        mailDemoCmd.handle(new MailDemoCmd.ParamDto("user@example.com", "Hello"));

        var captor = ArgumentCaptor.forClass(SendMail.ParamDto.class);
        verify(sendMail).handle(captor.capture());
        assertThat(captor.getValue()).isEqualTo(new SendMail.ParamDto("UserMailDemo", 1, "user@example.com", "Hello"));
    }
}
