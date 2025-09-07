package com.med.purlanalyzer.CLI;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.med.purlanalyzer.Response.AnalysisResponse;
import com.med.purlanalyzer.Services.PurlAnalyzerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.cli.enabled", havingValue = "true")
public class PurlAnalyzerCLI implements CommandLineRunner {
    private final PurlAnalyzerService analyzerService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0];

        if ("analyze".equals(command) && args.length > 1) {
            String purl = args[1];
            analyzePurl(purl);
        } else if ("help".equals(command)) {
            printUsage();
        } else {
            System.err.println("Unknown command: " + command);
            printUsage();
        }
    }

    private void analyzePurl(String purl) {
        try {
            System.out.println("Analyzing PURL: " + purl);
            System.out.println("----------------------------------------");

            List<AnalysisResponse> responses = analyzerService.analyzePurl(purl);
            String json = objectMapper.writeValueAsString(responses);
            System.out.println(json);

        } catch (Exception e) {
            System.err.println("Error analyzing PURL: " + e.getMessage());
            log.error("Error analyzing PURL", e);
        }
    }

    private void printUsage() {
        System.out.println("PURL Analyzer CLI");
        System.out.println("Usage:");
        System.out.println("  java -jar purl-analyzer.jar analyze <purl>");
        System.out.println("  java -jar purl-analyzer.jar help");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -jar purl-analyzer.jar analyze pkg:maven/org.apache.xmlgraphics/batik-anim@1.9.1");
        System.out.println();
        System.out.println("To run as web service, set app.cli.enabled=false in application.properties");
    }
}
