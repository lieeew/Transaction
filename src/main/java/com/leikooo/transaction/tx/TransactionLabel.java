package com.leikooo.transaction.tx;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 统一事务可读命名 + MDC，便于日志与 {@link org.springframework.transaction.support.TransactionSynchronizationManager#getCurrentTransactionName()} 对照。
 */
@Slf4j
public final class TransactionLabel {

    public static final String MDC_TX_MODE = "txMode";
    public static final String MDC_TX_SCENE = "txScene";
    public static final String MDC_TX_NAME = "txName";

    private TransactionLabel() {
    }

    public static String build(String layer, String propagationOrRole, String scene) {
        return "tx:" + layer + ":" + propagationOrRole + ":scene=" + scene;
    }

    /**
     * 写入 MDC；若当前线程存在 Spring 事务，则同步设置当前事务名称。
     */
    public static void label(String logicalName) {
        MDC.put(MDC_TX_NAME, logicalName);
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            String currentTransactionName = TransactionSynchronizationManager.getCurrentTransactionName();
            if (StringUtils.isNotBlank(currentTransactionName)) {
                log.debug("Current transaction name: {}", currentTransactionName);
                return;
            }
            TransactionSynchronizationManager.setCurrentTransactionName(logicalName);
        }
    }

    public static void putDemoContext(TxDemoMode mode, String scene) {
        if (mode != null) {
            MDC.put(MDC_TX_MODE, mode.name());
        }
        if (scene != null && !scene.isBlank()) {
            MDC.put(MDC_TX_SCENE, scene);
        }
    }

    public static void clearDemoContext() {
        MDC.remove(MDC_TX_MODE);
        MDC.remove(MDC_TX_SCENE);
    }

    public static void clearName() {
        MDC.remove(MDC_TX_NAME);
    }

    public static void clearAll() {
        clearDemoContext();
        clearName();
    }
}
