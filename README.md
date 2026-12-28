# InstaBids Home Project Calculators (Kotlin)

[![Kotlin CI](https://github.com/instabids/home-project-calculators-kt/actions/workflows/ci.yml/badge.svg)](https://github.com/instabids/home-project-calculators-kt/actions/workflows/ci.yml)

Zero-dependency **Kotlin 2.1** (`kotlin-stdlib` only, compiled with `-Werror` for JVM 21 / Android) library implementing all **36 pure-math residential trade geometry, sizing, and material-quantity calculators** plus **Open Home Quote Standard (OHQS `v1.7.0`)** offline data classes and validators (**47** trade forms, **45** 5-module packs, and **57** municipal `.gov` permit overlays across **35 U.S. states + DC**).

Maintained openly by **InstaBids Labs, Inc.** ([instabids.ai](https://instabids.ai)) under the [MIT License](LICENSE). Strictly physical quantities, engineering sizing, and structured scope validation only — **zero invented dollar prices**, zero network calls, zero telemetry.

## 11-Language Pure-Math Parity

Identical rounding and formula outputs across **TypeScript**, **Python**, **Go**, **Swift**, **Rust**, **PHP**, **C# / .NET 8**, **Java 21**, **Ruby**, **Dart 3 / Flutter**, and **Kotlin**.

## Coordinates & Usage

### Maven

```xml
<dependency>
    <groupId>ai.instabids</groupId>
    <artifactId>home-project-calculators-kt</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("ai.instabids:home-project-calculators-kt:1.0.0")
}
```

> Release JARs (`home-project-calculators-kt-1.0.0.jar`, `home-project-calculators-kt-1.0.0-sources.jar`) and `SHA256SUMS.txt` are published directly on [GitHub Releases](https://github.com/instabids/home-project-calculators-kt/releases/tag/v1.0.0).

## Quick Example

```kotlin
import ai.instabids.calculators.HomeCalculators
import ai.instabids.calculators.OhqsValidator

fun main() {
    val slab = HomeCalculators.concreteSlab(
        lengthFt = 20.0,
        widthFt = 10.0,
        thicknessIn = 4.0,
        wastePercent = 10.0,
    )
    println("Cubic yards: ${slab.totalCubicYards}, 80 lb bags: ${slab.bags80Lb}")

    val roof = HomeCalculators.roofSquares(
        footprintSqFt = 2000.0,
        pitchRisePer12 = 6.0,
        wastePercent = 10.0,
    )
    println("Squares: ${roof.roofingSquares}, bundles: ${roof.shingleBundles}")

    println("Bundled calculators: ${HomeCalculators.listCalculators().size}")
}
```

## Included Calculators (36)

- **Roofing & Exterior:** `roofPitch`, `roofSquares`, `sidingMaterials`, `gutterDownspoutSizing`
- **Concrete & Masonry:** `concreteSlab`, `sonotubeConcrete`, `asphaltTonnage`
- **Decking, Fencing & Carpentry:** `deckBoards`, `railingBalusters`, `fenceMaterials`, `boardFeet`, `stairGeometry`, `wheelchairRampSlope`
- **Interior Finishes:** `paintCoverage`, `drywallSheets`, `tileAndMortar`, `backsplashTile`, `hardwoodFlooring`, `carpetArea`, `atticInsulation`
- **HVAC, Plumbing & Electrical:** `btuHvacSizing`, `cfmAirflow`, `bathroomExhaustFan`, `dehumidifierSizing`, `waterHeaterSizing`, `electricalPanelLoad`, `solarBatterySizing`
- **Landscaping & Pool:** `mulchVolume`, `gravelVolume`, `artificialTurfArea`, `grassSeed`, `poolPumpSizing`
- **Geometry & Volume:** `squareFootage`, `cubicYards`, `pipeVolume`, `tankVolumeCylinder`

## OHQS `v1.7.0` Offline Validator (`OhqsValidator`)

- `OhqsValidator.validateForm(form)` — enforces RFC 0001 bilingual `en`/`es` prompts, strictly ascending `order`, `unsureOk = true`, conditional `when` backward references, and zero dollar figures.
- `OhqsValidator.visibleQuestions(form, answers)` — resolves RFC 0001 whole-word conditional visibility across English and Spanish answers.
- `OhqsValidator.validateFiveModulePack(pack)` — checks 5-module trade pack structure (`scopeItems`, `siteMeasurements`, `exclusions`, `questions`) and zero dollar figures.
- `OhqsValidator.validateCityOverlay(overlay)` — checks two-letter state/DC codes (`35` states + `DC`), HTTPS `.gov`/`.fl.us`/`flrules.org` primary sources, required informational disclaimer (`not legal advice`), and zero dollar figures.

## Build & Test

```bash
mvn -B clean test package
```

## Canonical Links

- **Live Calculator Directory (225+ calculators):** [instabids.ai/us/calculators](https://instabids.ai/us/calculators)
- **Open Home Quote Standard (OHQS `v1.7.0`):** [github.com/instabids/open-home-quote-standard](https://github.com/instabids/open-home-quote-standard)
- **InstaBids Open Source Hub:** [instabids.github.io](https://instabids.github.io/)

> InstaBids is an AI-run marketplace for homeowners and property managers: describe a home job once, by chat or through your own AI assistant, add photos, and contractors bid in writing on the same scope, compared apples to apples, with no phone calls or home visits before you pick. Homeowners anywhere in the US can post a job; once you send it, InstaBids finds contractors to bid on it.

## License & Citation

[MIT License](LICENSE) — © 2026 InstaBids Labs, Inc. See [`CITATION.cff`](CITATION.cff) for BibTeX/APA citation metadata.
