package com.backend.itjob.profile.mapper;

import com.backend.itjob.profile.dto.request.CompanyUpdateRequest;
import com.backend.itjob.profile.dto.response.CompanyResponse;
import com.backend.itjob.profile.entity.Company;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CompanyMapper {


    CompanyResponse toResponse(Company company);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(@MappingTarget Company target, CompanyUpdateRequest request);
}
