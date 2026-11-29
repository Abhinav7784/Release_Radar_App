
package com.release.Release_Radar_AI.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfGeneratorService {

    private static final float MARGIN = 50;
    private static final float TOP_MARGIN = 55;
    private static final float BOTTOM_MARGIN = 55;
    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (2 * MARGIN);

    private final PDFont regularFont =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    private final PDFont boldFont =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private record PdfLine(
            String text,
            PDFont font,
            float fontSize,
            float spacing
    ) {}

    public byte[] generate(String content) {

        try (
                PDDocument document = new PDDocument();
                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {

            List<PdfLine> lines = formatContent(content);

            float currentY = PAGE_HEIGHT - TOP_MARGIN;
            int pageNumber = 1;

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream stream =
                    new PDPageContentStream(document, page);

            for (PdfLine line : lines) {

                if (currentY < BOTTOM_MARGIN + line.spacing()) {

                    stream.close();

                    addPageNumber(document, page, pageNumber);

                    pageNumber++;

                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);

                    stream = new PDPageContentStream(
                            document, page
                    );

                    currentY = PAGE_HEIGHT - TOP_MARGIN;
                }

                stream.beginText();

                stream.setFont(line.font(), line.fontSize());

                stream.newLineAtOffset(
                        MARGIN,
                        currentY
                );

                stream.showText(line.text());

                stream.endText();

                currentY -= line.spacing();
            }

            stream.close();

            addPageNumber(document, page, pageNumber);

            document.save(outputStream);

            return outputStream.toByteArray();

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to generate PDF report",
                    ex
            );
        }
    }

    private List<PdfLine> formatContent(String content)
            throws IOException {

        List<PdfLine> result = new ArrayList<>();

        String[] inputLines = content.split("\\R");

        for (String originalLine : inputLines) {

            String line = originalLine.trim();

            if (line.isEmpty()) {
                result.add(new PdfLine("", regularFont, 10, 7));
                continue;
            }

            // Ignore Markdown code fences.
            if (line.startsWith("```")) {
                continue;
            }

            // Ignore Markdown table separator rows.
            if (line.matches("[|\\s:-]+")) {
                continue;
            }

            // Main heading.
            if (line.startsWith("# ")) {

                addWrappedLines(
                        result,
                        cleanMarkdown(line.substring(2)),
                        boldFont,
                        18,
                        25
                );

                result.add(new PdfLine("", regularFont, 10, 8));
                continue;
            }

            // Section heading.
            if (line.startsWith("## ")) {

                result.add(new PdfLine("", regularFont, 10, 5));

                addWrappedLines(
                        result,
                        cleanMarkdown(line.substring(3)),
                        boldFont,
                        14,
                        20
                );

                continue;
            }

            // Subsection heading.
            if (line.startsWith("### ")) {

                addWrappedLines(
                        result,
                        cleanMarkdown(line.substring(4)),
                        boldFont,
                        11,
                        16
                );

                continue;
            }

            // Markdown table rows.
            if (line.startsWith("|")) {

                String tableText = line
                        .replaceAll("^\\|", "")
                        .replaceAll("\\|$", "")
                        .replace("|", "  |  ");

                addWrappedLines(
                        result,
                        cleanMarkdown(tableText),
                        regularFont,
                        8,
                        12
                );

                continue;
            }

            // Bullet points.
            if (line.startsWith("- ") ||
                    line.startsWith("* ")) {

                line = "• " + line.substring(2);

            } else if (line.matches("\\d+\\. .*")) {

                line = line.replaceFirst(
                        "^(\\d+)\\. ",
                        "$1. "
                );
            }

            // Blockquotes.
            if (line.startsWith("> ")) {
                line = "   " + line.substring(2);
            }

            addWrappedLines(
                    result,
                    cleanMarkdown(line),
                    regularFont,
                    9,
                    13
            );
        }

        return result;
    }

    private void addWrappedLines(
            List<PdfLine> result,
            String text,
            PDFont font,
            float fontSize,
            float spacing
    ) throws IOException {

        float maxWidth = CONTENT_WIDTH;

        String[] words = text.split("\\s+");

        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {

            String candidate = currentLine.isEmpty()
                    ? word
                    : currentLine + " " + word;

            float width = font.getStringWidth(candidate)
                    / 1000 * fontSize;

            if (width > maxWidth && !currentLine.isEmpty()) {

                result.add(new PdfLine(
                        currentLine.toString(),
                        font,
                        fontSize,
                        spacing
                ));

                currentLine = new StringBuilder(word);

            } else {

                if (!currentLine.isEmpty()) {
                    currentLine.append(" ");
                }

                currentLine.append(word);
            }
        }

        if (!currentLine.isEmpty()) {

            result.add(new PdfLine(
                    currentLine.toString(),
                    font,
                    fontSize,
                    spacing
            ));
        }
    }

    private String cleanMarkdown(String text) {

        return text
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("\\*(.*?)\\*", "$1")
                .replaceAll("`([^`]*)`", "$1")
                .replaceAll("<[^>]+>", "")
                .replaceAll("[^\\x20-\\x7E]", " ")
                .trim();
    }

    private void addPageNumber(
            PDDocument document,
            PDPage page,
            int pageNumber
    ) throws IOException {

        try (PDPageContentStream footer =
                     new PDPageContentStream(
                             document,
                             page,
                             PDPageContentStream.AppendMode.APPEND,
                             true
                     )) {

            footer.beginText();

            footer.setFont(regularFont, 8);

            footer.newLineAtOffset(
                    PAGE_WIDTH - MARGIN - 45,
                    25
            );

            footer.showText("Page " + pageNumber);

            footer.endText();
        }
    }
}
