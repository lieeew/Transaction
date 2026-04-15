package com.leikooo.transaction.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TransactionStateSnapshot {

    /** 方法上声明的传播级别（由调用方传入，便于与 Spring 实际行为对照） */
    String declaredPropagation;
    boolean synchronizationActive;
    boolean actualTransactionActive;
    String transactionName;
    boolean readOnly;
    boolean rollbackOnly;
    boolean hasSavepoint;
    boolean newTransaction;
}
