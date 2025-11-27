package org.example.team6wbs.questionnaire.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiService {

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AiService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public String generateScenario(String category, String statement, List<String> questions) {
        try {
            // Build prompt for scenario generation
            String questionsText = questions.stream()
                    .collect(Collectors.joining("\n- "));

            String prompt = String.format(
                    "You are a medical education assistant. Generate a realistic patient scenario for blood service decision-making.\n\n" +
                            "Category: %s\n\n" +
                            "Statement Context:\n%s\n\n" +
                            "Questions to be answered in this scenario:\n- %s\n\n" +
                            "Generate a detailed patient scenario (2-3 paragraphs) that:\n" +
                            "1. Describes a realistic clinical situation\n" +
                            "2. Provides context that would lead to answering the questions above\n" +
                            "3. Is appropriate for medical education\n" +
                            "4. Focuses on the %s category\n\n" +
                            "Return ONLY the scenario text, no additional formatting or explanations.",
                    category, statement, questionsText, category
            );

            return callGemini(prompt);
        } catch (Exception e) {
            System.err.println("Error calling Gemini API: " + e.getMessage());
            e.printStackTrace();
            return "Error generating scenario: " + e.getMessage();
        }
    }

    public String generateExplanation(String category, String scenario, String complexityResult, int totalWeight, String referralLevel, String guidance, List<String> questionAnswerPairs) {
        try {
            String qaText = questionAnswerPairs.stream()
                    .collect(Collectors.joining("\n"));

            String prompt = String.format(
                    "You are a medical education assistant. Explain why the case complexity assessment resulted in %s.\n\n" +
                            "Category: %s\n\n" +
                            "Patient Scenario:\n%s\n\n" +
                            "Questions and Selected Answers:\n%s\n\n" +
                            "Assessment Result:\n" +
                            "- Complexity Score: %d\n" +
                            "- Referral Level: %s\n" +
                            "- Guidance: %s\n\n" +
                            "Provide a clear educational explanation (2-3 paragraphs) that:\n" +
                            "1. Explains why this case is %s\n" +
                            "2. Highlights the key factors from the answers that led to this determination\n" +
                            "3. Is appropriate for medical education\n\n" +
                            "Return ONLY the explanation text, no additional formatting.",
                    complexityResult, category, scenario, qaText, totalWeight, referralLevel, guidance, complexityResult
            );

            return callGemini(prompt);
        } catch (Exception e) {
            System.err.println("Error generating explanation: " + e.getMessage());
            e.printStackTrace();
            return "Error generating explanation: " + e.getMessage();
        }
    }

    public String checkQuizAnswer(String category, String scenario, List<String> questionAnswerPairs,
                                  String userResult, String userExplanation, String correctResult,
                                  int totalWeight, String referralLevel, String guidance) {
        try {
            String qaText = questionAnswerPairs.stream()
                    .collect(Collectors.joining("\n"));

            String prompt = String.format(
                    "You are a medical education assistant evaluating a student's quiz answer.\n\n" +
                            "Category: %s\n\n" +
                            "Patient Scenario:\n%s\n\n" +
                            "Questions and Selected Answers:\n%s\n\n" +
                            "Correct Assessment Result:\n" +
                            "- Result: %s\n" +
                            "- Complexity Score: %d\n" +
                            "- Referral Level: %s\n" +
                            "- Guidance: %s\n\n" +
                            "Student's Answer:\n" +
                            "- Result: %s\n" +
                            "- Explanation: %s\n\n" +
                            "Provide feedback (2-3 paragraphs) that:\n" +
                            "1. States whether the student's answer is correct or incorrect\n" +
                            "2. Explains why the correct answer is %s based on the selected answers\n" +
                            "3. Provides constructive feedback on the student's explanation\n" +
                            "4. Highlights key learning points\n" +
                            "5. Is encouraging and educational\n\n" +
                            "Return ONLY the feedback text, no additional formatting.",
                    category, scenario, qaText, correctResult, totalWeight, referralLevel, guidance,
                    userResult, userExplanation, correctResult
            );

            return callGemini(prompt);
        } catch (Exception e) {
            System.err.println("Error checking quiz answer: " + e.getMessage());
            e.printStackTrace();
            return "Error generating feedback: " + e.getMessage();
        }
    }

    /**
     * Determines if the user's result is correct based on the scenario and selected answers.
     * Handles misspellings and variations in the user's input.
     *
     * @param category The question category
     * @param scenario The patient scenario
     * @param questionAnswerPairs List of question-answer pairs (format: "Q: question\nA: answer")
     * @param userResult The user's entered result (may have misspellings)
     * @param userExplanation The user's explanation
     * @param correctResult The correct result (COMPLEX or NON-COMPLEX)
     * @param totalWeight The total complexity weight
     * @param referralLevel The referral level
     * @param guidance The guidance text
     * @return A map containing "isCorrect" (boolean) and "explanation" (String)
     */
    public Map<String, Object> evaluateQuizAnswer(String category, String scenario,
                                                  List<String> questionAnswerPairs,
                                                  String userResult, String userExplanation,
                                                  String correctResult, int totalWeight,
                                                  String referralLevel, String guidance) {
        try {
            String qaText = questionAnswerPairs.stream()
                    .collect(Collectors.joining("\n"));

            String prompt = String.format(
                    "You are a medical education assistant evaluating a student's quiz answer.\n\n" +
                            "Category: %s\n\n" +
                            "Patient Scenario:\n%s\n\n" +
                            "Questions and Selected Answers:\n%s\n\n" +
                            "Correct Assessment Result:\n" +
                            "- Result: %s\n" +
                            "- Complexity Score: %d\n" +
                            "- Referral Level: %s\n" +
                            "- Guidance: %s\n\n" +
                            "Student's Answer:\n" +
                            "- Result: %s\n" +
                            "- Explanation: %s\n\n" +
                            "Your task:\n" +
                            "1. Determine if the student's result is CORRECT or INCORRECT.\n" +
                            "   - The correct result is: %s\n" +
                            "   - The student entered: %s\n" +
                            "   - Handle misspellings and variations (e.g., 'COMPLEX', 'COMPLEXE', 'NON-COMPLEX', 'NON COMPLEX', 'non-complex', etc.)\n" +
                            "   - If the student's result clearly means the same as the correct result (despite spelling), mark it as CORRECT\n" +
                            "2. Provide a detailed explanation (2-3 paragraphs) that:\n" +
                            "   - States clearly whether the answer is CORRECT or INCORRECT\n" +
                            "   - Explains why the correct answer is %s based on the selected answers and scenario\n" +
                            "   - Provides constructive feedback on the student's explanation\n" +
                            "   - Highlights key learning points\n" +
                            "   - Is encouraging and educational\n\n" +
                            "Return your response in the following JSON format:\n" +
                            "{\n" +
                            "  \"isCorrect\": true or false,\n" +
                            "  \"explanation\": \"your detailed explanation here\"\n" +
                            "}\n\n" +
                            "IMPORTANT: Return ONLY valid JSON, no additional text before or after.",
                    category, scenario, qaText, correctResult, totalWeight, referralLevel, guidance,
                    userResult, userExplanation, correctResult, userResult, correctResult
            );

            String response = callGemini(prompt);

            // Clean the response - remove markdown code blocks if present
            String cleanedResponse = response.trim();
            if (cleanedResponse.startsWith("```json")) {
                cleanedResponse = cleanedResponse.substring(7); // Remove ```json
            } else if (cleanedResponse.startsWith("```")) {
                cleanedResponse = cleanedResponse.substring(3); // Remove ```
            }
            if (cleanedResponse.endsWith("```")) {
                cleanedResponse = cleanedResponse.substring(0, cleanedResponse.length() - 3).trim();
            }
            cleanedResponse = cleanedResponse.trim();

            // Parse JSON response
            try {
                JsonNode jsonResponse = objectMapper.readTree(cleanedResponse);
                boolean isCorrect = jsonResponse.has("isCorrect") && jsonResponse.get("isCorrect").asBoolean();
                String explanation = jsonResponse.has("explanation")
                        ? jsonResponse.get("explanation").asText()
                        : cleanedResponse;

                Map<String, Object> result = new HashMap<>();
                result.put("isCorrect", isCorrect);
                result.put("explanation", explanation);
                return result;
            } catch (Exception e) {
                // If JSON parsing fails, try to extract JSON from the response
                // Look for JSON object pattern
                try {
                    int jsonStart = cleanedResponse.indexOf("{");
                    int jsonEnd = cleanedResponse.lastIndexOf("}");
                    if (jsonStart >= 0 && jsonEnd > jsonStart) {
                        String jsonStr = cleanedResponse.substring(jsonStart, jsonEnd + 1);
                        JsonNode jsonResponse = objectMapper.readTree(jsonStr);
                        boolean isCorrect = jsonResponse.has("isCorrect") && jsonResponse.get("isCorrect").asBoolean();
                        String explanation = jsonResponse.has("explanation")
                                ? jsonResponse.get("explanation").asText()
                                : cleanedResponse;

                        Map<String, Object> result = new HashMap<>();
                        result.put("isCorrect", isCorrect);
                        result.put("explanation", explanation);
                        return result;
                    }
                } catch (Exception e2) {
                    // Continue to fallback
                }

                // Final fallback: check if response contains "correct" or "incorrect"
                String lowerResponse = cleanedResponse.toLowerCase();
                boolean isCorrect = lowerResponse.contains("\"isCorrect\":true") ||
                        (lowerResponse.contains("correct") && !lowerResponse.contains("incorrect"));

                // Try to extract just the explanation text if it's in the response
                String explanation = cleanedResponse;
                if (cleanedResponse.contains("\"explanation\"")) {
                    try {
                        int expStart = cleanedResponse.indexOf("\"explanation\"");
                        if (expStart >= 0) {
                            int colonIndex = cleanedResponse.indexOf(":", expStart);
                            if (colonIndex >= 0) {
                                int quoteStart = cleanedResponse.indexOf("\"", colonIndex);
                                if (quoteStart >= 0) {
                                    int quoteEnd = cleanedResponse.indexOf("\"", quoteStart + 1);
                                    if (quoteEnd > quoteStart) {
                                        explanation = cleanedResponse.substring(quoteStart + 1, quoteEnd);
                                    }
                                }
                            }
                        }
                    } catch (Exception e3) {
                        // Use full response as explanation
                    }
                }

                Map<String, Object> result = new HashMap<>();
                result.put("isCorrect", isCorrect);
                result.put("explanation", explanation);
                return result;
            }
        } catch (Exception e) {
            System.err.println("Error evaluating quiz answer: " + e.getMessage());
            e.printStackTrace();

            // Fallback: simple string comparison with fuzzy matching
            boolean isCorrect = isResultCorrect(userResult, correctResult);
            Map<String, Object> result = new HashMap<>();
            result.put("isCorrect", isCorrect);
            result.put("explanation", "Error generating AI feedback. " +
                    (isCorrect ? "Your result appears to be correct." : "Your result appears to be incorrect."));
            return result;
        }
    }

    /**
     * Helper method to do fuzzy matching of results (handles common misspellings)
     */
    private boolean isResultCorrect(String userResult, String correctResult) {
        if (userResult == null || correctResult == null) {
            return false;
        }

        String userNormalized = userResult.trim().toUpperCase()
                .replaceAll("[^A-Z]", "")
                .replace("COMPLEXE", "COMPLEX");

        String correctNormalized = correctResult.trim().toUpperCase()
                .replaceAll("[^A-Z]", "");

        // Check if both contain "NON" or both don't contain "NON"
        boolean userHasNon = userNormalized.contains("NON");
        boolean correctHasNon = correctNormalized.contains("NON");

        // Check if both contain "COMPLEX"
        boolean userHasComplex = userNormalized.contains("COMPLEX");
        boolean correctHasComplex = correctNormalized.contains("COMPLEX");

        // Result is correct if:
        // 1. Both have the same "NON" status AND both have "COMPLEX"
        // 2. Or the normalized strings match
        return (userHasNon == correctHasNon && userHasComplex == correctHasComplex) ||
                userNormalized.equals(correctNormalized);
    }

    private String callGemini(String prompt) {
        try {
            // Prepare request for Gemini API
            Map<String, Object> requestBody = new HashMap<>();

            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);

            Map<String, Object> content = new HashMap<>();
            content.put("parts", List.of(part));

            requestBody.put("contents", List.of(content));

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Build URL with API key as query parameter
            String urlWithKey = GEMINI_API_URL + "?key=" + apiKey;

            // Make API call
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(urlWithKey, HttpMethod.POST, request, String.class);

            // Parse Gemini API response
            JsonNode jsonResponse = objectMapper.readTree(response.getBody());
            JsonNode candidates = jsonResponse.get("candidates");
            if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                JsonNode candidate = candidates.get(0);
                JsonNode contentNode = candidate.get("content");
                if (contentNode != null) {
                    JsonNode parts = contentNode.get("parts");
                    if (parts != null && parts.isArray() && parts.size() > 0) {
                        JsonNode textNode = parts.get(0).get("text");
                        if (textNode != null) {
                            return textNode.asText().trim();
                        }
                    }
                }
            }

            return "Unable to generate response. Please try again.";
        } catch (Exception e) {
            System.err.println("Error calling Gemini API: " + e.getMessage());
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}