package com.idempay;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.TestExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.yml")
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected CustomUserDetailsService userDetailsService;

    @Autowired
    protected WalletRepository walletRepository;

    @Autowired
    protected TransactionRepository transactionRepository;

    @Autowired
    protected IdempotencyKeyRepository idempotencyKeyRepository;

    @BeforeEach
    public void setUp() {
        // Clear test data before each test
        transactionRepository.deleteAll();
        idempotencyKeyRepository.deleteAll();
        walletRepository.deleteAll();
        userRepository.deleteAll();
    }
}