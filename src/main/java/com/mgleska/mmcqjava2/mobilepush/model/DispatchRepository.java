package com.mgleska.mmcqjava2.mobilepush.model;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("pushDispatchRepository")
public interface DispatchRepository extends CrudRepository<Dispatch, Long> {

    String SKIP_LOCKED = "-2";
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = SKIP_LOCKED))
    @Query("SELECT t FROM PushDispatch t WHERE t.status = 'WAITING' AND t.retryCount > 0 LIMIT 3")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Dispatch> findReadyToSend();
}
