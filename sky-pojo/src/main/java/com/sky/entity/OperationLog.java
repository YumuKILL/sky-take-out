package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog implements Serializable {

    private Long id;
    private Long operatorId;
    private String operatorName;
    private String module;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private Integer success;
    private String errorMsg;
    private Long costMs;
    private LocalDateTime createTime;
}