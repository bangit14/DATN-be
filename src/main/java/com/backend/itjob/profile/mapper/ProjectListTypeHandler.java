package com.backend.itjob.profile.mapper;

import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import com.backend.itjob.profile.entity.Project;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

/**
 * Kept outside mybatis-plus.type-handlers-package so it is not registered globally for Object.
 * JacksonTypeHandler only knows the raw List type, so projects came back as LinkedHashMaps; read them as Project.
 */
public class ProjectListTypeHandler extends PostgresJsonbTypeHandler {

    public ProjectListTypeHandler(Class<?> type) {
        super(type);
    }

    @Override
    protected Object parse(String json) {
        try {
            return getObjectMapper().readValue(json, new TypeReference<List<Project>>() {
            });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Invalid projects JSON", e);
        }
    }
}
