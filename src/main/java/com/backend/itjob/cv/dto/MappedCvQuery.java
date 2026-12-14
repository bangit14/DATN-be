package com.backend.itjob.cv.dto;

import com.backend.itjob.common.core.base.paging.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class MappedCvQuery extends BasePageQuery {
    private static final long serialVersionUID = 1L;

    private boolean haveFilter;
    private List<GroupMappedCvFieldFilter> filters;
    private String keyword;
    private Long candidateUserId;
    private Boolean isDefault;
    private String nlpStatus;
    private String educationLevel;

    /** Skill name or word in the CV / profile skills. */
    private String skill;

    /** Part of the candidate's address, e.g. a city. */
    private String location;
    private Double yearsTotalMin;
    private Double yearsTotalMax;
    private List<Long> cvIds;
    private String sortBy;
    private String sortDirection;
}
