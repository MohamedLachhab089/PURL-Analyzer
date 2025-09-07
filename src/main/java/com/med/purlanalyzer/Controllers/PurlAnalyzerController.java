package com.med.purlanalyzer.Controllers;

import com.med.purlanalyzer.Response.AnalysisResponse;
import com.med.purlanalyzer.Services.PurlAnalyzerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/analyze")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PurlAnalyzerController {
    private final PurlAnalyzerService analyzerService;

    @PostMapping
    public ResponseEntity<List<AnalysisResponse>> analyzePurl(@RequestBody Map<String, String> request) {
        String purl = request.get("purl");

        if (purl == null || purl.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        log.info("Analyzing PURL: {}", purl);

        try {
            List<AnalysisResponse> responses = analyzerService.analyzePurl(purl);
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            log.error("Invalid PURL format: {}", purl, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error analyzing PURL: {}", purl, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{groupId}/{artifactId}/{version}")
    public ResponseEntity<List<AnalysisResponse>> analyzePurlByPath(
            @PathVariable String groupId,
            @PathVariable String artifactId,
            @PathVariable String version) {

        String purl = String.format("pkg:maven/%s/%s@%s", groupId, artifactId, version);
        log.info("Analyzing PURL from path: {}", purl);

        try {
            List<AnalysisResponse> responses = analyzerService.analyzePurl(purl);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error analyzing PURL: {}", purl, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "purl-analyzer"));
    }
}
