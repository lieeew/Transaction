package com.leikooo.transaction.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leikooo.transaction.tx.TransactionLabel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 单独 Bean，避免 {@code OuterTransactionService} 同类自调用导致事务代理不生效。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RequiresNewRollbackCoordinator {

    private final InnerTransactionService innerTransactionService;

    @Transactional(rollbackFor = Exception.class)
    public void runRequiresNewThenFailOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRES_NEW_COORD", scene));
        log.debug("coordinator outer tx start scene={}", scene);
        innerTransactionService.writeRequiresNew(scene, "inner-commits");
        log.warn("coordinator forcing outer rollback scene={}", scene);
        throw new IllegalStateException("rollback outer only");
    }
}
