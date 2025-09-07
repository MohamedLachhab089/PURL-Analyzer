package com.med.purlanalyzer.Response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.med.purlanalyzer.Enums.AnalysisType;
import com.med.purlanalyzer.Enums.RequestType;
import com.med.purlanalyzer.Enums.Status;
import com.med.purlanalyzer.Input.AnalysisInput;
import com.med.purlanalyzer.Input.OverrideTrace;
import com.med.purlanalyzer.Results.AnalysisResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalysisResponse {
    private Instant timeCreated;
    private AnalysisType analysisType;
    private AnalysisInput analysisInput;
    private RequestType requestType;
    private AnalysisResult result;
    private String error;
    private Status status;
    private OverrideTrace overrideTrace;
}
