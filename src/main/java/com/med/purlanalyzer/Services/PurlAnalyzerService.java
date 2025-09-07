package com.med.purlanalyzer.Services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.med.purlanalyzer.Enums.AnalysisType;
import com.med.purlanalyzer.Enums.RequestType;
import com.med.purlanalyzer.Enums.Status;
import com.med.purlanalyzer.Input.AnalysisInput;
import com.med.purlanalyzer.Input.OverrideTrace;
import com.med.purlanalyzer.Models.MavenPom;
import com.med.purlanalyzer.Models.Purl;
import com.med.purlanalyzer.Response.AnalysisResponse;
import com.med.purlanalyzer.Results.GitSourceLocationResult;
import com.med.purlanalyzer.Results.ProjectUrlResult;
import com.med.purlanalyzer.Results.RepositoryUrlResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurlAnalyzerService {
    private final RestTemplate restTemplate;
    private final XmlMapper xmlMapper = new XmlMapper();

    private static final String MAVEN_CENTRAL_BASE = "https://repo1.maven.org/maven2";
    private static final Pattern GITHUB_PATTERN = Pattern.compile("github\\.com[/:]([^/]+)/([^/.]+)");
    private static final Pattern VERSION_TAG_PATTERN = Pattern.compile("v?\\d+\\.\\d+(\\.\\d+)?(-.*)?");

    public List<AnalysisResponse> analyzePurl(String purlString) {
        List<AnalysisResponse> responses = new ArrayList<>();

        try {
            Purl purl = Purl.parse(purlString);

            if (!"maven".equals(purl.getType())) {
                throw new IllegalArgumentException("Only Maven PURLs are supported");
            }

            MavenPom pom = fetchPomFromMavenCentral(purl);

            // Analyze Project URL
            responses.add(analyzeProjectUrl(purl, pom));

            // Analyze Repository URL
            responses.add(analyzeRepositoryUrl(purl, pom));

            // Analyze Source Location
            responses.add(analyzeSourceLocation(purl, pom));

        } catch (Exception e) {
            log.error("Error analyzing PURL: {}", purlString, e);
            responses.add(createErrorResponse(purlString, e.getMessage()));
        }

        return responses;
    }

    private MavenPom fetchPomFromMavenCentral(Purl purl) {
        String pomUrl = buildPomUrl(purl);
        log.info("Fetching POM from: {}", pomUrl);

        try {
            String pomXml = restTemplate.getForObject(pomUrl, String.class);
            return parsePom(pomXml);
        } catch (RestClientException e) {
            log.error("Failed to fetch POM from Maven Central: {}", pomUrl, e);
            throw new RuntimeException("Failed to fetch POM from Maven Central", e);
        }
    }

    private String buildPomUrl(Purl purl) {
        StringBuilder url = new StringBuilder(MAVEN_CENTRAL_BASE);

        if (purl.getGroupId() != null) {
            url.append("/").append(purl.getGroupId().replace(".", "/"));
        }
        url.append("/").append(purl.getArtifactId());
        url.append("/").append(purl.getVersion());
        url.append("/").append(purl.getArtifactId()).append("-").append(purl.getVersion()).append(".pom");

        return url.toString();
    }

    private MavenPom parsePom(String pomXml) {
        try {
            // Simple XML parsing - in prod, use proper XML parsing with namespace handling
            MavenPom pom = new MavenPom();

            // Extract URL
            Pattern urlPattern = Pattern.compile("<url>([^<]+)</url>");
            Matcher urlMatcher = urlPattern.matcher(pomXml);
            if (urlMatcher.find()) {
                pom.setUrl(urlMatcher.group(1));
            }

            // Extract SCM info
            MavenPom.Scm scm = new MavenPom.Scm();
            Pattern scmUrlPattern = Pattern.compile("<scm>.*?<url>([^<]+)</url>.*?</scm>", Pattern.DOTALL);
            Matcher scmUrlMatcher = scmUrlPattern.matcher(pomXml);
            if (scmUrlMatcher.find()) {
                scm.setUrl(scmUrlMatcher.group(1));
            }

            Pattern scmConnectionPattern = Pattern.compile("<scm>.*?<connection>([^<]+)</connection>.*?</scm>", Pattern.DOTALL);
            Matcher scmConnectionMatcher = scmConnectionPattern.matcher(pomXml);
            if (scmConnectionMatcher.find()) {
                scm.setConnection(scmConnectionMatcher.group(1));
            }

            Pattern scmTagPattern = Pattern.compile("<scm>.*?<tag>([^<]+)</tag>.*?</scm>", Pattern.DOTALL);
            Matcher scmTagMatcher = scmTagPattern.matcher(pomXml);
            if (scmTagMatcher.find()) {
                scm.setTag(scmTagMatcher.group(1));
            }

            pom.setScm(scm);

            return pom;
        } catch (Exception e) {
            log.error("Failed to parse POM XML", e);
            throw new RuntimeException("Failed to parse POM XML", e);
        }
    }

    private AnalysisResponse analyzeProjectUrl(Purl purl, MavenPom pom) {
        return AnalysisResponse.builder()
                .timeCreated(Instant.now())
                .analysisType(AnalysisType.PROJECT_URL)
                .analysisInput(AnalysisInput.builder()
                        .artifactVersionPurl(reconstructPurl(purl))
                        .build())
                .requestType(RequestType.ANALYSIS)
                .result(ProjectUrlResult.builder()
                        .projectUrl(pom.getUrl() != null ? pom.getUrl() : extractProjectUrl(pom))
                        .build())
                .status(Status.OK)
                .overrideTrace(OverrideTrace.builder().build())
                .build();
    }

    private AnalysisResponse analyzeRepositoryUrl(Purl purl, MavenPom pom) {
        String repoUrl = extractRepositoryUrl(pom);

        return AnalysisResponse.builder()
                .timeCreated(Instant.now())
                .analysisType(AnalysisType.REPOSITORY_URL)
                .analysisInput(AnalysisInput.builder()
                        .artifactVersionPurl(reconstructPurl(purl))
                        .build())
                .requestType(RequestType.ANALYSIS)
                .result(RepositoryUrlResult.builder()
                        .repositoryUrl(repoUrl)
                        .build())
                .status(Status.OK)
                .overrideTrace(OverrideTrace.builder().build())
                .build();
    }

    private AnalysisResponse analyzeSourceLocation(Purl purl, MavenPom pom) {
        String repoUrl = extractRepositoryUrl(pom);
        String tag = extractSourceTag(purl, pom);
        String path = purl.getArtifactId();

        return AnalysisResponse.builder()
                .timeCreated(Instant.now())
                .analysisType(AnalysisType.SOURCE_LOCATION)
                .analysisInput(AnalysisInput.builder()
                        .artifactVersionPurl(reconstructPurl(purl))
                        .build())
                .requestType(RequestType.ANALYSIS)
                .result(GitSourceLocationResult.builder()
                        .repositoryUrl(repoUrl)
                        .sourceCodeTag(tag)
                        .sourceCodePath(path)
                        .build())
                .status(Status.OK)
                .overrideTrace(OverrideTrace.builder().build())
                .build();
    }

    private String extractProjectUrl(MavenPom pom) {
        if (pom.getUrl() != null) {
            return pom.getUrl();
        }

        // Try to derive from SCM URL
        if (pom.getScm() != null && pom.getScm().getUrl() != null) {
            String scmUrl = pom.getScm().getUrl();
            Matcher matcher = GITHUB_PATTERN.matcher(scmUrl);
            if (matcher.find()) {
                String org = matcher.group(1);
                String repo = matcher.group(2);
                // Return GitHub pages or project site if it exists
                return "https://" + org + ".github.io/" + repo;
            }
        }

        return null;
    }

    private String extractRepositoryUrl(MavenPom pom) {
        if (pom.getScm() != null) {
            String scmUrl = pom.getScm().getUrl();
            if (scmUrl != null) {
                // Clean up SCM URL to get repository URL
                scmUrl = scmUrl.replace("scm:git:", "")
                        .replace("git://", "https://")
                        .replace("git@github.com:", "https://github.com/")
                        .replace(".git", "");
                return scmUrl;
            }

            String connection = pom.getScm().getConnection();
            if (connection != null) {
                connection = connection.replace("scm:git:", "")
                        .replace("git://", "https://")
                        .replace("git@github.com:", "https://github.com/")
                        .replace(".git", "");
                return connection;
            }
        }

        return null;
    }

    private String extractSourceTag(Purl purl, MavenPom pom) {
        // First try SCM tag
        if (pom.getScm() != null && pom.getScm().getTag() != null) {
            return pom.getScm().getTag();
        }

        // Otherwise, construct from version
        String version = purl.getVersion();
        if (version != null) {
            // Common pattern: prefix with 'v' if it's a standard version
            if (VERSION_TAG_PATTERN.matcher(version).matches() && !version.startsWith("v")) {
                return "v" + version;
            }
            return version;
        }

        return "HEAD";
    }

    private String reconstructPurl(Purl purl) {
        StringBuilder sb = new StringBuilder("pkg:");
        sb.append(purl.getType()).append("/");

        if (purl.getNamespace() != null) {
            sb.append(purl.getNamespace()).append("/");
        }

        sb.append(purl.getName());

        if (purl.getVersion() != null) {
            sb.append("@").append(purl.getVersion());
        }

        return sb.toString();
    }

    private AnalysisResponse createErrorResponse(String purl, String errorMessage) {
        return AnalysisResponse.builder()
                .timeCreated(Instant.now())
                .analysisType(AnalysisType.PROJECT_URL)
                .analysisInput(AnalysisInput.builder()
                        .artifactVersionPurl(purl)
                        .build())
                .requestType(RequestType.ANALYSIS)
                .error(errorMessage)
                .status(Status.ERROR)
                .overrideTrace(OverrideTrace.builder().build())
                .build();
    }
}
