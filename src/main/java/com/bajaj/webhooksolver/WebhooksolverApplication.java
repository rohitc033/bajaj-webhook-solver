package com.bajaj.webhooksolver;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhooksolverApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhooksolverApplication.class, args);
    }

    @Bean
    CommandLineRunner run(RestTemplate restTemplate) {
        return args -> {

            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            String regNo = "2AG21AD033";

            Map<String, String> body = new HashMap<>();
            body.put("name", "Rohit Appanna Chougule");
            body.put("regNo", regNo);
            body.put("email", "rohitchougule185@gmail.com");

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, body, Map.class);

            String webhookUrl = (String) response.getBody().get("webhook");
            String token = (String) response.getBody().get("accessToken");

            int lastDigit = Character.getNumericValue(regNo.charAt(regNo.length() - 1));

            String finalQuery;

            if (lastDigit % 2 == 0) {

                // EVEN → Question 2 SQL
                finalQuery =
                        "SELECT d.DEPARTMENT_NAME, " +
                                "ROUND(AVG(EXTRACT(YEAR FROM CURRENT_DATE) - EXTRACT(YEAR FROM e.DOB)),2) AS AVERAGE_AGE, " +
                                "SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME,' ',e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST " +
                                "FROM DEPARTMENT d " +
                                "JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
                                "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                                "WHERE p.AMOUNT > 70000 " +
                                "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
                                "ORDER BY d.DEPARTMENT_ID DESC";

            } else {


                finalQuery =
                        "SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, p.AMOUNT " +
                                "FROM EMPLOYEE e " +
                                "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                                "WHERE p.AMOUNT = (" +
                                "SELECT MAX(AMOUNT) FROM PAYMENTS" +
                                ")";
            }

            HttpHeaders headers = new HttpHeaders();


            headers.set("Authorization", token);

            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> submit = new HashMap<>();
            submit.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(submit, headers);

            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Submission Status: " + submitResponse.getStatusCode());
            System.out.println("Response: " + submitResponse.getBody());
        };
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
