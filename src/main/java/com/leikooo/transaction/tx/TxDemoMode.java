package com.leikooo.transaction.tx;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 演示场景：与 {@link com.leikooo.transaction.service.OuterTransactionService} 各入口一一对应。
 */
public enum TxDemoMode {

    REQUIRED_NO_OUTER("REQUIRED，无外层事务：新建事务"),
    REQUIRED_WITH_OUTER("REQUIRED，有外层事务：加入当前事务"),
    SUPPORTS_NO_OUTER("SUPPORTS，无外层：不启用事务（裸奔）"),
    SUPPORTS_WITH_OUTER("SUPPORTS，有外层：使用现有事务"),
    MANDATORY_NO_OUTER("MANDATORY，无外层：抛出异常"),
    MANDATORY_WITH_OUTER("MANDATORY，有外层：在事务中执行"),
    REQUIRES_NEW_COMMIT("REQUIRES_NEW，外层提交：与外层独立/嵌套提交语义演示"),
    REQUIRES_NEW_OUTER_ROLLBACK("REQUIRES_NEW，外层回滚：内层已独立提交应保留"),
    NOT_SUPPORTED_WITH_OUTER("NOT_SUPPORTED，有外层：挂起外层，无事务执行内层"),
    NEVER_WITH_OUTER("NEVER，有外层：检测到事务则报错"),
    NESTED_OUTER_COMMIT("NESTED，子事务失败回滚到 savepoint，外层仍提交");

    private final String title;

    TxDemoMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public static TxDemoMode fromParam(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("mode 不能为空");
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return TxDemoMode.valueOf(normalized);
    }

    public static List<TxDemoMode> all() {
        return Arrays.asList(values());
    }
}
