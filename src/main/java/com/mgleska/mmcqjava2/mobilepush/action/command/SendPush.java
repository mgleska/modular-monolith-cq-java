package com.mgleska.mmcqjava2.mobilepush.action.command;

import com.mgleska.mmcqjava2.mobilepush.model.Dispatch;
import com.mgleska.mmcqjava2.mobilepush.model.DispatchRepository;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;

@Service
public class SendPush {

    public record ParamDto(
        @Size(min = 1, max = 50)
        String source,
        long sourceId,
        long phoneNumber,
        @Size(min = 1, max = 1000)
        String message
    ) {}

    public record ResultDto(
        long referenceId
    ) {}

    private final DispatchRepository dispatchRepository;

    public SendPush(DispatchRepository dispatchRepository) {
        this.dispatchRepository = dispatchRepository;
    }

    public ResultDto handle(ParamDto dto) {

        var dispatch = new Dispatch(dto.source(), dto.sourceId(), dto.phoneNumber(), dto.message());
        dispatchRepository.save(dispatch);

        return new ResultDto(dispatch.getId());
    }
}
