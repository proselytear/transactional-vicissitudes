package net.proselyte.transactional.config;

import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class TransactionLoggingConfig {

    private TransactionLoggingConfig() {
    }

    public static boolean txActive() {
        return TransactionSynchronizationManager.isActualTransactionActive();
    }
}
