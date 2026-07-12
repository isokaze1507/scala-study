ThisBuild / scalaVersion := "3.3.6"
ThisBuild / version      := "0.1.0"
ThisBuild / organization := "feexam"

lazy val root = (project in file("."))
  .settings(
    name := "fe-exam-scala",
    libraryDependencies ++= Seq(
      "com.lihaoyi" %% "ujson" % "4.0.2",
      "org.scalameta" %% "munit" % "1.0.4" % Test
    ),
    testFrameworks += new TestFramework("munit.Framework"),
    run / fork := true,
    run / connectInput := true
  )
