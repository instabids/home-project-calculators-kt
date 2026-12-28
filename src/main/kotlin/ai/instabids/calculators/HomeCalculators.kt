package ai.instabids.calculators

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Zero-dependency pure-math residential trade geometry, sizing, and material-quantity calculators.
 * Maintained openly by InstaBids Labs, Inc. (MIT License). Physical quantities only — zero pricing.
 */
object HomeCalculators {

    /** Semantic version of the `home-project-calculators-kt` artifact. */
    const val PACKAGE_VERSION: String = "1.0.0"

    /** Aligned Open Home Quote Standard (OHQS) specification snapshot version. */
    const val OHQS_VERSION: String = "1.7.0"

    private const val GAL_PER_CU_FT = 7.480519
    private const val LITERS_PER_GAL = 3.785412
    private const val SQFT_PER_ACRE = 43560.0
    private const val SQFT_PER_SQ_M = 10.76391
    private const val CUFT_PER_CU_YD = 27.0
    private const val CUFT_PER_CU_M = 35.314667

    /** Metadata describing one bundled pure-math residential sizing calculator. */
    data class CalculatorInfo(
        val slug: String,
        val method: String,
        val category: String,
        val webUrl: String,
    )

    /** Result of [roofPitch]. */
    data class RoofPitchResult(
        val pitchRatio: String,
        val risePer12: Double,
        val angleDegrees: Double,
        val slopePercent: Double,
        val pitchMultiplier: Double,
    )

    /** Result of [roofSquares]. */
    data class RoofSquaresResult(
        val pitchMultiplier: Double,
        val slopedSqFt: Double,
        val totalSqFtWithWaste: Double,
        val roofingSquares: Double,
        val shingleBundles: Int,
        val underlaymentRolls: Int,
    )

    /** Result of [sidingMaterials]. */
    data class SidingMaterialsResult(
        val netSqFt: Double,
        val totalSqFtWithWaste: Double,
        val sidingSquares: Double,
        val panelsNeeded: Int,
    )

    /** Result of [gutterDownspoutSizing]. */
    data class GutterDownspoutResult(
        val roofDrainageSqFt: Double,
        val peakRunoffGpm: Double,
        val recommendedDownspouts: Int,
    )

    /** Result of [concreteSlab]. */
    data class ConcreteSlabResult(
        val areaSqFt: Double,
        val baseCubicFeet: Double,
        val totalCubicFeet: Double,
        val totalCubicYards: Double,
        val bags60Lb: Int,
        val bags80Lb: Int,
    )

    /** Result of [sonotubeConcrete]. */
    data class SonotubeConcreteResult(
        val tubeCount: Int,
        val cubicFeetPerTube: Double,
        val totalCubicFeet: Double,
        val totalCubicYards: Double,
        val bags80Lb: Int,
    )

    /** Result of [asphaltTonnage]. */
    data class AsphaltTonnageResult(
        val areaSqFt: Double,
        val cubicYards: Double,
        val estimatedTons: Double,
    )

    /** Result of [deckBoards]. */
    data class DeckBoardsResult(
        val deckAreaSqFt: Double,
        val boardRows: Int,
        val totalLinearFeet: Double,
        val boardsNeeded: Int,
    )

    /** Result of [railingBalusters]. */
    data class RailingBalustersResult(
        val balustersNeeded: Int,
        val actualClearSpacingIn: Double,
        val onCenterSpacingIn: Double,
    )

    /** Result of [fenceMaterials]. */
    data class FenceMaterialsResult(
        val sections: Int,
        val postsNeeded: Int,
        val railsNeeded: Int,
        val picketsNeeded: Int,
        val concreteBagsNeeded: Int,
    )

    /** Result of [boardFeet]. */
    data class BoardFeetResult(
        val boardFeetPerPiece: Double,
        val totalBoardFeet: Double,
        val quantity: Int,
    )

    /** Result of [stairGeometry]. */
    data class StairGeometryResult(
        val riserCount: Int,
        val actualRiserIn: Double,
        val treadCount: Int,
        val treadDepthIn: Double,
        val totalRunIn: Double,
        val stringerLengthIn: Double,
    )

    /** Result of [wheelchairRampSlope]. */
    data class WheelchairRampResult(
        val slopeRatio: String,
        val runInches: Double,
        val runFeet: Double,
        val angleDegrees: Double,
        val intermediateLandings: Int,
    )

    /** Result of [paintCoverage]. */
    data class PaintCoverageResult(
        val netAreaSqFt: Double,
        val totalCoatAreaSqFt: Double,
        val exactGallons: Double,
        val gallonsToBuy: Int,
        val quartsEquivalent: Int,
    )

    /** Result of [drywallSheets]. */
    data class DrywallSheetsResult(
        val totalAreaSqFt: Double,
        val sheetAreaSqFt: Double,
        val sheetsNeeded: Int,
        val jointTapeFeet: Int,
        val screwsEstimated: Int,
    )

    /** Result of [tileAndMortar]. */
    data class TileAndMortarResult(
        val totalAreaSqFt: Double,
        val tilesNeeded: Int,
        val thinset50LbBags: Int,
        val grout10LbBags: Int,
    )

    /** Result of [backsplashTile]. */
    data class BacksplashTileResult(
        val netAreaSqFt: Double,
        val totalAreaSqFt: Double,
        val tilesNeeded: Int,
    )

    /** Result of [hardwoodFlooring]. */
    data class HardwoodFlooringResult(
        val netAreaSqFt: Double,
        val totalAreaSqFt: Double,
        val boxesNeeded: Int,
    )

