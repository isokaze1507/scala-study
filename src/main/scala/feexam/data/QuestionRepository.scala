package feexam.data

import feexam.model.{Category, Question}
import scala.io.Source
import scala.util.Using

object QuestionRepository:

  def loadFromClasspath(resourceName: String = "questions.json"): List[Question] =
    val stream = Option(getClass.getClassLoader.getResourceAsStream(resourceName))
      .getOrElse(throw new IllegalStateException(s"Resource not found: $resourceName"))
    val json =
      Using.resource(Source.fromInputStream(stream, "UTF-8"))(_.mkString)
    parse(json)

  def parse(json: String): List[Question] =
    val root = ujson.read(json)
    root.arr.toList.map(parseQuestion)

  private def parseQuestion(v: ujson.Value): Question =
    val obj = v.obj
    val categoryId = obj("category").str
    val category = Category
      .fromId(categoryId)
      .getOrElse(throw new IllegalArgumentException(s"Unknown category: $categoryId"))
    val choices = obj("choices").arr.map(_.str).toVector
    Question(
      id = obj("id").str,
      category = category,
      stem = obj("stem").str,
      choices = choices,
      correctIndex = obj("correctIndex").num.toInt,
      explanation = obj("explanation").str
    )
