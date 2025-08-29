package com.sagnikchattaraj.bajajfinserv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FinalSubmissionRequest {
    @JsonProperty("finalQuery")
    private String finalQuery;
}