    /** Result of [carpetArea]. */
    data class CarpetAreaResult(
        val totalSqFt: Double,
        val totalSqYd: Double,
        val linearFeetOfRoll: Double,
    )

    /** Result of [atticInsulation]. */
    data class AtticInsulationResult(
        val addedRValue: Double,
        val addedDepthIn: Double,
        val bagsNeeded: Int,
    )

    /** Result of [btuHvacSizing]. */
    data class BtuHvacResult(
        val estimatedBtuPerHr: Int,
        val estimatedTons: Double,
        val nominalHalfTonStep: Double,
    )

    /** Result of [cfmAirflow]. */
    data class CfmAirflowResult(
        val roomVolumeCuFt: Double,
        val requiredCfm: Double,
    )

    /** Result of [bathroomExhaustFan]. */
    data class BathroomExhaustFanResult(
        val cfmByArea: Double,
        val cfmBy8Ach: Double,
        val recommendedMinCfm: Int,
    )

    /** Result of [dehumidifierSizing]. */
    data class DehumidifierResult(
        val areaSqFt: Double,
        val dampness: String,
        val recommendedPintsPerDay: Int,
    )

    /** Result of [waterHeaterSizing]. */
    data class WaterHeaterResult(
        val occupants: Int,
        val peakDemandGpm: Double,
        val recommendedTankFhrGallons: Int,
    )

    /** Result of [electricalPanelLoad]. */
    data class ElectricalPanelLoadResult(
        val generalConnectedVa: Int,
        val generalDemandVa: Int,
        val totalDemandVa: Int,
        val estimatedAmps: Double,
    )

    /** Result of [solarBatterySizing]. */
    data class SolarBatteryResult(
        val usableKwhRequired: Double,
        val nominalBatteryKwh: Double,
    )

    /** Result of [mulchVolume]. */
    data class MulchVolumeResult(
        val cubicFeet: Double,
        val cubicYards: Double,
        val bagsNeeded: Int,
    )

    /** Result of [gravelVolume]. */
    data class GravelVolumeResult(
        val areaSqFt: Double,
        val cubicYards: Double,
        val estimatedTons: Double,
    )

    /** Result of [artificialTurfArea]. */
    data class ArtificialTurfResult(
        val netAreaSqFt: Double,
        val totalAreaSqFt: Double,
        val rollLinearFeet: Double,
        val infillPounds: Double,
    )

    /** Result of [grassSeed]. */
    data class GrassSeedResult(
        val areaSqFt: Double,
        val seedPounds: Double,
    )

    /** Result of [poolPumpSizing]. */
    data class PoolPumpResult(
        val poolGallons: Double,
        val turnoverHours: Double,
        val requiredGpm: Double,
    )

    /** Result of [squareFootage]. */
    data class SquareFootageResult(
        val squareFeet: Double,
        val squareYards: Double,
        val squareMeters: Double,
        val acres: Double,
    )

    /** Result of [cubicYards]. */
    data class CubicYardsResult(
        val cubicFeet: Double,
        val cubicYards: Double,
        val cubicMeters: Double,
    )

    /** Result of [pipeVolume]. */
    data class PipeVolumeResult(
        val cubicFeet: Double,
        val usGallons: Double,
        val liters: Double,
    )

    /** Result of [tankVolumeCylinder]. */
    data class TankVolumeResult(
        val cubicFeet: Double,
        val usGallons: Double,
        val liters: Double,
    )

    private fun requirePos(v: Double, name: String) {
        require(v.isFinite() && v > 0.0) { "$name must be a finite number > 0" }
    }

    private fun requireNonNeg(v: Double, name: String) {
        require(v.isFinite() && v >= 0.0) { "$name must be a finite number >= 0" }
    }

    private fun roundTo(v: Double, digits: Int): Double =
        BigDecimal.valueOf(v).setScale(digits, RoundingMode.HALF_UP).toDouble()

    private fun ceilClean(v: Double): Int = ceil(roundTo(v, 9)).toInt()

