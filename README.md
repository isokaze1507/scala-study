# 基本情報技術者試験 学習アプリ（Scala CLI）

基本情報技術者試験（FE）の**午前試験**を想定した、ターミナル上で動く四択学習アプリです。

- 分野別学習 / ランダム演習
- 正誤判定と解説
- セッション中の成績集計（分野別）

問題は **IPA 公式過去問の転載ではなく、学習用のオリジナル例題**です。

## 必要環境

- JDK 21 以上
- sbt

macOS（Homebrew）の例:

```bash
brew install openjdk@21 sbt
export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"
export JAVA_HOME="/opt/homebrew/opt/openjdk@21"
```

## 起動方法

```bash
cd ~/workspace/fe-exam-scala
export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"
export JAVA_HOME="/opt/homebrew/opt/openjdk@21"
sbt run
```

テスト:

```bash
sbt test
```

## メニュー

| 番号 | 内容 |
|------|------|
| 1 | 分野別学習 |
| 2 | ランダム演習（全分野） |
| 3 | 今回の成績を表示 |
| 4 | 終了 |

解答は `ア` `イ` `ウ` `エ`、または `1`〜`4`（あるいは `a`〜`d`）。途中で `q` を入力すると演習を中断します。

## 分野

| ID | 表示名 |
|----|--------|
| basic_theory | 基礎理論 |
| computer_system | コンピュータシステム |
| technology | 技術要素 |
| development | 開発技術 |
| management | マネジメント |
| strategy | ストラテジ |

## 問題の追加

`src/main/resources/questions.json` に次の形式で追記してください。

```json
{
  "id": "bt-007",
  "category": "basic_theory",
  "stem": "問題文",
  "choices": ["選択肢1", "選択肢2", "選択肢3", "選択肢4"],
  "correctIndex": 0,
  "explanation": "解説文"
}
```

`correctIndex` は 0 がア、1 がイ、2 がウ、3 がエです。

## プロジェクト構成

```
src/main/scala/feexam/
  Main.scala
  model/       … Category, Question, SessionStats
  data/        … QuestionRepository（JSON 読込）
  service/     … QuizService（出題・採点）
  ui/          … Cli（対話 UI）
src/main/resources/questions.json
src/test/scala/feexam/QuizServiceSpec.scala
```

## ライセンス・注意

本アプリの例題は学習目的のオリジナルです。公式試験問題の著作権は IPA 等に帰属します。本番試験の対策には公式シラバス・市販の過去問題集も併用してください。
