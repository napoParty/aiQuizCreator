package com.example.quizcreator.model;

/**
 * 文書コンテキスト。再生成時に全体のコンテキストを保持するために使用。
 */
public class DocumentContext {

    private String fullText;
    private String summary;
    private String fileName;

    public DocumentContext() {
    }

    public DocumentContext(String fullText, String summary, String fileName) {
        this.fullText = fullText;
        this.summary = summary;
        this.fileName = fileName;
    }

    public String getFullText() {
        return fullText;
    }

    public void setFullText(String fullText) {
        this.fullText = fullText;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
