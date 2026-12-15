package com.mgleska.mmcqjava2.customer.action.command;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles({"integration-test"})
@Transactional
public class LoginCmdIntegrationTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    LoginCmd sut;

    @Test
    void createsNewCustomerWhenCustomerIdIsZero() {

        var before = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cst_customer",  Integer.class);

        sut.handle(new LoginCmd.ParamDto(0));

        var after = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cst_customer",  Integer.class);

        Objects.requireNonNull(before, "Value of 'before' can not be null"); // for IDE
        assertThat(after).isEqualTo(before + 1);
    }
}
