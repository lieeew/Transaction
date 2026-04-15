package com.leikooo.transaction.service.support;

import org.springframework.stereotype.Component;
import org.springframework.transaction.NoTransactionException;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.leikooo.transaction.model.TransactionStateSnapshot;

@Component
public class TransactionStateInspector {

    public TransactionStateSnapshot snapshot(String declaredPropagation) {
        boolean sync = TransactionSynchronizationManager.isSynchronizationActive();
        boolean actual = TransactionSynchronizationManager.isActualTransactionActive();
        String name = TransactionSynchronizationManager.getCurrentTransactionName();
        boolean readOnly = TransactionSynchronizationManager.isCurrentTransactionReadOnly();

        boolean rollbackOnly = false;
        boolean hasSavepoint = false;
        boolean newTransaction = false;
        try {
            var status = TransactionAspectSupport.currentTransactionStatus();
            rollbackOnly = status.isRollbackOnly();
            hasSavepoint = status.hasSavepoint();
            newTransaction = status.isNewTransaction();
        } catch (NoTransactionException ignored) {
            // 非 @Transactional 管理的事务或无线程绑定事务信息
        }

        return TransactionStateSnapshot.builder()
                .declaredPropagation(declaredPropagation)
                .synchronizationActive(sync)
                .actualTransactionActive(actual)
                .transactionName(name)
                .readOnly(readOnly)
                .rollbackOnly(rollbackOnly)
                .hasSavepoint(hasSavepoint)
                .newTransaction(newTransaction)
                .build();
    }
}
