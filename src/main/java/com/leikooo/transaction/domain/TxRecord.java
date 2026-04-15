package com.leikooo.transaction.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TxRecord {

    private Long id;
    private String scene;
    private String propagation;
    private String remark;
    private LocalDateTime createdAt;
}
