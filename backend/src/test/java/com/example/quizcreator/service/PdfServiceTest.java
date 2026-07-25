package com.example.quizcreator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * PdfService の単体テスト。
 */
class PdfServiceTest {

    private PdfService pdfService;

    @BeforeEach
    void setUp() {
        pdfService = new PdfService();
    }

    @Nested
    @DisplayName("validatePdf")
    class ValidatePdf {

        @Test
        @DisplayName("拡張子が.pdfのファイルはバリデーションを通過する")
        void acceptsPdfFile() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "document.pdf", "application/pdf", "dummy".getBytes());

            // 例外が発生しないことを確認
            pdfService.validatePdf(file);
        }

        @Test
        @DisplayName("大文字の.PDFも受け入れる")
        void acceptsUpperCasePdfExtension() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "document.PDF", "application/pdf", "dummy".getBytes());

            pdfService.validatePdf(file);
        }

        @Test
        @DisplayName("PDF以外の拡張子は拒否する")
        void rejectsNonPdfFile() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "document.txt", "text/plain", "dummy".getBytes());

            assertThatThrownBy(() -> pdfService.validatePdf(file))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("PDF以外");
        }

        @Test
        @DisplayName("ファイル名がnullの場合は拒否する")
        void rejectsNullFilename() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", null, "application/pdf", "dummy".getBytes());

            assertThatThrownBy(() -> pdfService.validatePdf(file))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("extractText")
    class ExtractText {

        @Test
        @DisplayName("有効なPDFからテキストを抽出できる")
        void extractsTextFromValidPdf() throws IOException {
            // テスト用の最小PDFを作成
            byte[] pdfBytes = createMinimalPdf();
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", pdfBytes);

            String text = pdfService.extractText(file);

            assertThat(text).isNotNull();
            // 最小PDFにはテキストが含まれないが、空文字列が返される
            assertThat(text).isNotNull();
        }

        @Test
        @DisplayName("不正なPDFバイト列でIOExceptionがスローされる")
        void throwsIOExceptionForInvalidPdf() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "invalid.pdf", "application/pdf", "not a pdf".getBytes());

            assertThatThrownBy(() -> pdfService.extractText(file))
                    .isInstanceOf(IOException.class);
        }
    }

    @Nested
    @DisplayName("getPageCount")
    class GetPageCount {

        @Test
        @DisplayName("有効なPDFのページ数を取得できる")
        void returnsPageCount() throws IOException {
            byte[] pdfBytes = createMinimalPdf();
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", pdfBytes);

            int pageCount = pdfService.getPageCount(file);

            assertThat(pageCount).isGreaterThanOrEqualTo(1);
        }
    }

    // --- ヘルパーメソッド ---

    /**
     * Apache PDFBox を使って最小限の有効なPDFバイト列を生成する。
     */
    private byte[] createMinimalPdf() throws IOException {
        try (var document = new org.apache.pdfbox.pdmodel.PDDocument()) {
            document.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            var baos = new java.io.ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }
}
