package com.backend.itjob.job.dto.request;

import com.backend.itjob.common.core.base.paging.BasePageQuery;
import com.backend.itjob.common.core.enums.SortDirectionEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class JobPostPageRequest extends BasePageQuery {
    private static final long serialVersionUID = 1L;

    /**
     * Post field filter: outer list represents OR groups, inner list represents AND conditions
     */
    private List<List<JobPostFieldFilter>> postFieldFilter;

    /**
     * Field to sort by (e.g. createdAt, expiredAt, minSalary, maxSalary, title)
     */
    private String sortBy;

    /**
     * Sorting direction (ASC or DESC)
     */
    private SortDirectionEnum sortDirection;

    /**
     * Quick text keyword across title, description, requirements, position and company name
     */
    private String keyword;

    /**
     * Filter by level, case-insensitive (INTERN matches Intern)
     */
    private String level;

    /**
     * Filter by skill ID
     */
    private Long skillId;

    /**
     * Filter by company ID
     */
    private Long companyId;

    /**
     * Filter by specific job post IDs
     */
    private List<Long> postIds;

    /**
     * Filter by salary range (VND) or negotiable flag
     */
    private Long minSalary;
    private Long maxSalary;
    private Boolean salaryNegotiable;

    /**
     * Filter by industry ID or category keyword
     */
    private Long industryId;
    private String industry;

    public void addAndFilter(JobPostFieldFilter filter) {
        if (filter == null) return;
        if (this.postFieldFilter == null) {
            this.postFieldFilter = new ArrayList<>();
        }
        if (this.postFieldFilter.isEmpty()) {
            this.postFieldFilter.add(new ArrayList<>());
        }
        this.postFieldFilter.get(0).add(filter);
    }
}
