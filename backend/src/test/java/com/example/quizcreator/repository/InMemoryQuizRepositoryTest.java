package com.example.quizcreator.repository;

import com.example.quizcreator.model.CreatedBy;
import com.example.quizcreator.model.DocumentContext;
import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.QuizStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * InMemoryQuizRepository の単体テスト。
 */
class InMemoryQuizRepositoryTest {

    private InMemoryQuizRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryQuizRepository();
    }

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("問題を保存し、同じオブジェクトを返す")
        void savesAndReturnsQuiz() {
            Quiz quiz = createSampleQuiz();

            Quiz saved = repository.save(quiz);

            assertThat(saved).isSameAs(quiz);
            assertThat(repository.findById(quiz.getId())).isPresent();
        }

        @Test
        @DisplayName("同じIDで保存すると上書きされる")
        void overwritesExistingQuiz() {
            Quiz quiz = createSampleQuiz();
            repository.save(quiz);

            quiz.setQuestion("更新後の問題文");
            repository.save(quiz);

            Quiz found = repository.findById(quiz.getId()).orElseThrow();
            assertThat(found.getQuestion()).isEqualTo("更新後の問題文");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("存在するIDで検索するとOptionalに包まれた問題を返す")
        void returnsQuizWhenExists() {
            Quiz quiz = createSampleQuiz();
            repository.save(quiz);

            Optional<Quiz> result = repository.findById(quiz.getId());

            assertThat(result).isPresent().contains(quiz);
        }

        @Test
        @DisplayName("存在しないIDで検索するとemptyを返す")
        void returnsEmptyWhenNotExists() {
            Optional<Quiz> result = repository.findById(UUID.randomUUID());

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("空の場合は空リストを返す")
        void returnsEmptyListWhenNoQuizzes() {
            List<Quiz> result = repository.findAll();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("全問題を作成日時順で返す")
        void returnsAllQuizzesSortedByCreatedAt() throws InterruptedException {
            Quiz quiz1 = createSampleQuiz();
            repository.save(quiz1);

            // 微小な遅延で作成日時を分ける
            Thread.sleep(10);
            Quiz quiz2 = createSampleQuiz();
            repository.save(quiz2);

            List<Quiz> result = repository.findAll();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getCreatedAt()).isBefore(result.get(1).getCreatedAt());
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("指定IDの問題を削除する")
        void deletesQuiz() {
            Quiz quiz = createSampleQuiz();
            repository.save(quiz);

            repository.deleteById(quiz.getId());

            assertThat(repository.findById(quiz.getId())).isEmpty();
        }

        @Test
        @DisplayName("存在しないIDを削除してもエラーにならない")
        void doesNothingWhenIdNotExists() {
            repository.deleteById(UUID.randomUUID());
            // 例外が発生しないことを確認
        }
    }

    @Nested
    @DisplayName("DocumentContext")
    class DocumentContextTests {

        @Test
        @DisplayName("文書コンテキストを保存・取得できる")
        void savesAndRetrievesDocumentContext() {
            DocumentContext context = new DocumentContext("全文テキスト", "要約テキスト", "test.pdf");

            repository.saveDocumentContext(context);

            Optional<DocumentContext> result = repository.getDocumentContext();
            assertThat(result).isPresent();
            assertThat(result.get().getFullText()).isEqualTo("全文テキスト");
            assertThat(result.get().getSummary()).isEqualTo("要約テキスト");
            assertThat(result.get().getFileName()).isEqualTo("test.pdf");
        }

        @Test
        @DisplayName("未保存の場合はemptyを返す")
        void returnsEmptyWhenNoContext() {
            assertThat(repository.getDocumentContext()).isEmpty();
        }
    }

    @Nested
    @DisplayName("clear")
    class Clear {

        @Test
        @DisplayName("全データをクリアする")
        void clearsAllData() {
            repository.save(createSampleQuiz());
            repository.saveDocumentContext(new DocumentContext("text", "summary", "file.pdf"));

            repository.clear();

            assertThat(repository.findAll()).isEmpty();
            assertThat(repository.getDocumentContext()).isEmpty();
        }
    }

    // --- ヘルパーメソッド ---

    private Quiz createSampleQuiz() {
        return new Quiz(
                CreatedBy.AI,
                "テスト問題文",
                List.of("選択肢1", "選択肢2", "選択肢3", "選択肢4"),
                0,
                "解説テキスト",
                List.of(1, 2),
                QuizStatus.GENERATED
        );
    }
}
