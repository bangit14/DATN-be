package com.backend.itjob.profile.dto.response;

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