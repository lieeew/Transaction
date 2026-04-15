package com.leikooo.transaction.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.leikooo.transaction.domain.TxRecord;

@Mapper
public interface TxRecordMapper {

    int insert(TxRecord record);

    List<TxRecord> selectByScene(@Param("scene") String scene);

    int deleteByScene(@Param("scene") String scene);

    long countByScene(@Param("scene") String scene);
}
