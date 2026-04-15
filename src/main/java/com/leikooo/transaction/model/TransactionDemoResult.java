package com.leikooo.transaction.model;

import java.util.List;

import com.leikooo.transaction.domain.TxRecord;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TransactionDemoResult {

    String scenario;
    TransactionStateSnapshot innerState;
    /** 若在外层事务中调用内层，可附带外层线程上的事务状态（调用前采集） */
    TransactionStateSnapshot outerStateBeforeCall;
    List<TxRecord> recordsAfter;
    String errorMessage;
}
