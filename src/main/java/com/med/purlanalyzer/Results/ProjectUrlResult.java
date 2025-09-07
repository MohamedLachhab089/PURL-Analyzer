package com.med.purlanalyzer.Results;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectUrlResult extends AnalysisResult {
    private final String type = "PROJECT_URL";
    private String projectUrl;
}
