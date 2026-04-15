package com.leikooo.transaction.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leikooo.transaction.domain.TxRecord;
import com.leikooo.transaction.mapper.TxRecordMapper;
import com.leikooo.transaction.model.TransactionDemoResult;
import com.leikooo.transaction.model.TransactionStateSnapshot;
import com.leikooo.transaction.service.support.TransactionStateInspector;
import com.leikooo.transaction.tx.TransactionLabel;
import com.leikooo.transaction.tx.TxDemoMode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OuterTransactionService {

    private final InnerTransactionService innerTransactionService;
    private final RequiresNewRollbackCoordinator requiresNewRollbackCoordinator;
    private final TxRecordMapper txRecordMapper;
    private final TransactionStateInspector transactionStateInspector;

    /** 无外层事务：REQUIRED 会新建事务 */
    public TransactionDemoResult requiredWithoutOuter(String scene) {
        log.debug("outer REQUIRED_without_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("NONE");
        TransactionStateSnapshot inner = innerTransactionService.writeRequired(scene, "no-outer");
        log.debug("outer REQUIRED_without_outer done scene={} innerTx={}", scene, inner.getTransactionName());
        return result(scene, "REQUIRED_without_outer", inner, outerBefore, null);
    }

    /** 有外层事务：REQUIRED 加入当前事务 */
    @Transactional
    public TransactionDemoResult requiredWithOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer REQUIRED_with_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        TransactionStateSnapshot inner = innerTransactionService.writeRequired(scene, "with-outer");
        log.debug("outer REQUIRED_with_outer done scene={} outerTx={} innerNewTx={}", scene, outerBefore.getTransactionName(), inner.isNewTransaction());
        return result(scene, "REQUIRED_with_outer", inner, outerBefore, null);
    }

    /** 无外层：SUPPORTS 不启事务 */
    public TransactionDemoResult supportsWithoutOuter(String scene) {
        log.debug("outer SUPPORTS_without_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("NONE");
        TransactionStateSnapshot inner = innerTransactionService.writeSupports(scene, "no-outer");
        return result(scene, "SUPPORTS_without_outer", inner, outerBefore, null);
    }

    /** 有外层：SUPPORTS 使用现有事务 */
    @Transactional
    public TransactionDemoResult supportsWithOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer SUPPORTS_with_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        TransactionStateSnapshot inner = innerTransactionService.writeSupports(scene, "with-outer");
        return result(scene, "SUPPORTS_with_outer", inner, outerBefore, null);
    }

    /** 无外层：MANDATORY 抛异常 */
    public TransactionDemoResult mandatoryWithoutOuter(String scene) {
        log.debug("outer MANDATORY_without_outer scene={}", scene);
        try {
            innerTransactionService.writeMandatory(scene, "should-fail");
            return result(scene, "MANDATORY_without_outer", null,
                    transactionStateInspector.snapshot("NONE"), "expected exception not thrown");
        } catch (Exception e) {
            log.warn("outer MANDATORY_without_outer expected failure scene={} msg={}", scene, e.toString());
            return TransactionDemoResult.builder()
                    .scenario("MANDATORY_without_outer")
                    .innerState(null)
                    .outerStateBeforeCall(transactionStateInspector.snapshot("NONE"))
                    .recordsAfter(txRecordMapper.selectByScene(scene))
                    .errorMessage(e.getClass().getSimpleName() + ": " + e.getMessage())
                    .build();
        }
    }

    /** 有外层：MANDATORY 正常 */
    @Transactional
    public TransactionDemoResult mandatoryWithOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer MANDATORY_with_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        TransactionStateSnapshot inner = innerTransactionService.writeMandatory(scene, "with-outer");
        return result(scene, "MANDATORY_with_outer", inner, outerBefore, null);
    }

    /**
     * 外层回滚，内层 REQUIRES_NEW 应已独立提交（通过独立 Bean 触发代理）。
     */
    public TransactionDemoResult requiresNewOuterRollback(String scene) {
        log.debug("outer REQUIRES_NEW_outer_rollback scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("NONE");
        try {
            requiresNewRollbackCoordinator.runRequiresNewThenFailOuter(scene);
            return result(scene, "REQUIRES_NEW_outer_rollback", null, outerBefore, "expected exception not thrown");
        } catch (IllegalStateException e) {
            log.warn("outer REQUIRES_NEW_outer_rollback caught scene={} msg={}", scene, e.getMessage());
            return TransactionDemoResult.builder()
                    .scenario("REQUIRES_NEW_outer_rollback")
                    .innerState(null)
                    .outerStateBeforeCall(outerBefore)
                    .recordsAfter(txRecordMapper.selectByScene(scene))
                    .errorMessage(e.getClass().getSimpleName() + ": " + e.getMessage())
                    .build();
        }
    }

    /** 外层成功，内层 REQUIRES_NEW */
    @Transactional
    public TransactionDemoResult requiresNewOuterCommit(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer REQUIRES_NEW_with_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        TransactionStateSnapshot inner = innerTransactionService.writeRequiresNew(scene, "inner");
        innerTransactionService.writeRequired(scene, "same-outer-tx");
        return result(scene, "REQUIRES_NEW_with_outer", inner, outerBefore, null);
    }

    /** 有外层：NOT_SUPPORTED 挂起外层并无事务执行 */
    @Transactional
    public TransactionDemoResult notSupportedWithOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer NOT_SUPPORTED_with_outer scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        TransactionStateSnapshot inner = innerTransactionService.writeNotSupported(scene, "suspended");
        innerTransactionService.writeRequired(scene, "resume-outer");
        return result(scene, "NOT_SUPPORTED_with_outer", inner, outerBefore, null);
    }

    /** 有外层：NEVER 抛错 */
    @Transactional
    public TransactionDemoResult neverWithOuter(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer NEVER_with_outer scene={}", scene);
        try {
            innerTransactionService.writeNever(scene, "should-fail");
            return result(scene, "NEVER_with_outer", null,
                    transactionStateInspector.snapshot("REQUIRED_outer"), "expected exception not thrown");
        } catch (Exception e) {
            log.warn("outer NEVER_with_outer expected failure scene={} msg={}", scene, e.toString());
            return TransactionDemoResult.builder()
                    .scenario("NEVER_with_outer")
                    .innerState(null)
                    .outerStateBeforeCall(transactionStateInspector.snapshot("REQUIRED_outer"))
                    .recordsAfter(txRecordMapper.selectByScene(scene))
                    .errorMessage(e.getClass().getSimpleName() + ": " + e.getMessage())
                    .build();
        }
    }

    /**
     * NESTED 子事务失败回滚到 savepoint，外层仍提交。
     */
    @Transactional
    public TransactionDemoResult nestedOuterCommit(String scene) {
        TransactionLabel.label(TransactionLabel.build("outer", "REQUIRED", scene));
        log.debug("outer NESTED_outer_commit scene={}", scene);
        TransactionStateSnapshot outerBefore = transactionStateInspector.snapshot("REQUIRED_outer");
        innerTransactionService.writeRequired(scene, "before-nested");
        try {
            innerTransactionService.writeNestedThenFail(scene, "nested-fail");
        } catch (IllegalStateException ignored) {
            log.debug("outer NESTED_outer_commit swallowed nested fail scene={}", scene);
        }
        TransactionStateSnapshot nestedOk = innerTransactionService.writeNested(scene, "nested-ok");
        return result(scene, "NESTED_outer_commit", nestedOk, outerBefore, null);
    }

    public void cleanupScene(String scene) {
        txRecordMapper.deleteByScene(scene);
    }

    public List<TxRecord> listByScene(String scene) {
        return txRecordMapper.selectByScene(scene);
    }

    public TransactionDemoResult run(TxDemoMode mode, String scene) {
        return switch (mode) {
            case REQUIRED_NO_OUTER -> requiredWithoutOuter(scene);
            case REQUIRED_WITH_OUTER -> requiredWithOuter(scene);
            case SUPPORTS_NO_OUTER -> supportsWithoutOuter(scene);
            case SUPPORTS_WITH_OUTER -> supportsWithOuter(scene);
            case MANDATORY_NO_OUTER -> mandatoryWithoutOuter(scene);
            case MANDATORY_WITH_OUTER -> mandatoryWithOuter(scene);
            case REQUIRES_NEW_COMMIT -> requiresNewOuterCommit(scene);
            case REQUIRES_NEW_OUTER_ROLLBACK -> requiresNewOuterRollback(scene);
            case NOT_SUPPORTED_WITH_OUTER -> notSupportedWithOuter(scene);
            case NEVER_WITH_OUTER -> neverWithOuter(scene);
            case NESTED_OUTER_COMMIT -> nestedOuterCommit(scene);
        };
    }

    private TransactionDemoResult result(
            String scene,
            String scenario,
            TransactionStateSnapshot inner,
            TransactionStateSnapshot outerBefore,
            String error) {
        return TransactionDemoResult.builder()
                .scenario(scenario)
                .innerState(inner)
                .outerStateBeforeCall(outerBefore)
                .recordsAfter(txRecordMapper.selectByScene(scene))
                .errorMessage(error)
                .build();
    }
}
