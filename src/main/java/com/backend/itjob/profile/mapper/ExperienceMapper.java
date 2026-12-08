package com.backend.itjob.profile.mapper;

import com.backend.itjob.profile.dto.request.candidate.experience.ExperienceCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.experience.ExperienceUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.experience.ExperienceResponse;
import com.backend.itjob.profile.entity.Experience;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ExperienceMapper {

    @Mapping(target = "isCurrent", source = "current")
    Experience toEntity(ExperienceCreateRequest request);

    @Mapping(target = "current", source = "isCurrent")
    ExperienceResponse toResponse(Experience entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "isCurrent", source = "current")
    void updateEntity(@MappingTarget Experience experience, ExperienceUpdateRequest request);
}
