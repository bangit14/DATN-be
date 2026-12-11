package com.backend.itjob.job.dto.response;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyBasicResponse {

    private Long id;
    private String name;
}