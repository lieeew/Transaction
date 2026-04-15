package com.leikooo.transaction.web;

import com.leikooo.transaction.tx.TxDemoMode;

public record TxModeInfo(String code, String title) {

    public static TxModeInfo from(TxDemoMode mode) {
        return new TxModeInfo(mode.name(), mode.getTitle());
    }
}
