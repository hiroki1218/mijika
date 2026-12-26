package io.github.hiroki1218.mijika.mapper;

import io.github.hiroki1218.mijika.entity.AccessLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccessLogMapper {
    void insert(AccessLog accessLog);
}
