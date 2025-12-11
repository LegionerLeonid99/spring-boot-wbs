package org.example.team6wbs.questionnaire.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.example.team6wbs.questionnaire.dto.QuizFeedbackRequest;
import org.example.team6wbs.questionnaire.entity.QuizResult;
import org.example.team6wbs.questionnaire.entity.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class QuizPdfService {

    private static final Logger log = LoggerFactory.getLogger(QuizPdfService.class);
    private final ObjectMapper objectMapper;
    private final ScenarioAdminService scenarioAdminService;

    public QuizPdfService(ObjectMapper objectMapper,
                          ScenarioAdminService scenarioAdminService) {
        this.objectMapper = objectMapper;
        this.scenarioAdminService = scenarioAdminService;
    }

    public byte[] generateQuizResultPdf(QuizResult quizResult, Session session) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PdfWriter writer = new PdfWriter(document, page);
            float margin = 50;
            float yPosition = PDRectangle.A4.getHeight() - margin;
            float lineHeight = 20;
            float smallLineHeight = 14;
            float pageWidth = PDRectangle.A4.getWidth() - (2 * margin);

            // Header Section with Title
            yPosition = writer.writeText("QUIZ RESULT REPORT", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 22, pageWidth);
            yPosition -= lineHeight * 1.5f;

            // Draw a line under the title
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 1.5f;

            // Staff Name (User who completed the quiz)
            String staffName = "Unknown User";
            try {
                if (session.getUser() != null && session.getUser().getUsername() != null) {
                    staffName = session.getUser().getUsername();
                }
            } catch (Exception e) {
                log.warn("Could not retrieve user name: {}", e.getMessage());
            }

            yPosition = writer.writeText("Staff Name: " + staffName, margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12, pageWidth);
            yPosition -= lineHeight * 0.8f;

            // Date
            String dateStr = quizResult.getCreatedAt().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm"));
            yPosition = writer.writeText("Date Completed: " + dateStr, margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
            yPosition -= lineHeight * 0.8f;

            // Category
            if (session.getEducationCategory() != null) {
                yPosition = writer.writeText("Category: " + session.getEducationCategory(), margin, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
                yPosition -= lineHeight * 0.8f;
            }

            yPosition -= lineHeight;

            // Get scenario text
            String scenarioText = getScenarioText(session);
            if (scenarioText != null && !scenarioText.isEmpty()) {
                // Scenario Section with better formatting
                yPosition = writer.writeText("PATIENT SCENARIO", margin, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
                yPosition -= lineHeight * 0.3f;
                yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
                yPosition -= lineHeight * 0.8f;

                yPosition = writer.writeWrappedText(scenarioText, margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 10, smallLineHeight);
                yPosition -= lineHeight;
            }

            // Questions and Answers Section
            List<QuizFeedbackRequest.QuestionAnswerData> questionsData = parseQuestionAnswers(quizResult.getQuestionAnswersJson());
            if (questionsData != null && !questionsData.isEmpty()) {
                yPosition = writer.writeText("QUESTIONS AND ANSWERS", margin, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
                yPosition -= lineHeight * 0.3f;
                yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
                yPosition -= lineHeight * 0.8f;

                int questionNum = 1;
                for (QuizFeedbackRequest.QuestionAnswerData questionData : questionsData) {
                    // Question with better formatting
                    String questionText = "Question " + questionNum + ": " + questionData.getText();
                    yPosition = writer.writeWrappedText(questionText, margin + 5, yPosition,
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10, pageWidth - 10, smallLineHeight);
                    yPosition -= smallLineHeight * 0.3f;

                    // Selected Answer with indentation
                    if (questionData.getSelectedAnswerId() != null) {
                        String selectedAnswerText = questionData.getAnswers().stream()
                                .filter(a -> a.getId().equals(questionData.getSelectedAnswerId()))
                                .findFirst()
                                .map(QuizFeedbackRequest.AnswerData::getText)
                                .orElse("Not selected");

                        yPosition = writer.writeWrappedText("Selected Answer: " + selectedAnswerText, margin + 15, yPosition,
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 20, smallLineHeight);
                    }
                    yPosition -= lineHeight * 0.8f;
                    questionNum++;
                }
                yPosition -= lineHeight * 0.5f;
            }

            // User Result Section with better formatting
            yPosition = writer.writeText("ASSESSMENT RESULTS", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            // Status Box (Correct/Incorrect) - shown prominently
            boolean isCorrect = quizResult.getIsCorrect() != null && quizResult.getIsCorrect();
            String statusText = isCorrect ? "CORRECT" : "INCORRECT";
            float statusBoxY = yPosition;
            yPosition = writer.writeText("Status: " + statusText, margin + 5, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 1.2f;

            // Your Result
            if (quizResult.getUserResult() != null) {
                yPosition = writer.writeText("Your Assessment: " + quizResult.getUserResult(), margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11, pageWidth);
                yPosition -= lineHeight * 0.8f;
            }

            // Correct Result
            if (quizResult.getCorrectResult() != null) {
                yPosition = writer.writeText("Correct Answer: " + quizResult.getCorrectResult(), margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11, pageWidth);
                yPosition -= lineHeight * 0.8f;
            }

            // Your Explanation
            if (quizResult.getUserExplanation() != null && !quizResult.getUserExplanation().isEmpty()) {
                yPosition = writer.writeText("Your Explanation:", margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11, pageWidth);
                yPosition -= smallLineHeight * 0.8f;

                yPosition = writer.writeWrappedText(quizResult.getUserExplanation(), margin + 15, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 20, smallLineHeight);
                yPosition -= lineHeight;
            } else {
                yPosition -= lineHeight * 0.5f;
            }

            // Feedback Section with better formatting
            if (quizResult.getFeedback() != null && !quizResult.getFeedback().isEmpty()) {
                yPosition = writer.writeText("FEEDBACK", margin, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
                yPosition -= lineHeight * 0.3f;
                yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
                yPosition -= lineHeight * 0.8f;

                writer.writeWrappedText(quizResult.getFeedback(), margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 10, smallLineHeight);
            }

            writer.close();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }

    private String getScenarioText(Session session) {
        try {
            if (session.getEducationScenarioId() != null) {
                // Admin scenario
                var scenarioDto = scenarioAdminService.getScenarioById(session.getEducationScenarioId());
                if (scenarioDto != null && scenarioDto.getIsPublished()) {
                    return scenarioDto.getScenarioText();
                }
            } else if (session.getEducationCategory() != null) {
                // AI-generated scenario - we can't regenerate it, so return null
                // In a real scenario, you might want to store the scenario text in QuizResult
                log.warn("Cannot retrieve AI-generated scenario text for PDF. Consider storing scenario text in QuizResult.");
                return null;
            }
        } catch (Exception e) {
            log.error("Error retrieving scenario text: {}", e.getMessage());
        }
        return null;
    }

    private List<QuizFeedbackRequest.QuestionAnswerData> parseQuestionAnswers(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<QuizFeedbackRequest.QuestionAnswerData>>() {});
        } catch (Exception e) {
            log.error("Error parsing question answers JSON: {}", e.getMessage());
            return null;
        }
    }

    // Helper class to handle PDF writing with automatic page breaks
    private static class PdfWriter {
        private final PDDocument document;
        private PDPage currentPage;
        private PDPageContentStream contentStream;
        private float margin;
        private float currentY;

        public PdfWriter(PDDocument document, PDPage initialPage) throws IOException {
            this.document = document;
            this.currentPage = initialPage;
            this.contentStream = new PDPageContentStream(document, initialPage);
            this.margin = 50;
            this.currentY = PDRectangle.A4.getHeight() - margin;
        }

        public float writeText(String text, float x, float y, PDType1Font font, float fontSize, float maxWidth) throws IOException {
            y = checkPageBreak(y);
            contentStream.setFont(font, fontSize);
            contentStream.beginText();
            contentStream.newLineAtOffset(x, y);
            contentStream.showText(text);
            contentStream.endText();
            return y - fontSize * 1.2f;
        }

        public float writeWrappedText(String text, float x, float y, PDType1Font font, float fontSize,
                                      float maxWidth, float lineHeight) throws IOException {
            List<String> lines = wrapText(text, maxWidth, fontSize);
            for (String line : lines) {
                y = checkPageBreak(y);
                contentStream.setFont(font, fontSize);
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y);
                contentStream.showText(line);
                contentStream.endText();
                y -= lineHeight;
            }
            return y;
        }

        public float drawLine(float x1, float y, float x2, float y2) throws IOException {
            y = checkPageBreak(y);
            contentStream.setLineWidth(0.5f);
            contentStream.moveTo(x1, y);
            contentStream.lineTo(x2, y2);
            contentStream.stroke();
            return y;
        }

        private float checkPageBreak(float y) throws IOException {
            if (y < margin + 50) {
                contentStream.close();
                currentPage = new PDPage(PDRectangle.A4);
                document.addPage(currentPage);
                contentStream = new PDPageContentStream(document, currentPage);
                return PDRectangle.A4.getHeight() - margin;
            }
            return y;
        }

        public void close() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
        }

        private List<String> wrapText(String text, float maxWidth, float fontSize) {
            List<String> lines = new java.util.ArrayList<>();
            if (text == null || text.isEmpty()) {
                return lines;
            }

            // Approximate character width (assuming average char width of 6 pixels at 10pt font, scaled by fontSize/10)
            float charWidth = (fontSize / 10f) * 6;
            int maxCharsPerLine = (int) (maxWidth / charWidth);

            String[] words = text.split("\\s+");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                String testLine = currentLine.length() > 0
                        ? currentLine.toString() + " " + word
                        : word;

                if (testLine.length() > maxCharsPerLine && currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    if (currentLine.length() > 0) {
                        currentLine.append(" ");
                    }
                    currentLine.append(word);
                }
            }

            if (currentLine.length() > 0) {
                lines.add(currentLine.toString());
            }

            return lines;
        }
    }
}
