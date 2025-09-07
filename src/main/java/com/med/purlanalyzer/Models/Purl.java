package com.med.purlanalyzer.Models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Purl {
    private String scheme;
    private String type;
    private String namespace;
    private String name;
    private String version;
    private String qualifiers;
    private String subpath;

    public String getGroupId() {
        return namespace;
    }

    public String getArtifactId() {
        return name;
    }

    public static Purl parse(String purl) {
        if (purl == null || !purl.startsWith("pkg:")) {
            throw new IllegalArgumentException("Invalid PURL format");
        }

        String withoutScheme = purl.substring(4);
        String[] parts = withoutScheme.split("/", 2);

        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid PURL format");
        }

        String type = parts[0].split("\\?")[0].split("#")[0];
        String remainder = parts[1];

        // Handle namespace and name
        String[] pathParts = remainder.split("@");
        String path = pathParts[0];
        String version = pathParts.length > 1 ? pathParts[1].split("\\?")[0].split("#")[0] : null;

        // Split namespace/name
        int lastSlash = path.lastIndexOf('/');
        String namespace = lastSlash > 0 ? path.substring(0, lastSlash) : null;
        String name = lastSlash > 0 ? path.substring(lastSlash + 1) : path;

        return Purl.builder()
                .scheme("pkg")
                .type(type)
                .namespace(namespace)
                .name(name)
                .version(version)
                .build();
    }
}
