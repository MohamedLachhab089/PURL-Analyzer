package com.med.purlanalyzer.Results;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ProjectUrlResult.class, name = "PROJECT_URL"),
        @JsonSubTypes.Type(value = RepositoryUrlResult.class, name = "REPOSITORY_URL"),
        @JsonSubTypes.Type(value = GitSourceLocationResult.class, name = "GIT_SOURCE_LOCATION")
})
public abstract class AnalysisResult {
    public abstract String getType();
}
