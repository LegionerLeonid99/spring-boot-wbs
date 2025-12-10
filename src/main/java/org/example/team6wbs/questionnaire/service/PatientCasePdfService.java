package org.example.team6wbs.questionnaire.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.example.team6wbs.complexity.record.ReferralDecisionResult;
import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
import org.example.team6wbs.questionnaire.dto.QuestionDto;
import org.example.team6wbs.viewQuestionnaireResults.QuestionnaireResults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PatientCasePdfService {

    private static final Logger log = LoggerFactory.getLogger(PatientCasePdfService.class);
    private final QuestionnaireService questionnaireService;

    public PatientCasePdfService(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    public byte[] generatePatientCasePdf(QuestionnaireResults results,
                                         ReferralDecisionResult referralResult,
                                         Session session,
                                         Long initialWeight,
                                         List<SessionAnswer> sessionAnswers) throws IOException {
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
            yPosition = writer.writeText("PATIENT CASE QUESTIONNAIRE RESULTS", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 20, pageWidth);
            yPosition -= lineHeight * 1.5f;

            // Draw a line under the title
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 1.5f;

            // Staff Name (User who completed the questionnaire)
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

            // Session ID
            yPosition = writer.writeText("Session ID: " + results.getCaseId(), margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
            yPosition -= lineHeight * 0.8f;

            // Date
            String dateStr = session.getCreatedAt().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm"));
            yPosition = writer.writeText("Date Completed: " + dateStr, margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
            yPosition -= lineHeight * 1.2f;

            // Complexity Score Section (Prominent Display)
            yPosition = writer.writeText("COMPLEXITY SCORE", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            if (referralResult != null) {
                // Display score prominently
                String scoreText = String.valueOf(referralResult.totalWeight());
                yPosition = writer.writeText("Score: " + scoreText, margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16, pageWidth);
                yPosition -= lineHeight * 1.2f;

                // Initial Weight (if exists)
                if (initialWeight != null && initialWeight > 0) {
                    yPosition = writer.writeText("Initial Complexity Score: " + initialWeight + " points (from patient form)",
                            margin + 5, yPosition,
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
                    yPosition -= lineHeight * 0.8f;
                    yPosition = writer.writeText("Combined Score: " + referralResult.totalWeight() + " points",
                            margin + 5, yPosition,
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11, pageWidth);
                    yPosition -= lineHeight * 1.2f;
                }
            }

            // Referral Level Section
            yPosition = writer.writeText("REFERRAL LEVEL", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            if (referralResult != null) {
                String referralLevel = referralResult.referralLevel().toString();
                // Format referral level nicely
                referralLevel = referralLevel.replace("_", " ");

                yPosition = writer.writeText("Level: " + referralLevel, margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12, pageWidth);
                yPosition -= lineHeight * 0.8f;

                if (referralResult.guidance() != null && !referralResult.guidance().isEmpty()) {
                    yPosition = writer.writeText("Recommendation:", margin + 5, yPosition,
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth);
                    yPosition -= smallLineHeight * 0.8f;
                    yPosition = writer.writeWrappedText(referralResult.guidance(), margin + 15, yPosition,
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 20, smallLineHeight);
                    yPosition -= lineHeight * 1.2f;
                }
            }

            // Complexity Assessment Section
            yPosition = writer.writeText("COMPLEXITY ASSESSMENT", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            if (results.getComplexity() != null) {
                yPosition = writer.writeWrappedText(results.getComplexity(), margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11, pageWidth - 10, smallLineHeight);
                yPosition -= lineHeight * 1.2f;
            }

            // Summary Section
            yPosition = writer.writeText("SUMMARY", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            if (results.getSummary() != null && !results.getSummary().isEmpty()) {
                // Remove HTML tags from summary for PDF
                String cleanSummary = results.getSummary().replaceAll("<[^>]+>", "");
                yPosition = writer.writeWrappedText(cleanSummary, margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 10, smallLineHeight);
                yPosition -= lineHeight * 1.2f;
            }

            // Questions and Answers Section
            yPosition = writer.writeText("QUESTIONS AND ANSWERS", margin, yPosition,
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14, pageWidth);
            yPosition -= lineHeight * 0.3f;
            yPosition = writer.drawLine(margin, yPosition, pageWidth + margin, yPosition);
            yPosition -= lineHeight * 0.8f;

            // Write questions and answers from sessionAnswers
            if (sessionAnswers != null && !sessionAnswers.isEmpty()) {
                int questionNum = 1;
                for (SessionAnswer sa : sessionAnswers) {
                    try {
                        // Fetch full question and answer data (SessionAnswer only has IDs loaded)
                        QuestionDto questionDto = questionnaireService.getQuestionById(sa.getQuestion().getId());
                        Answer answer = questionnaireService.getAnswerById(sa.getAnswer().getId());

                        // Question
                        String questionText = "Question " + questionNum + ": " + questionDto.getText();
                        yPosition = writer.writeWrappedText(questionText, margin + 5, yPosition,
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10, pageWidth - 10, smallLineHeight);
                        yPosition -= smallLineHeight * 0.5f;

                        // Answer
                        String answerText = "Answer: " + answer.getText();
                        yPosition = writer.writeWrappedText(answerText, margin + 15, yPosition,
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 20, smallLineHeight);
                        yPosition -= lineHeight * 0.8f;
                        questionNum++;
                    } catch (Exception e) {
                        log.error("Error loading question/answer for SessionAnswer ID {}: {}", sa.getId(), e.getMessage());
                        // Skip this question if there's an error
                        continue;
                    }
                }
            } else if (results.getFullQuestions() != null && !results.getFullQuestions().isEmpty()) {
                // Fallback: parse HTML if sessionAnswers not available
                String cleanQuestions = results.getFullQuestions()
                        .replaceAll("<strong>", "")
                        .replaceAll("</strong>", "")
                        .replaceAll("<br/>", "\n")
                        .replaceAll("<br>", "\n");
                yPosition = writer.writeWrappedText(cleanQuestions, margin + 5, yPosition,
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10, pageWidth - 10, smallLineHeight);
            }

            writer.close();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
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

