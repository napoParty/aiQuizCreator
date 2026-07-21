package com.example.quizcreator.repository;

import com.example.quizcreator.model.DocumentContext;
import com.example.quizcreator.model.Quiz;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * インメモリリポジトリ。モックアップのためDB接続なし。
 */
@Repository
public class InMemoryQuizRepository {

    private final ConcurrentHashMap<UUID, Quiz> quizStore = new ConcurrentHashMap<>();
    private volatile DocumentContext documentContext;

    public Quiz save(Quiz quiz) {
        quizStore.put(quiz.getId(), quiz);
        return quiz;
    }

    public Optional<Quiz> findById(UUID id) {
        return Optional.ofNullable(quizStore.get(id));
    }

    public List<Quiz> findAll() {
        return quizStore.values().stream()
                .sorted(Comparator.comparing(Quiz::getCreatedAt))
                .toList();
    }

    public void deleteById(UUID id) {
        quizStore.remove(id);
    }

    public void saveDocumentContext(DocumentContext context) {
        this.documentContext = context;
    }

    public Optional<DocumentContext> getDocumentContext() {
        return Optional.ofNullable(documentContext);
    }

    public void clear() {
        quizStore.clear();
        documentContext = null;
    }
}
