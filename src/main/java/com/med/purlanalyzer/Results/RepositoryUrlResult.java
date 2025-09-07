package com.med.purlanalyzer.Results;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryUrlResult extends AnalysisResult {
    private final String type = "REPOSITORY_URL";
    private String repositoryUrl;
}
