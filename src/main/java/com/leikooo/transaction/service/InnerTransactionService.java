package com.leikooo.transaction.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.leikooo.transaction.domain.TxRecord;
import com.leikooo.transaction.mapper.TxRecordMapper;
import com.leikooo.transaction.model.TransactionStateSnapshot;
import com.leikooo.transaction.service.support.TransactionStateInspector;
import com.leikooo.transaction.tx.TransactionLabel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InnerTransactionService {

    private final TxRecordMapper txRecordMapper;
    private final TransactionStateInspector transactionStateInspector;

    @Transactional(propagation = Propagation.REQUIRED)
    public TransactionStateSnapshot writeRequired(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "REQUIRED", scene));
        insert(scene, "REQUIRED", remark);
        var snap = transactionStateInspector.snapshot("REQUIRED");
        log.debug("inner REQUIRED done scene={} txName={} active={}", scene, snap.getTransactionName(), snap.isActualTransactionActive());
        return snap;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    public TransactionStateSnapshot writeSupports(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "SUPPORTS", scene));
        insert(scene, "SUPPORTS", remark);
        var snap = transactionStateInspector.snapshot("SUPPORTS");
        log.debug("inner SUPPORTS done scene={} txName={} active={}", scene, snap.getTransactionName(), snap.isActualTransactionActive());
        return snap;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TransactionStateSnapshot writeMandatory(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "MANDATORY", scene));
        insert(scene, "MANDATORY", remark);
        var snap = transactionStateInspector.snapshot("MANDATORY");
        log.debug("inner MANDATORY done scene={} txName={}", scene, snap.getTransactionName());
        return snap;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TransactionStateSnapshot writeRequiresNew(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "REQUIRES_NEW", scene));
        insert(scene, "REQUIRES_NEW", remark);
        var snap = transactionStateInspector.snapshot("REQUIRES_NEW");
        log.debug("inner REQUIRES_NEW done scene={} txName={} newTx={}", scene, snap.getTransactionName(), snap.isNewTransaction());
        return snap;
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TransactionStateSnapshot writeNotSupported(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "NOT_SUPPORTED", scene));
        insert(scene, "NOT_SUPPORTED", remark);
        var snap = transactionStateInspector.snapshot("NOT_SUPPORTED");
        log.debug("inner NOT_SUPPORTED done scene={} txName={} active={}", scene, snap.getTransactionName(), snap.isActualTransactionActive());
        return snap;
    }

    @Transactional(propagation = Propagation.NEVER)
    public TransactionStateSnapshot writeNever(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "NEVER", scene));
        insert(scene, "NEVER", remark);
        var snap = transactionStateInspector.snapshot("NEVER");
        log.debug("inner NEVER done scene={} txName={}", scene, snap.getTransactionName());
        return snap;
    }

    @Transactional(propagation = Propagation.NESTED)
    public TransactionStateSnapshot writeNested(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "NESTED", scene));
        insert(scene, "NESTED", remark);
        var snap = transactionStateInspector.snapshot("NESTED");
        log.debug("inner NESTED ok scene={} txName={} savepoint={}", scene, snap.getTransactionName(), snap.isHasSavepoint());
        return snap;
    }

    @Transactional(propagation = Propagation.NESTED)
    public TransactionStateSnapshot writeNestedThenFail(String scene, String remark) {
        TransactionLabel.label(TransactionLabel.build("inner", "NESTED_FAIL", scene));
        insert(scene, "NESTED", remark);
        log.warn("inner NESTED failing scene={} remark={}", scene, remark);
        throw new IllegalStateException("nested rollback demo");
    }

    private void insert(String scene, String propagation, String remark) {
        txRecordMapper.insert(
                TxRecord.builder().scene(scene).propagation(propagation).remark(remark).build());
    }
}
