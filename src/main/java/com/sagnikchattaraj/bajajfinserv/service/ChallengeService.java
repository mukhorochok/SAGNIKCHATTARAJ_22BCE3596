package com.sagnikchattaraj.bajajfinserv.service;

import com.sagnikchattaraj.bajajfinserv.dto.FinalSubmissionRequest;
import com.sagnikchattaraj.bajajfinserv.dto.GenerateWebhookRequest;
import com.sagnikchattaraj.bajajfinserv.dto.GenerateWebhookResponse;
import com.sagnikchattaraj.bajajfinserv.util.RegNoUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ChallengeService {
    private static final Logger logger = LoggerFactory.getLogger(ChallengeService.class);
    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate;

    @Value("${bfh.name}")  private String name;
    @Value("${bfh.regNo}") private String regNo;
    @Value("${bfh.email}") private String email;

    public ChallengeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void execute() throws IOException {
        logger.info("Starting BFH qualifier flow for regNo={}", regNo);

        GenerateWebhookResponse gen = generateWebhook();
        if (gen == null || gen.getWebhook() == null || gen.getAccessToken() == null) {
            throw new IllegalStateException("Failed to get webhook/accessToken from generateWebhook API");
        }
        logger.info("Webhook generated: {}", gen.getWebhook());

        String finalQuery = buildFinalQuery(regNo);

        Path storedPath = storeFinalQueryLocally(finalQuery);
        logger.info("Stored final query at {}", storedPath.toAbsolutePath());

        String response = submitFinalQuery(gen.getWebhook(), gen.getAccessToken(), finalQuery);
        logger.info("Submitted finalQuery successfully. Response: {}", response);
        
        logger.info("All done ✅");
    }

    private GenerateWebhookResponse generateWebhook() {
        GenerateWebhookRequest req = new GenerateWebhookRequest(name, regNo, email);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(req, headers);
        ResponseEntity<GenerateWebhookResponse> resp =
                restTemplate.postForEntity(GENERATE_URL, entity, GenerateWebhookResponse.class);

        if (resp.getStatusCode().is2xxSuccessful()) {
            return resp.getBody();
        }
        return null;
    }

    private String buildFinalQuery(String regNo) {
        boolean isEven = RegNoUtils.lastTwoDigits(regNo) % 2 == 0;
        if (isEven) {
            return question2Sql();
        } else {
            return "/* TODO(Q1): replace with actual SQL */ SELECT 1;";
        }
    }

    private String question2Sql() {
        return """
           SELECT e1.EMP_ID,
                  e1.FIRST_NAME,
                  e1.LAST_NAME,
                  d.DEPARTMENT_NAME,
                  COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
           FROM EMPLOYEE e1
           JOIN DEPARTMENT d
             ON d.DEPARTMENT_ID = e1.DEPARTMENT
           LEFT JOIN EMPLOYEE e2
             ON e2.DEPARTMENT = e1.DEPARTMENT
            AND e2.DOB > e1.DOB
           GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
           ORDER BY e1.EMP_ID DESC;
           """;
    }

    private Path storeFinalQueryLocally(String finalQuery) throws IOException {
        Path out = Path.of("finalQuery.sql");
        Files.writeString(out, finalQuery, StandardCharsets.UTF_8);
        return out;
    }

    private String submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        headers.set("Authorization", accessToken);

        FinalSubmissionRequest body = new FinalSubmissionRequest(finalQuery);
        HttpEntity<FinalSubmissionRequest> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp =
                restTemplate.postForEntity(webhookUrl, entity, String.class);
        
        return resp.getBody();
    }
}
