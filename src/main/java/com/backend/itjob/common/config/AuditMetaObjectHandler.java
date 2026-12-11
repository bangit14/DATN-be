package com.backend.itjob.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        TableInfo tableInfo = findTableInfo(metaObject);
        if (tableInfo == null || !tableInfo.isWithInsertFill()) {
            return;
        }
        Instant nowInstant = Instant.now();
        OffsetDateTime nowOffset = OffsetDateTime.now();
        for (TableFieldInfo field : tableInfo.getFieldList()) {
            if (field.isWithInsertFill()) {
                fillIfNull(metaObject, field.getProperty(), nowInstant, nowOffset);
            }
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        TableInfo tableInfo = findTableInfo(metaObject);
        if (tableInfo == null || !tableInfo.isWithUpdateFill()) {
            return;
        }
        Instant nowInstant = Instant.now();
        OffsetDateTime nowOffset = OffsetDateTime.now();
        for (TableFieldInfo field : tableInfo.getFieldList()) {
            if (field.isWithUpdateFill()) {
                overwriteTime(metaObject, field.getProperty(), nowInstant, nowOffset);
            }
        }
    }

    private void fillIfNull(MetaObject metaObject, String fieldName, Instant nowInstant, OffsetDateTime nowOffset) {
        if (!metaObject.hasSetter(fieldName) || metaObject.getValue(fieldName) != null) {
            return;
        }
        Class<?> type = metaObject.getSetterType(fieldName);
        if (Instant.class.isAssignableFrom(type)) {
            metaObject.setValue(fieldName, nowInstant);
        } else if (OffsetDateTime.class.isAssignableFrom(type)) {
            metaObject.setValue(fieldName, nowOffset);
        }
    }

    private void overwriteTime(MetaObject metaObject, String fieldName, Instant nowInstant, OffsetDateTime nowOffset) {
        if (!metaObject.hasSetter(fieldName)) {
            return;
        }
        Class<?> type = metaObject.getSetterType(fieldName);
        if (Instant.class.isAssignableFrom(type)) {
            metaObject.setValue(fieldName, nowInstant);
        } else if (OffsetDateTime.class.isAssignableFrom(type)) {
            metaObject.setValue(fieldName, nowOffset);
        }
    }
}
