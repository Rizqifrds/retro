package id.ac.pens.retroquest;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.pens.retroquest.dao.Database;
import id.ac.pens.retroquest.model.Rubric;
import id.ac.pens.retroquest.service.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Uses the installed model, real lecture PDF, and the application's persistence flow. */
@EnabledIfSystemProperty(named = "retroquest.aiTest", matches = "true")
class AiLocalIntegrationTest {
  @Test
  void generateCurriculumAndPersistEvaluationWithRealOllama() throws Exception {
    var ai = new AiService();
    assertTrue(ai.checkConnection().contains("siap"));
    String source = new DocumentService().extract(Path.of("docs/T4 Enkapsulasi.pdf"));
    var curriculum = ai.curriculum(source);
    assertTrue(curriculum.cards().size() >= 2);
    assertEquals(
        100, curriculum.rubric().criteria().stream().mapToInt(Rubric.Criterion::weight).sum());

    var db =
        new Database(
            "jdbc:h2:mem:ai_"
                + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
            "sa",
            "");
    db.initialize();
    var auth = new AuthService(db, "dosen@ai.test=DOSEN-1", "ai.test");
    var teacher = auth.register("Dosen AI", "dosen@ai.test", "Password123!", true, "DOSEN-1");
    var student =
        auth.register("Mahasiswa AI", "nama@student.ai.test", "Password123!", false, "3125521051");
    var service = new QuestService(db);
    long room = service.createClass(teacher, "Uji AI lokal");
    service.join(student, service.classes(teacher).getFirst().text("join_code"), "Code Warrior");
    long module =
        service.saveModule(teacher, room, "Enkapsulasi dari PDF", source, curriculum.cards(), null);
    long quest =
        service.saveQuest(
            teacher,
            0,
            module,
            "Latihan Enkapsulasi",
            "Buat class BankAccount dengan saldo private, deposit, withdraw, dan getter saldo."
                + " Validasi nominal transaksi dan saldo.",
            LocalDateTime.now().plusDays(7),
            "java",
            100,
            Rubric.standard(),
            true);
    long submission = service.submit(student, quest, Path.of("examples/BankAccount.java"));
    try {
      assertTrue(service.evaluate(teacher, submission).contains("tersimpan"));
      var evaluation = service.evaluations(teacher, submission).getFirst();
      assertEquals("SUCCESS", evaluation.text("status"));
      assertFalse(evaluation.text("feedback").isBlank());
      assertEquals("REVIEW_PENDING", service.submissions(teacher, room).getFirst().text("status"));
      assertEquals(0, service.leaderboard(student, room).getFirst().number("exp_total"));
      Path evidence = Path.of("target/ai-local-evidence.json");
      Files.writeString(
          evidence,
          AiService.JSON
              .writerWithDefaultPrettyPrinter()
              .writeValueAsString(
                  Map.of(
                      "curriculum",
                      curriculum,
                      "evaluation",
                      Map.of(
                          "score",
                          evaluation.number("score_draft"),
                          "feedback",
                          evaluation.text("feedback")),
                      "status",
                      "SUCCESS")));
    } finally {
      Files.deleteIfExists(service.submissionFile(teacher, submission));
    }
  }
}
