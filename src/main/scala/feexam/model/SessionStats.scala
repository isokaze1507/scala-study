package feexam.model

final case class AnswerRecord(
  question: Question,
  selectedIndex: Int,
  correct: Boolean
)

/** セッション中の解答履歴と集計 */
final case class SessionStats(results: List[AnswerRecord] = Nil):
  def record(question: Question, selectedIndex: Int): SessionStats =
    val correct = question.isCorrect(selectedIndex)
    copy(results = results :+ AnswerRecord(question, selectedIndex, correct))

  def total: Int = results.size
  def correctCount: Int = results.count(_.correct)
  def wrongCount: Int = total - correctCount

  def accuracyPercent: Double =
    if total == 0 then 0.0
    else correctCount.toDouble / total * 100.0

  def byCategory: Map[Category, (Int, Int)] =
    results
      .groupBy(_.question.category)
      .view
      .mapValues { rs =>
        val c = rs.count(_.correct)
        (c, rs.size)
      }
      .toMap

  def summaryLines: List[String] =
    if total == 0 then
      List("まだ解答した問題がありません。")
    else
      val header = List(
        s"解答数: $total",
        s"正答数: $correctCount",
        s"誤答数: $wrongCount",
        f"正答率: $accuracyPercent%.1f%%",
        "",
        "【分野別】"
      )
      val cats = Category.all.flatMap { cat =>
        byCategory.get(cat).map { case (c, t) =>
          val pct = if t == 0 then 0.0 else c.toDouble / t * 100.0
          f"  ${cat.displayName}: $c / $t  ($pct%.0f%%)"
        }
      }
      header ++ cats
