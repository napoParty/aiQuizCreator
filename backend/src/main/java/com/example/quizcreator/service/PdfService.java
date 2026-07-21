package com.example.quizcreator.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * PDF解析サービス。Apache PDFBoxを使用してテキスト抽出を行う。
 */
@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    /**
     * PDFファイルからテキストを抽出する。
     *
     * @param file アップロードされたPDFファイル
     * @return 抽出されたテキスト
     * @throws IOException PDF解析に失敗した場合
     */
    public String extractText(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("PDF text extracted: {} characters from '{}'", text.length(), file.getOriginalFilename());
            return text;
        }
    }

    /**
     * PDFファイルのページ数を取得する。
     *
     * @param file アップロードされたPDFファイル
     * @return ページ数
     * @throws IOException PDF解析に失敗した場合
     */
    public int getPageCount(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            return document.getNumberOfPages();
        }
    }

    /**
     * PDFファイルの妥当性を検証する。
     *
     * @param file アップロードされたファイル
     * @throws IllegalArgumentException ファイルが無効な場合
     */
    public void validatePdf(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("PDF以外のファイルはアップロードできません。");
        }
    }
}
