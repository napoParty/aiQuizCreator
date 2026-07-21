package com.example.quizcreator.service;

import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.DocumentContext;

import java.util.List;

/**
 * AI生成サービスのインターフェース。
 * Unit 2で実装を提供する。Unit 1ではスタブとして動作。
 */
public interface AiGenerationService {

    /**
     * 文書テキストから問題を生成する（2段階生成）。
     *
     * @param text     文書テキスト
     * @param count    生成する問題数
     * @param fileName ファイル名
     * @return 生成された問題リスト
     */
    List<Quiz> generateQuizzes(String text, int count, String fileName);

    /**
     * 指定された問題を再生成する。
     *
     * @param context  文書コンテキスト
     * @param existing 既存の問題
     * @return 再生成された問題
     */
    Quiz regenerateSingle(DocumentContext context, Quiz existing);
}
