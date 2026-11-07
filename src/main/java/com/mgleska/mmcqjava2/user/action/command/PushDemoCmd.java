package com.mgleska.mmcqjava2.user.action.command;

import com.mgleska.mmcqjava2.mobilepush.action.command.SendPush;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PushDemoCmd {

    public record ParamDto(
        long phoneNumber,
        @NotNull String message
    ) {}

    private final SendPush sendPush;

    public PushDemoCmd(SendPush sendPush) {
        this.sendPush = sendPush;
    }

    public void handle(ParamDto dto) {
        var result = sendPush.handle(new SendPush.ParamDto("UserPushDemo", 1, dto.phoneNumber(), dto.message()));
        log.info("Push referenceId: {}", result.referenceId());
    }
}
