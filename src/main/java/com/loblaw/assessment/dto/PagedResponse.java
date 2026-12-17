package com.loblaw.assessment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PagedResponse<T>(Integer page,
                               @JsonProperty("per_page") Integer perPage,
                               Integer total,
                               @JsonProperty("total_pages") Integer totalPages,
                               java.util.List<T> data) {
}
