package feexam.ui

import feexam.model.{Category, Question, SessionStats}
import feexam.service.QuizService
import scala.io.StdIn

final class Cli(quiz: QuizService):

  private var stats: SessionStats = SessionStats()

  def run(): Unit =
    println()
    println("========================================")
    println("  基本情報技術者試験 学習アプリ")
    println("  （午前・四択 / オリジナル例題）")
    println("========================================")
    println(s"登録問題数: ${quiz.totalCount} 問")
    loop()

  private def readInput(): Option[String] =
    Option(StdIn.readLine()).map(_.trim)

  private def loop(): Unit =
    var running = true
    while running do
      printMainMenu()
      readInput() match
        case None =>
          println()
          println("入力終了を検出したため終了します。")
          running = false
        case Some("1") => runCategoryQuiz()
        case Some("2") => runRandomQuiz()
        case Some("3") => showStats()
        case Some("4") | Some("q") | Some("Q") =>
          println("お疲れさまでした。学習を終了します。")
          running = false
        case Some(other) =>
          println(s"無効な入力です: $other")

  private def printMainMenu(): Unit =
    println()
    println("--- メインメニュー ---")
    println("  1) 分野別学習")
    println("  2) ランダム演習（全分野）")
    println("  3) 今回の成績を表示")
    println("  4) 終了")
    print("番号を入力 > ")

  private def runCategoryQuiz(): Unit =
    val counts = quiz.categoriesWithCounts
    if counts.isEmpty then
      println("問題がありません。")
      return
    println()
    println("--- 分野を選択 ---")
    counts.zipWithIndex.foreach { case ((cat, n), i) =>
      println(f"  ${i + 1}) ${cat.displayName}%-12s ($n 問)")
    }
    println("  0) キャンセル")
    print("番号を入力 > ")
    readInput() match
      case None | Some("0") => ()
      case Some(s) =>
        s.toIntOption match
          case Some(n) if n >= 1 && n <= counts.size =>
            val (cat, _) = counts(n - 1)
            startQuiz(quiz.questionsFor(Some(cat)), s"【${cat.displayName}】")
          case _ =>
            println("無効な入力です。")

  private def runRandomQuiz(): Unit =
    startQuiz(quiz.questionsFor(None), "【ランダム演習】")

  private def startQuiz(questions: List[Question], title: String): Unit =
    if questions.isEmpty then
      println("出題できる問題がありません。")
      return
    println()
    println(s"$title ${questions.size} 問を出題します。途中で q を入力すると中断します。")
    var interrupted = false
    var i = 0
    while i < questions.size && !interrupted do
      val q = questions(i)
      interrupted = !askOne(i + 1, questions.size, q)
      i += 1
    if !interrupted then
      println()
      println("このセットの出題が終了しました。")
    showStats()

  /** @return false if user quit mid-quiz */
  private def askOne(num: Int, total: Int, q: Question): Boolean =
    println()
    println(s"---- 問題 $num / $total  [${q.category.displayName}] ----")
    println(q.stem)
    println()
    q.choiceLabels.zip(q.choices).foreach { case (label, text) =>
      println(s"  $label) $text")
    }
    println()
    print("解答（ア/イ/ウ/エ または 1-4、中断は q）> ")
    readInput().map(_.toLowerCase) match
      case None =>
        println()
        println("入力終了のため演習を中断します。")
        false
      case Some("q") =>
        println("演習を中断しました。")
        false
      case Some(input) =>
        parseChoice(input) match
          case None =>
            println("入力が不正です。この問題はスキップします。")
            true
          case Some(idx) =>
            val (correct, newStats) = quiz.grade(q, idx, stats)
            stats = newStats
            if correct then
              println(s"○ 正解！（${q.correctLabel}）")
            else
              println(s"× 不正解。正解は（${q.correctLabel}） ${q.choices(q.correctIndex)}")
            println()
            println(s"【解説】${q.explanation}")
            true

  private def parseChoice(input: String): Option[Int] =
    input match
      case "ア" | "あ" | "a" | "1" => Some(0)
      case "イ" | "い" | "b" | "2" => Some(1)
      case "ウ" | "う" | "c" | "3" => Some(2)
      case "エ" | "え" | "d" | "4" => Some(3)
      case _                       => None

  private def showStats(): Unit =
    println()
    println("--- 今回の成績 ---")
    stats.summaryLines.foreach(println)
