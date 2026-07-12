package feexam.model

/** 基本情報技術者試験（午前）の大分類に対応する分野 */
enum Category(val id: String, val displayName: String):
  case BasicTheory      extends Category("basic_theory", "基礎理論")
  case ComputerSystem   extends Category("computer_system", "コンピュータシステム")
  case Technology       extends Category("technology", "技術要素")
  case Development      extends Category("development", "開発技術")
  case Management       extends Category("management", "マネジメント")
  case Strategy         extends Category("strategy", "ストラテジ")

object Category:
  def fromId(id: String): Option[Category] =
    Category.values.find(_.id == id)

  def all: List[Category] = Category.values.toList
