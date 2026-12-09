plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "AdventOfCode"

include(
    "common",
    "aoc2015",
    "aoc2016",
    "aoc2017",
    "aoc2018",
    "aoc2023",
    "aoc2024",
    "aoc2025",
    "aoc2026",
)
