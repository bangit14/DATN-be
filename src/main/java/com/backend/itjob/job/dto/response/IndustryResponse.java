package com.backend.itjob.job.dto.response;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryResponse {
    private Long id;
    private String name;
    private String slug;
}
