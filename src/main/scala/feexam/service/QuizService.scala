package feexam.service

import feexam.model.{Category, Question, SessionStats}
import scala.util.Random

final class QuizService(allQuestions: List[Question], random: Random = new Random()):

  def questionsFor(category: Option[Category], shuffle: Boolean = true): List[Question] =
    val filtered = category match
      case Some(c) => allQuestions.filter(_.category == c)
      case None    => allQuestions
    if shuffle then random.shuffle(filtered) else filtered

  def grade(question: Question, selectedIndex: Int, stats: SessionStats): (Boolean, SessionStats) =
    val correct = question.isCorrect(selectedIndex)
    (correct, stats.record(question, selectedIndex))

  def categoriesWithCounts: List[(Category, Int)] =
    Category.all.map { c =>
      c -> allQuestions.count(_.category == c)
    }.filter(_._2 > 0)

  def totalCount: Int = allQuestions.size
