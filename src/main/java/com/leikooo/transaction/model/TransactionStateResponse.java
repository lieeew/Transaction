package com.leikooo.transaction.model;

import java.util.List;

import com.leikooo.transaction.domain.TxRecord;
import com.leikooo.transaction.tx.TxDemoMode;

/**
 * HTTP 返回体：演示模式、事务状态快照、落库记录。
 */
public record TransactionStateResponse(
        String demoMode,
        String demoModeTitle,
        String httpPath,
        String scenario,
        TransactionStateSnapshot innerState,
        TransactionStateSnapshot outerStateBeforeCall,
        List<TxRecord> recordsAfter,
        String errorMessage) {

    public static TransactionStateResponse of(
            TxDemoMode demoMode, String httpPath, TransactionDemoResult result) {
        return new TransactionStateResponse(
                demoMode.name(),
                demoMode.getTitle(),
                httpPath,
                result.getScenario(),
                result.getInnerState(),
                result.getOuterStateBeforeCall(),
                result.getRecordsAfter(),
                result.getErrorMessage());
    }
}
