package com.mgleska.mmcqjava2.customer.action.command;

import com.mgleska.mmcqjava2.customer.support.CustomerAuthenticationToken;
import com.mgleska.mmcqjava2.store.action.query.CheckStoreExistsQry;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles({"integration-test"})
@Transactional
public class ChangeStoreCmdIntegrationTest {

    private static final int STORE_ID = 2;
    private static final int NEW_STORE_ID = 5;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private CheckStoreExistsQry checkStoreExistsQry;

    @Autowired
    ChangeStoreCmd sut;

    @Test
    void updatesSelectedStoreAndReturnsNewToken() {

        when(checkStoreExistsQry.check(NEW_STORE_ID)).thenReturn(true);

        var keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO cst_customer (selected_store, status, name, created_at, updated_at) VALUES (:store, 'ACTIVE', 'name', NOW(), NOW())")
            .param("store", STORE_ID)
            .update(keyHolder, "id");
        var customerId  = Objects.requireNonNull(keyHolder.getKey()).intValue();

        authenticateAs(customerId, STORE_ID);

        sut.handle(new ChangeStoreCmd.ParamDto(NEW_STORE_ID));

        entityManager.flush();
        var storeId = jdbcClient.sql("SELECT c.selected_store FROM cst_customer c WHERE id = :id")
            .param("id", customerId)
            .query(Integer.class)
            .single();

        assertThat(storeId).isEqualTo(NEW_STORE_ID);
    }

    private void authenticateAs(int customerId, @SuppressWarnings("SameParameterValue") int storeId) {
        SecurityContextHolder.getContext().setAuthentication(new CustomerAuthenticationToken(customerId, storeId));
    }
}