    /** Returns metadata for all 36 bundled pure-math residential sizing calculators. */
    fun listCalculators(): List<CalculatorInfo> = listOf(
        CalculatorInfo("roof-pitch", "roofPitch", "roofing-exterior", "https://instabids.ai/us/calculators/roof-pitch"),
        CalculatorInfo("roof-squares", "roofSquares", "roofing-exterior", "https://instabids.ai/us/calculators/roof-squares"),
        CalculatorInfo("siding-materials", "sidingMaterials", "roofing-exterior", "https://instabids.ai/us/calculators/siding-materials"),
        CalculatorInfo("gutter-downspout-sizing", "gutterDownspoutSizing", "roofing-exterior", "https://instabids.ai/us/calculators/gutter-guards"),
        CalculatorInfo("concrete", "concreteSlab", "concrete-masonry", "https://instabids.ai/us/calculators/concrete"),
        CalculatorInfo("sonotube-concrete", "sonotubeConcrete", "concrete-masonry", "https://instabids.ai/us/calculators/sonotube-concrete"),
        CalculatorInfo("asphalt", "asphaltTonnage", "concrete-masonry", "https://instabids.ai/us/calculators/asphalt"),
        CalculatorInfo("deck-boards", "deckBoards", "decking-fencing-carpentry", "https://instabids.ai/us/calculators/deck-boards"),
        CalculatorInfo("railing-baluster", "railingBalusters", "decking-fencing-carpentry", "https://instabids.ai/us/calculators/railing-baluster"),
        CalculatorInfo("fence-materials", "fenceMaterials", "decking-fencing-carpentry", "https://instabids.ai/us/calculators/fence-materials"),
        CalculatorInfo("board-foot", "boardFeet", "decking-fencing-carpentry", "https://instabids.ai/us/calculators/board-foot"),
        CalculatorInfo("stair-geometry", "stairGeometry", "decking-fencing-carpentry", "https://instabids.ai/us/calculators"),
        CalculatorInfo("wheelchair-ramp-slope", "wheelchairRampSlope", "decking-fencing-carpentry", "https://instabids.ai/us/calculators/wheelchair-ramp-slope"),
        CalculatorInfo("paint", "paintCoverage", "interior-finishes", "https://instabids.ai/us/calculators/paint"),
        CalculatorInfo("drywall", "drywallSheets", "interior-finishes", "https://instabids.ai/us/calculators/drywall"),
        CalculatorInfo("tile-grout-mortar", "tileAndMortar", "interior-finishes", "https://instabids.ai/us/calculators/tile-grout-mortar"),
        CalculatorInfo("backsplash-tile", "backsplashTile", "interior-finishes", "https://instabids.ai/us/calculators/backsplash-tile"),
        CalculatorInfo("hardwood-flooring", "hardwoodFlooring", "interior-finishes", "https://instabids.ai/us/calculators/hardwood-flooring"),
        CalculatorInfo("carpet", "carpetArea", "interior-finishes", "https://instabids.ai/us/calculators/carpet"),
        CalculatorInfo("attic-insulation-sizing", "atticInsulation", "interior-finishes", "https://instabids.ai/us/calculators/attic-insulation-sizing"),
        CalculatorInfo("btu-hvac-sizing", "btuHvacSizing", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/btu-hvac-sizing"),
        CalculatorInfo("cfm-airflow", "cfmAirflow", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/cfm-airflow"),
        CalculatorInfo("bathroom-exhaust-fan", "bathroomExhaustFan", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/bathroom-exhaust-fan"),
        CalculatorInfo("dehumidifier-sizing", "dehumidifierSizing", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/dehumidifier-sizing"),
        CalculatorInfo("water-heater-sizing", "waterHeaterSizing", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/water-heater-sizing"),
        CalculatorInfo("electrical-panel-load", "electricalPanelLoad", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/electrical-panel-load"),
        CalculatorInfo("solar-battery-sizing", "solarBatterySizing", "hvac-plumbing-electrical", "https://instabids.ai/us/calculators/solar-battery-sizing"),
        CalculatorInfo("mulch", "mulchVolume", "landscaping-pool", "https://instabids.ai/us/calculators/mulch"),
        CalculatorInfo("gravel", "gravelVolume", "landscaping-pool", "https://instabids.ai/us/calculators/gravel"),
        CalculatorInfo("artificial-turf", "artificialTurfArea", "landscaping-pool", "https://instabids.ai/us/calculators/artificial-turf"),
        CalculatorInfo("grass-seed", "grassSeed", "landscaping-pool", "https://instabids.ai/us/calculators/grass-seed"),
        CalculatorInfo("pool-pump-sizing", "poolPumpSizing", "landscaping-pool", "https://instabids.ai/us/calculators/pool-pump-sizing"),
        CalculatorInfo("square-footage", "squareFootage", "geometry-volume", "https://instabids.ai/us/calculators/square-footage"),
        CalculatorInfo("cubic-yard", "cubicYards", "geometry-volume", "https://instabids.ai/us/calculators/cubic-yard"),
        CalculatorInfo("pipe-volume", "pipeVolume", "geometry-volume", "https://instabids.ai/us/calculators/pipe-volume"),
        CalculatorInfo("tank-volume", "tankVolumeCylinder", "geometry-volume", "https://instabids.ai/us/calculators/tank-volume"),
    )

    /** Computes roof pitch ratio, angle, slope percent, and area multiplier. */
    fun roofPitch(riseIn: Double, runIn: Double = 12.0): RoofPitchResult {
        requireNonNeg(riseIn, "riseIn")
        requirePos(runIn, "runIn")
        val ratio12 = (riseIn / runIn) * 12.0
        val angleDeg = atan2(riseIn, runIn) * (180.0 / Math.PI)
        val slopePct = (riseIn / runIn) * 100.0
        val mult = hypot(riseIn, runIn) / runIn
        val roundedRatio = roundTo(ratio12, 2)
        return RoofPitchResult("$roundedRatio/12", roundedRatio, roundTo(angleDeg, 2), roundTo(slopePct, 2), roundTo(mult, 4))
    }

    /** Computes sloped roof area, roofing squares, shingle bundles, and underlayment rolls. */
    fun roofSquares(
        footprintSqFt: Double,
        pitchRisePer12: Double,
        wastePercent: Double = 10.0,
        bundlesPerSquare: Int = 3,
        underlaymentSqFtPerRoll: Double = 400.0,
    ): RoofSquaresResult {
        requirePos(footprintSqFt, "footprintSqFt")
        requireNonNeg(pitchRisePer12, "pitchRisePer12")
        requireNonNeg(wastePercent, "wastePercent")
        require(bundlesPerSquare > 0) { "bundlesPerSquare must be > 0" }
        requirePos(underlaymentSqFtPerRoll, "underlaymentSqFtPerRoll")
        val mult = hypot(pitchRisePer12, 12.0) / 12.0
        val sloped = footprintSqFt * mult
        val total = sloped * (1.0 + wastePercent / 100.0)
        val squares = total / 100.0
        return RoofSquaresResult(
            roundTo(mult, 4),
            roundTo(sloped, 2),
            roundTo(total, 2),
            roundTo(squares, 2),
            ceil(squares * bundlesPerSquare).toInt(),
            ceil(total / underlaymentSqFtPerRoll).toInt(),
        )
    }

    /** Computes net exterior wall area, siding squares, and panel count. */
    fun sidingMaterials(
        wallAreaSqFt: Double,
        openingsSqFt: Double = 0.0,
        wastePercent: Double = 10.0,
        panelCoverageSqFt: Double = 10.0,
    ): SidingMaterialsResult {
        requirePos(wallAreaSqFt, "wallAreaSqFt")
        requireNonNeg(openingsSqFt, "openingsSqFt")
        require(openingsSqFt < wallAreaSqFt) { "openingsSqFt must be < wallAreaSqFt" }
        requireNonNeg(wastePercent, "wastePercent")
        requirePos(panelCoverageSqFt, "panelCoverageSqFt")
        val net = wallAreaSqFt - openingsSqFt
        val total = net * (1.0 + wastePercent / 100.0)
        return SidingMaterialsResult(roundTo(net, 2), roundTo(total, 2), roundTo(total / 100.0, 2), ceil(total / panelCoverageSqFt).toInt())
    }

    /** Computes peak roof drainage runoff and minimum downspout count. */
    fun gutterDownspoutSizing(
        roofDrainageSqFt: Double,
        rainfallInPerHr: Double = 4.0,
        downspoutCapacitySqFt: Double = 600.0,
    ): GutterDownspoutResult {
        requirePos(roofDrainageSqFt, "roofDrainageSqFt")
        requirePos(rainfallInPerHr, "rainfallInPerHr")
        requirePos(downspoutCapacitySqFt, "downspoutCapacitySqFt")
        val gpm = roofDrainageSqFt * rainfallInPerHr * 0.01039
        return GutterDownspoutResult(roundTo(roofDrainageSqFt, 2), roundTo(gpm, 2), max(1, ceil(roofDrainageSqFt / downspoutCapacitySqFt).toInt()))
    }

    /** Computes rectangular concrete slab volume and ASTM C387 bag counts. */
    fun concreteSlab(
        lengthFt: Double,
        widthFt: Double,
        thicknessIn: Double,
        wastePercent: Double = 10.0,
    ): ConcreteSlabResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(thicknessIn, "thicknessIn")
        requireNonNeg(wastePercent, "wastePercent")
        val baseCuFt = lengthFt * widthFt * (thicknessIn / 12.0)
        val totalCuFt = baseCuFt * (1.0 + wastePercent / 100.0)
        return ConcreteSlabResult(
            roundTo(lengthFt * widthFt, 2),
            roundTo(baseCuFt, 2),
            roundTo(totalCuFt, 2),
            roundTo(totalCuFt / CUFT_PER_CU_YD, 3),
            ceil(totalCuFt / 0.45).toInt(),
            ceil(totalCuFt / 0.60).toInt(),
        )
    }

    /** Computes cylindrical pier (Sonotube) concrete volume and 80 lb bag counts. */
    fun sonotubeConcrete(
        diameterIn: Double,
        depthIn: Double,
        tubeCount: Int,
        wastePercent: Double = 10.0,
    ): SonotubeConcreteResult {
        requirePos(diameterIn, "diameterIn")
        requirePos(depthIn, "depthIn")
        require(tubeCount > 0) { "tubeCount must be > 0" }
        requireNonNeg(wastePercent, "wastePercent")
        val dFt = diameterIn / 12.0
        val hFt = depthIn / 12.0
        val perTube = Math.PI * (dFt / 2.0).pow(2.0) * hFt
        val total = perTube * tubeCount * (1.0 + wastePercent / 100.0)
        return SonotubeConcreteResult(tubeCount, roundTo(perTube, 3), roundTo(total, 3), roundTo(total / CUFT_PER_CU_YD, 3), ceil(total / 0.60).toInt())
    }

    /** Computes compacted hot-mix asphalt volume and short-tonnage. */
    fun asphaltTonnage(
        lengthFt: Double,
        widthFt: Double,
        compactedDepthIn: Double,
        densityLbPerCuFt: Double = 145.0,
        wastePercent: Double = 5.0,
    ): AsphaltTonnageResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(compactedDepthIn, "compactedDepthIn")
        requirePos(densityLbPerCuFt, "densityLbPerCuFt")
        requireNonNeg(wastePercent, "wastePercent")
        val cuft = lengthFt * widthFt * (compactedDepthIn / 12.0) * (1.0 + wastePercent / 100.0)
        val tons = (cuft * densityLbPerCuFt) / 2000.0
        return AsphaltTonnageResult(roundTo(lengthFt * widthFt, 2), roundTo(cuft / CUFT_PER_CU_YD, 3), roundTo(tons, 2))
    }

    /** Computes deck board courses, linear footage, and whole board count. */
    fun deckBoards(
        deckLengthFt: Double,
        deckWidthFt: Double,
        boardWidthIn: Double = 5.5,
        boardGapIn: Double = 0.125,
        boardLengthFt: Double = 12.0,
        wastePercent: Double = 10.0,
    ): DeckBoardsResult {
        requirePos(deckLengthFt, "deckLengthFt")
        requirePos(deckWidthFt, "deckWidthFt")
        requirePos(boardWidthIn, "boardWidthIn")
        requireNonNeg(boardGapIn, "boardGapIn")
        requirePos(boardLengthFt, "boardLengthFt")
        requireNonNeg(wastePercent, "wastePercent")
        val rows = ceil((deckWidthFt * 12.0) / (boardWidthIn + boardGapIn)).toInt()
        val totalLinFt = rows * deckLengthFt * (1.0 + wastePercent / 100.0)
        return DeckBoardsResult(roundTo(deckLengthFt * deckWidthFt, 2), rows, roundTo(totalLinFt, 2), ceil(totalLinFt / boardLengthFt).toInt())
    }

    /** Computes guard railing baluster count and equalized spacing. */
    fun railingBalusters(
        railingLengthFt: Double,
        balusterWidthIn: Double = 1.5,
        maxClearSpacingIn: Double = 4.0,
    ): RailingBalustersResult {
        requirePos(railingLengthFt, "railingLengthFt")
        requirePos(balusterWidthIn, "balusterWidthIn")
        requirePos(maxClearSpacingIn, "maxClearSpacingIn")
        val runIn = railingLengthFt * 12.0
        val n = max(1, ceil((runIn - maxClearSpacingIn) / (balusterWidthIn + maxClearSpacingIn)).toInt())
        val gap = (runIn - n * balusterWidthIn) / (n + 1)
        return RailingBalustersResult(n, roundTo(gap, 3), roundTo(gap + balusterWidthIn, 3))
    }

    /** Computes fence sections, posts, rails, pickets, and footing concrete bags. */
    fun fenceMaterials(
        runLengthFt: Double,
        postSpacingFt: Double = 8.0,
        railsPerSection: Int = 3,
        picketWidthIn: Double = 5.5,
        picketGapIn: Double = 0.25,
        concreteBagsPerPost: Int = 2,
        wastePercent: Double = 10.0,
    ): FenceMaterialsResult {
        requirePos(runLengthFt, "runLengthFt")
        requirePos(postSpacingFt, "postSpacingFt")
        require(railsPerSection > 0) { "railsPerSection must be > 0" }
        requirePos(picketWidthIn, "picketWidthIn")
        requireNonNeg(picketGapIn, "picketGapIn")
        require(concreteBagsPerPost >= 0) { "concreteBagsPerPost must be >= 0" }
        requireNonNeg(wastePercent, "wastePercent")
        val sections = ceil(runLengthFt / postSpacingFt).toInt()
        val posts = sections + 1
        val basePickets = ceil((runLengthFt * 12.0) / (picketWidthIn + picketGapIn))
        val totalPickets = ceil(basePickets * (1.0 + wastePercent / 100.0)).toInt()
        return FenceMaterialsResult(sections, posts, sections * railsPerSection, totalPickets, posts * concreteBagsPerPost)
    }

    /** Computes lumber board-foot volume for nominal dimensions and quantity. */
    fun boardFeet(thicknessIn: Double, widthIn: Double, lengthFt: Double, quantity: Int = 1): BoardFeetResult {
        requirePos(thicknessIn, "thicknessIn")
        requirePos(widthIn, "widthIn")
        requirePos(lengthFt, "lengthFt")
        require(quantity > 0) { "quantity must be > 0" }
        val perPiece = (thicknessIn * widthIn * lengthFt) / 12.0
        return BoardFeetResult(roundTo(perPiece, 3), roundTo(perPiece * quantity, 3), quantity)
    }

    /** Computes straight stair riser count, actual riser height, run, and stringer length. */
    fun stairGeometry(totalRiseIn: Double, targetRiserIn: Double = 7.25, treadDepthIn: Double = 10.5): StairGeometryResult {
        requirePos(totalRiseIn, "totalRiseIn")
        requirePos(targetRiserIn, "targetRiserIn")
        requirePos(treadDepthIn, "treadDepthIn")
        val risers = max(1, (totalRiseIn / targetRiserIn).roundToInt())
        val actualRiser = totalRiseIn / risers
        val treads = max(0, risers - 1)
        val totalRun = treads * treadDepthIn
        return StairGeometryResult(risers, roundTo(actualRiser, 3), treads, roundTo(treadDepthIn, 2), roundTo(totalRun, 2), roundTo(hypot(totalRiseIn, totalRun), 2))
    }

    /** Computes wheelchair ramp run length, angle, and intermediate landing count. */
    fun wheelchairRampSlope(
        riseIn: Double,
        slopeRatioDenominator: Double = 12.0,
        maxSingleRunFt: Double = 30.0,
    ): WheelchairRampResult {
        requirePos(riseIn, "riseIn")
        requirePos(slopeRatioDenominator, "slopeRatioDenominator")
        requirePos(maxSingleRunFt, "maxSingleRunFt")
        val runIn = riseIn * slopeRatioDenominator
        val runFt = runIn / 12.0
        val angle = atan2(1.0, slopeRatioDenominator) * (180.0 / Math.PI)
        val landings = max(0, ceil(runFt / maxSingleRunFt).toInt() - 1)
        return WheelchairRampResult("1:${roundTo(slopeRatioDenominator, 1)}", roundTo(runIn, 2), roundTo(runFt, 2), roundTo(angle, 2), landings)
    }

    /** Computes paint coverage area, exact gallons, whole gallons, and quart equivalents. */
    fun paintCoverage(
        wallAreaSqFt: Double,
        coats: Int = 2,
        coverageSqFtPerGallon: Double = 350.0,
        openingsSqFt: Double = 0.0,
    ): PaintCoverageResult {
        requirePos(wallAreaSqFt, "wallAreaSqFt")
        requireNonNeg(openingsSqFt, "openingsSqFt")
        require(openingsSqFt < wallAreaSqFt) { "openingsSqFt must be < wallAreaSqFt" }
        require(coats > 0) { "coats must be > 0" }
        requirePos(coverageSqFtPerGallon, "coverageSqFtPerGallon")
        val net = wallAreaSqFt - openingsSqFt
        val total = net * coats
        val gal = total / coverageSqFtPerGallon
        return PaintCoverageResult(roundTo(net, 2), roundTo(total, 2), roundTo(gal, 2), ceil(gal).toInt(), ceil(gal * 4.0).toInt())
    }

    /** Computes drywall sheet count, joint tape footage, and fastener estimate. */
    fun drywallSheets(
        surfaceAreaSqFt: Double,
        sheetLengthFt: Double = 8.0,
        sheetWidthFt: Double = 4.0,
        wastePercent: Double = 10.0,
    ): DrywallSheetsResult {
        requirePos(surfaceAreaSqFt, "surfaceAreaSqFt")
        requirePos(sheetLengthFt, "sheetLengthFt")
        requirePos(sheetWidthFt, "sheetWidthFt")
        requireNonNeg(wastePercent, "wastePercent")
        val sheetSqFt = sheetLengthFt * sheetWidthFt
        val total = surfaceAreaSqFt * (1.0 + wastePercent / 100.0)
        val sheets = ceilClean(total / sheetSqFt)
        return DrywallSheetsResult(roundTo(total, 2), roundTo(sheetSqFt, 2), sheets, ceil(sheets * (sheetLengthFt + sheetWidthFt)).toInt(), sheets * 32)
    }

    /** Computes tile count, 50 lb thinset mortar bags, and 10 lb grout bags. */
    fun tileAndMortar(
        areaSqFt: Double,
        tileLengthIn: Double,
        tileWidthIn: Double,
        wastePercent: Double = 10.0,
        mortarSqFtPer50LbBag: Double = 80.0,
        groutSqFtPer10LbBag: Double = 100.0,
    ): TileAndMortarResult {
        requirePos(areaSqFt, "areaSqFt")
        requirePos(tileLengthIn, "tileLengthIn")
        requirePos(tileWidthIn, "tileWidthIn")
        requireNonNeg(wastePercent, "wastePercent")
        requirePos(mortarSqFtPer50LbBag, "mortarSqFtPer50LbBag")
        requirePos(groutSqFtPer10LbBag, "groutSqFtPer10LbBag")
        val tileSqFt = (tileLengthIn * tileWidthIn) / 144.0
        val total = areaSqFt * (1.0 + wastePercent / 100.0)
        return TileAndMortarResult(roundTo(total, 2), ceilClean(total / tileSqFt), ceilClean(total / mortarSqFtPer50LbBag), ceilClean(total / groutSqFtPer10LbBag))
    }

    /** Computes kitchen or bath backsplash area and tile count. */
    fun backsplashTile(
        widthIn: Double,
        heightIn: Double,
        tileLengthIn: Double,
        tileWidthIn: Double,
        wastePercent: Double = 15.0,
    ): BacksplashTileResult {
        requirePos(widthIn, "widthIn")
        requirePos(heightIn, "heightIn")
        requirePos(tileLengthIn, "tileLengthIn")
        requirePos(tileWidthIn, "tileWidthIn")
        requireNonNeg(wastePercent, "wastePercent")
        val net = (widthIn * heightIn) / 144.0
        val total = net * (1.0 + wastePercent / 100.0)
        val tileSqFt = (tileLengthIn * tileWidthIn) / 144.0
        return BacksplashTileResult(roundTo(net, 2), roundTo(total, 2), ceilClean(total / tileSqFt))
    }

    /** Computes hardwood or LVP flooring area and box count. */
    fun hardwoodFlooring(
        lengthFt: Double,
        widthFt: Double,
        sqFtPerBox: Double = 20.0,
        wastePercent: Double = 10.0,
    ): HardwoodFlooringResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(sqFtPerBox, "sqFtPerBox")
        requireNonNeg(wastePercent, "wastePercent")
        val net = lengthFt * widthFt
        val total = net * (1.0 + wastePercent / 100.0)
        return HardwoodFlooringResult(roundTo(net, 2), roundTo(total, 2), ceilClean(total / sqFtPerBox))
    }

    /** Computes carpet square footage, square yardage, and roll linear footage. */
    fun carpetArea(
        lengthFt: Double,
        widthFt: Double,
        rollWidthFt: Double = 12.0,
        wastePercent: Double = 10.0,
    ): CarpetAreaResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(rollWidthFt, "rollWidthFt")
        requireNonNeg(wastePercent, "wastePercent")
        val total = lengthFt * widthFt * (1.0 + wastePercent / 100.0)
        return CarpetAreaResult(roundTo(total, 2), roundTo(total / 9.0, 2), roundTo(total / rollWidthFt, 2))
    }

    /** Computes added attic insulation R-value, depth, and bag count. */
    fun atticInsulation(
        atticAreaSqFt: Double,
        targetRValue: Double,
        existingRValue: Double = 0.0,
        rPerInch: Double = 3.5,
        bagCoverageSqFt: Double = 40.0,
    ): AtticInsulationResult {
        requirePos(atticAreaSqFt, "atticAreaSqFt")
        requirePos(targetRValue, "targetRValue")
        requireNonNeg(existingRValue, "existingRValue")
        requirePos(rPerInch, "rPerInch")
        requirePos(bagCoverageSqFt, "bagCoverageSqFt")
        val addedR = max(0.0, targetRValue - existingRValue)
        val addedIn = addedR / rPerInch
        val bags = if (addedR == 0.0) 0 else ceil(atticAreaSqFt / bagCoverageSqFt).toInt()
        return AtticInsulationResult(roundTo(addedR, 1), roundTo(addedIn, 2), bags)
    }

    /** Computes preliminary residential HVAC BTU/hr load and nominal half-ton step. */
    fun btuHvacSizing(
        conditionedSqFt: Double,
        ceilingHeightFt: Double = 8.0,
        btuPerSqFt: Double = 25.0,
    ): BtuHvacResult {
        requirePos(conditionedSqFt, "conditionedSqFt")
        requirePos(ceilingHeightFt, "ceilingHeightFt")
        requirePos(btuPerSqFt, "btuPerSqFt")
        val btu = conditionedSqFt * btuPerSqFt * (ceilingHeightFt / 8.0)
        val tons = btu / 12000.0
        return BtuHvacResult(btu.roundToInt(), roundTo(tons, 2), roundTo(ceil(tons * 2.0) / 2.0, 1))
    }

    /** Computes room volume and required airflow (CFM) for target air changes per hour. */
    fun cfmAirflow(lengthFt: Double, widthFt: Double, heightFt: Double, airChangesPerHour: Double): CfmAirflowResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(heightFt, "heightFt")
        requirePos(airChangesPerHour, "airChangesPerHour")
        val vol = lengthFt * widthFt * heightFt
        return CfmAirflowResult(roundTo(vol, 2), roundTo((vol * airChangesPerHour) / 60.0, 1))
    }

    /** Computes bathroom exhaust fan minimum CFM sizing. */
    fun bathroomExhaustFan(areaSqFt: Double, ceilingHeightFt: Double = 8.0): BathroomExhaustFanResult {
        requirePos(areaSqFt, "areaSqFt")
        requirePos(ceilingHeightFt, "ceilingHeightFt")
        val byAch = (areaSqFt * ceilingHeightFt * 8.0) / 60.0
        val rec = max(50.0, max(areaSqFt, byAch))
        return BathroomExhaustFanResult(roundTo(areaSqFt, 1), roundTo(byAch, 1), ceil(rec).toInt())
    }

    /** Computes residential dehumidifier capacity in pints per day. */
    fun dehumidifierSizing(areaSqFt: Double, dampness: String): DehumidifierResult {
        requirePos(areaSqFt, "areaSqFt")
        val key = dampness.trim().lowercase(Locale.ROOT)
        val factor = when (key) {
            "mild" -> 0.025
            "moderate" -> 0.035
            "very_damp" -> 0.050
            "wet" -> 0.065
            else -> throw IllegalArgumentException("dampness must be one of mild, moderate, very_damp, wet")
        }
        return DehumidifierResult(roundTo(areaSqFt, 2), key, ceil(max(20.0, areaSqFt * factor)).toInt())
    }

    /** Computes peak hot-water flow demand (GPM) and storage-tank First Hour Rating (FHR). */
    fun waterHeaterSizing(
        occupants: Int,
        simultaneousShowers: Int = 2,
        simultaneousFaucets: Int = 1,
        showerGpm: Double = 2.0,
        faucetGpm: Double = 1.0,
    ): WaterHeaterResult {
        require(occupants > 0) { "occupants must be > 0" }
        require(simultaneousShowers >= 0 && simultaneousFaucets >= 0) { "simultaneous fixtures must be >= 0" }
        requirePos(showerGpm, "showerGpm")
        requirePos(faucetGpm, "faucetGpm")
        val gpm = simultaneousShowers * showerGpm + simultaneousFaucets * faucetGpm
        val fhr = max(40, 20 + occupants * 12 + simultaneousShowers * 10)
        return WaterHeaterResult(occupants, roundTo(gpm, 2), fhr)
    }

    /** Computes preliminary residential electrical service demand VA and amperage. */
    fun electricalPanelLoad(
        conditionedSqFt: Double,
        smallApplianceCircuits: Int = 2,
        laundryCircuits: Int = 1,
        fixedAppliancesVa: Double = 0.0,
        voltage: Double = 240.0,
    ): ElectricalPanelLoadResult {
        requirePos(conditionedSqFt, "conditionedSqFt")
        require(smallApplianceCircuits >= 0 && laundryCircuits >= 0) { "circuit counts must be >= 0" }
        requireNonNeg(fixedAppliancesVa, "fixedAppliancesVa")
        requirePos(voltage, "voltage")
        val generalVa = conditionedSqFt * 3.0 + (smallApplianceCircuits + laundryCircuits) * 1500.0
        val demandGeneral = min(3000.0, generalVa) + max(0.0, generalVa - 3000.0) * 0.35
        val totalVa = demandGeneral + fixedAppliancesVa
        return ElectricalPanelLoadResult(generalVa.roundToInt(), demandGeneral.roundToInt(), totalVa.roundToInt(), roundTo(totalVa / voltage, 1))
    }

    /** Computes home backup battery usable and nominal storage capacity (kWh). */
    fun solarBatterySizing(
        dailyLoadKwh: Double,
        backupDays: Double = 1.0,
        depthOfDischarge: Double = 0.85,
        roundTripEfficiency: Double = 0.90,
    ): SolarBatteryResult {
        requirePos(dailyLoadKwh, "dailyLoadKwh")
        requirePos(backupDays, "backupDays")
        requirePos(depthOfDischarge, "depthOfDischarge")
        requirePos(roundTripEfficiency, "roundTripEfficiency")
        require(depthOfDischarge <= 1.0 && roundTripEfficiency <= 1.0) {
            "depthOfDischarge and roundTripEfficiency must be <= 1.0"
        }
        val usable = dailyLoadKwh * backupDays
        val nominal = usable / (depthOfDischarge * roundTripEfficiency)
        return SolarBatteryResult(roundTo(usable, 2), roundTo(nominal, 2))
    }

    /** Computes landscape mulch cubic feet, cubic yards, and bag counts. */
    fun mulchVolume(areaSqFt: Double, depthIn: Double = 3.0, bagCuFt: Double = 2.0): MulchVolumeResult {
        requirePos(areaSqFt, "areaSqFt")
        requirePos(depthIn, "depthIn")
        requirePos(bagCuFt, "bagCuFt")
        val cuft = areaSqFt * (depthIn / 12.0)
        return MulchVolumeResult(roundTo(cuft, 2), roundTo(cuft / CUFT_PER_CU_YD, 3), ceil(cuft / bagCuFt).toInt())
    }

    /** Computes crushed-stone/gravel volume and tonnage. */
    fun gravelVolume(
        lengthFt: Double,
        widthFt: Double,
        depthIn: Double,
        tonsPerCubicYard: Double = 1.4,
        wastePercent: Double = 10.0,
    ): GravelVolumeResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(depthIn, "depthIn")
        requirePos(tonsPerCubicYard, "tonsPerCubicYard")
        requireNonNeg(wastePercent, "wastePercent")
        val cuyd = (lengthFt * widthFt * (depthIn / 12.0) / CUFT_PER_CU_YD) * (1.0 + wastePercent / 100.0)
        return GravelVolumeResult(roundTo(lengthFt * widthFt, 2), roundTo(cuyd, 3), roundTo(cuyd * tonsPerCubicYard, 2))
    }

