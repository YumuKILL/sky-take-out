package com.sky.mapper;

import com.sky.entity.OperationLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper {

    @Insert("insert into operation_log(operator_id, operator_name, module, operation, method, params, ip, success, error_msg, cost_ms, create_time) " +
            "values(#{operatorId}, #{operatorName}, #{module}, #{operation}, #{method}, #{params}, #{ip}, #{success}, #{errorMsg}, #{costMs}, #{createTime})")
    void insert(OperationLog log);
}