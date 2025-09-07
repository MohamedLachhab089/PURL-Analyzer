package com.med.purlanalyzer.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MavenPom {
    private String groupId;
    private String artifactId;
    private String version;
    private String url;
    private Scm scm;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Scm {
        private String url;
        private String connection;
        private String developerConnection;
        private String tag;
    }
}
