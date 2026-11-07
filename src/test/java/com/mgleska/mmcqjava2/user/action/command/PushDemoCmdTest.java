package com.mgleska.mmcqjava2.user.action.command;

import com.mgleska.mmcqjava2.mobilepush.action.command.SendPush;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PushDemoCmdTest {

    @Mock
    private SendPush sendPush;

    private PushDemoCmd sut;

    @BeforeEach()
    void setup() {
        sut =  new PushDemoCmd(sendPush);
    }

    @Test
    void handle() {
        when(sendPush.handle(new SendPush.ParamDto("UserPushDemo", 1, 123123, "hello")))
            .thenReturn(new SendPush.ResultDto(10));

        sut.handle(new PushDemoCmd.ParamDto(123123, "hello"));

        verify(sendPush).handle(new SendPush.ParamDto("UserPushDemo", 1, 123123, "hello"));
    }
}