    /** Computes artificial turf area, roll linear footage, and infill weight. */
    fun artificialTurfArea(
        lengthFt: Double,
        widthFt: Double,
        rollWidthFt: Double = 15.0,
        infillLbsPerSqFt: Double = 1.5,
        wastePercent: Double = 10.0,
    ): ArtificialTurfResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(rollWidthFt, "rollWidthFt")
        requireNonNeg(infillLbsPerSqFt, "infillLbsPerSqFt")
        requireNonNeg(wastePercent, "wastePercent")
        val net = lengthFt * widthFt
        val total = net * (1.0 + wastePercent / 100.0)
        return ArtificialTurfResult(roundTo(net, 2), roundTo(total, 2), roundTo(total / rollWidthFt, 2), roundTo(net * infillLbsPerSqFt, 1))
    }

    /** Computes grass seed mass required for a lawn area and application rate. */
    fun grassSeed(areaSqFt: Double, lbsPer1000SqFt: Double = 5.0): GrassSeedResult {
        requirePos(areaSqFt, "areaSqFt")
        requirePos(lbsPer1000SqFt, "lbsPer1000SqFt")
        return GrassSeedResult(roundTo(areaSqFt, 2), roundTo((areaSqFt / 1000.0) * lbsPer1000SqFt, 2))
    }

    /** Computes minimum swimming pool pump circulation flow rate (GPM). */
    fun poolPumpSizing(poolGallons: Double, turnoverHours: Double = 8.0): PoolPumpResult {
        requirePos(poolGallons, "poolGallons")
        requirePos(turnoverHours, "turnoverHours")
        return PoolPumpResult(roundTo(poolGallons, 1), roundTo(turnoverHours, 2), roundTo(poolGallons / (turnoverHours * 60.0), 2))
    }

    /** Computes rectangular area in square feet, square yards, square meters, and acres. */
    fun squareFootage(lengthFt: Double, widthFt: Double): SquareFootageResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        val sqft = lengthFt * widthFt
        return SquareFootageResult(roundTo(sqft, 2), roundTo(sqft / 9.0, 3), roundTo(sqft / SQFT_PER_SQ_M, 3), roundTo(sqft / SQFT_PER_ACRE, 5))
    }

    /** Computes rectangular prism volume in cubic feet, cubic yards, and cubic meters. */
    fun cubicYards(lengthFt: Double, widthFt: Double, depthFt: Double): CubicYardsResult {
        requirePos(lengthFt, "lengthFt")
        requirePos(widthFt, "widthFt")
        requirePos(depthFt, "depthFt")
        val cuft = lengthFt * widthFt * depthFt
        return CubicYardsResult(roundTo(cuft, 3), roundTo(cuft / CUFT_PER_CU_YD, 3), roundTo(cuft / CUFT_PER_CU_M, 3))
    }

    /** Computes internal fluid volume of a circular pipe. */
    fun pipeVolume(innerDiameterIn: Double, lengthFt: Double): PipeVolumeResult {
        requirePos(innerDiameterIn, "innerDiameterIn")
        requirePos(lengthFt, "lengthFt")
        val dFt = innerDiameterIn / 12.0
        val cuft = Math.PI * (dFt / 2.0).pow(2.0) * lengthFt
        val gal = cuft * GAL_PER_CU_FT
        return PipeVolumeResult(roundTo(cuft, 4), roundTo(gal, 3), roundTo(gal * LITERS_PER_GAL, 3))
    }

    /** Computes internal fluid volume of a vertical cylindrical tank. */
    fun tankVolumeCylinder(diameterFt: Double, heightFt: Double): TankVolumeResult {
        requirePos(diameterFt, "diameterFt")
        requirePos(heightFt, "heightFt")
        val cuft = Math.PI * (diameterFt / 2.0).pow(2.0) * heightFt
        val gal = cuft * GAL_PER_CU_FT
        return TankVolumeResult(roundTo(cuft, 2), roundTo(gal, 2), roundTo(gal * LITERS_PER_GAL, 2))
    }
}
