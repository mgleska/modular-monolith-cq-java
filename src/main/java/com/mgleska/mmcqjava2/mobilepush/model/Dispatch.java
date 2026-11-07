package com.mgleska.mmcqjava2.mobilepush.model;

import com.mgleska.mmcqjava2.mobilepush.support.DispatchStatusEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name = "PushDispatch")
@Table(name = "psh_dispatch")
@Getter
public class Dispatch implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(columnDefinition = "ENUM('WAITING', 'SENT')", nullable = false)
    @Enumerated(EnumType.STRING)
    @Setter
    private DispatchStatusEnum status = DispatchStatusEnum.WAITING;

    @Column(nullable = false)
    @Length(max = 50)
    @Setter
    private String source;

    @Setter
    long sourceId;

    @Setter
    private long phoneNumber;

    @Column(length = 1000, nullable = false)
    @Setter
    private String message;

    @Column(columnDefinition = "TINYINT", nullable = false)
    @Setter
    private int retryCount = 5;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Dispatch() {
        // for Hibernate
    }

    public Dispatch(String source, long sourceId, long phoneNumber, String message) {
        this.source = source;
        this.sourceId = sourceId;
        this.phoneNumber = phoneNumber;
        this.message = message;
    }
}
