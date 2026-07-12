package feexam

import feexam.data.QuestionRepository
import feexam.model.{Category, Question, SessionStats}
import feexam.service.QuizService
import scala.util.Random

class QuizServiceSpec extends munit.FunSuite:

  private val sampleQuestions: List[Question] = List(
    Question(
      id = "t1",
      category = Category.BasicTheory,
      stem = "sample1",
      choices = Vector("a", "b", "c", "d"),
      correctIndex = 0,
      explanation = "e1"
    ),
    Question(
      id = "t2",
      category = Category.Technology,
      stem = "sample2",
      choices = Vector("a", "b", "c", "d"),
      correctIndex = 2,
      explanation = "e2"
    ),
    Question(
      id = "t3",
      category = Category.BasicTheory,
      stem = "sample3",
      choices = Vector("a", "b", "c", "d"),
      correctIndex = 1,
      explanation = "e3"
    )
  )

  test("questionsFor filters by category") {
    val quiz = new QuizService(sampleQuestions, new Random(0))
    val basic = quiz.questionsFor(Some(Category.BasicTheory), shuffle = false)
    assertEquals(basic.map(_.id), List("t1", "t3"))
  }

  test("questionsFor with None returns all") {
    val quiz = new QuizService(sampleQuestions, new Random(0))
    val all = quiz.questionsFor(None, shuffle = false)
    assertEquals(all.size, 3)
  }

  test("grade returns true for correct answer and updates stats") {
    val quiz = new QuizService(sampleQuestions)
    val q = sampleQuestions.head
    val (ok, stats) = quiz.grade(q, 0, SessionStats())
    assertEquals(ok, true)
    assertEquals(stats.total, 1)
    assertEquals(stats.correctCount, 1)
  }

  test("grade returns false for wrong answer") {
    val quiz = new QuizService(sampleQuestions)
    val q = sampleQuestions.head
    val (ok, stats) = quiz.grade(q, 3, SessionStats())
    assertEquals(ok, false)
    assertEquals(stats.correctCount, 0)
    assertEquals(stats.wrongCount, 1)
  }

  test("SessionStats aggregates by category") {
    var stats = SessionStats()
    stats = stats.record(sampleQuestions(0), 0) // correct basic
    stats = stats.record(sampleQuestions(1), 0) // wrong tech
    stats = stats.record(sampleQuestions(2), 1) // correct basic
    val by = stats.byCategory
    assertEquals(by(Category.BasicTheory), (2, 2))
    assertEquals(by(Category.Technology), (0, 1))
    assert(math.abs(stats.accuracyPercent - 200.0 / 3) < 0.01)
  }

  test("load questions.json from classpath") {
    val qs = QuestionRepository.loadFromClasspath()
    assert(qs.size >= 30)
    assert(Category.all.forall(c => qs.exists(_.category == c)))
    qs.foreach { q =>
      assertEquals(q.choices.size, 4)
      assert(q.correctIndex >= 0 && q.correctIndex < 4)
    }
  }

  test("Category.fromId") {
    assertEquals(Category.fromId("basic_theory"), Some(Category.BasicTheory))
    assertEquals(Category.fromId("unknown"), None)
  }
