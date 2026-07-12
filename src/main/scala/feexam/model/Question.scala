package feexam.model

/** 四択問題（ア・イ・ウ・エ） */
final case class Question(
  id: String,
  category: Category,
  stem: String,
  choices: Vector[String],
  correctIndex: Int,
  explanation: String
):
  require(choices.size == 4, s"Question $id must have exactly 4 choices")
  require(correctIndex >= 0 && correctIndex < 4, s"Question $id has invalid correctIndex")

  def choiceLabels: Vector[String] = Vector("ア", "イ", "ウ", "エ")

  def correctLabel: String = choiceLabels(correctIndex)

  def isCorrect(answerIndex: Int): Boolean = answerIndex == correctIndex
