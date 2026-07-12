package feexam

import feexam.data.QuestionRepository
import feexam.service.QuizService
import feexam.ui.Cli

object Main:
  def main(args: Array[String]): Unit =
    val questions = QuestionRepository.loadFromClasspath()
    val quiz = new QuizService(questions)
    new Cli(quiz).run()
