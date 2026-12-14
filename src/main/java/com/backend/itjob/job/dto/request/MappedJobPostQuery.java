package com.backend.itjob.job.dto.request;

import com.backend.itjob.common.core.base.paging.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class MappedJobPostQuery extends BasePageQuery {
    private static final long serialVersionUID = 1L;

    private boolean haveFilter;
    private List<GroupMappedJobPostFieldFilter> filters;
    private String keyword;
    private String level; // compared case-insensitively: filters send INTERN, the job form stores Intern
    private Long skillId;
    private Long companyId;
    private List<Long> postIds;
    private boolean hasExplicitStatus;
    private String sortBy;
    private String sortDirection;
}
