package com.med.purlanalyzer.Results;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitSourceLocationResult extends AnalysisResult {
    private final String type = "GIT_SOURCE_LOCATION";
    private String repositoryUrl;
    private String sourceCodeTag;
    private String sourceCodePath;
}
