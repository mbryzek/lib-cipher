name := "lib-cipher"

version := "0.0.97"

// Publishing metadata, the guava pin, the browser-stack exclusions, the compiler gate and the
// root project's test reporting are shared by every lib-* repository and DECLARED in scala-build's
// BryzekLibSettings, which project/plugins.sbt brings in through scala-build-sbt. That file carries
// why each setting is what it is; a change is released there and taken here by a version bump.
BryzekLibSettings.buildSettings("lib-cipher")

ThisBuild / scalaVersion := "3.10.1"

// Every com.bryzek library version from the move off Maven Central on is published to the Maven
// repository at maven.bryzek.com (DES-35972); the versions published before it keep resolving from
// Maven Central, which sbt lists by default.
ThisBuild / resolvers += "Bryzek Maven repository" at "https://maven.bryzek.com"

// The Jackson 2, Jackson 3 and logback security pins are DECLARED in scala-build's BryzekPins
// (scala-build-sbt, through project/plugins.sbt), and asserted by the pin specs under
// src/test/scala/com/bryzek/pins, each a subclass of a scala-build-testkit suite. That file carries
// why each floor is what it is; an advisory bump is released there and taken here by a version bump.
//
// Applied as `dependencyOverrides`, which governs THIS build's resolution only -- sbt writes none
// of it into the published POM -- so it decides what this repo compiles and tests against and
// imposes no floor on a consumer. Jackson 3 is on this classpath through
// lib-util -> logstash-logback-encoder 9; logback arrives only through `scalatestplus-play % Test`.
ThisBuild / dependencyOverrides ++= BryzekPins.jackson2 ++ BryzekPins.jackson3 ++ BryzekPins.logback

lazy val root = project
  .in(file("."))
  .settings(BryzekLibSettings.rootSettings)
  .settings(
    libraryDependencies ++= Seq(
      "com.bryzek" %% "lib-util" % "0.0.98",
      "com.password4j" % "password4j" % "1.8.4",
      "org.springframework.security" % "spring-security-crypto" % "7.2.0",
      "org.mindrot" % "jbcrypt" % "0.4",
      // The pin suites the specs under src/test/scala/com/bryzek/pins subclass. Every dependency of
      // the testkit is Provided, so each suite asserts this build's own resolution.
      "com.bryzek" %% "scala-build-testkit" % "0.0.36" % Test,
      // org.lz4:lz4-java off the test classpath: BryzekLibSettings.lz4Exclusion says why.
      ("org.scalatestplus.play" %% "scalatestplus-play" % "7.0.2" % Test)
        .excludeAll(BryzekLibSettings.lz4Exclusion)
    )
  )
