package ai.instabids.calculators

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HomeCalculatorsTest {

    @Test
    fun catalogHas36UniqueSlugs() {
        assertEquals("1.0.0", HomeCalculators.PACKAGE_VERSION)
        assertEquals("1.7.0", HomeCalculators.OHQS_VERSION)
        val items = HomeCalculators.listCalculators()
        assertEquals(36, items.size)
        assertEquals(36, items.map { it.slug }.toSet().size)
        assertTrue(items.all { it.webUrl.startsWith("https://instabids.ai/us/calculators") })
    }

    @Test
    fun all36CalculatorsElevenLanguageParity() {
        val rp = HomeCalculators.roofPitch(6.0, 12.0)
        assertEquals(6.0, rp.risePer12)
        assertEquals(26.57, rp.angleDegrees)
        assertEquals(50.0, rp.slopePercent)
        assertEquals(1.118, rp.pitchMultiplier)

        val rs = HomeCalculators.roofSquares(2000.0, 6.0, 10.0, 3, 400.0)
        assertEquals(24.6, rs.roofingSquares)
        assertEquals(74, rs.shingleBundles)
        assertEquals(7, rs.underlaymentRolls)

        val sm = HomeCalculators.sidingMaterials(1200.0, 150.0, 10.0, 10.0)
        assertEquals(1050.0, sm.netSqFt)
        assertEquals(11.55, sm.sidingSquares)
        assertEquals(116, sm.panelsNeeded)

        val gd = HomeCalculators.gutterDownspoutSizing(1500.0, 4.0, 600.0)
        assertEquals(62.34, gd.peakRunoffGpm)
        assertEquals(3, gd.recommendedDownspouts)

        val cs = HomeCalculators.concreteSlab(20.0, 10.0, 4.0, 10.0)
        assertEquals(200.0, cs.areaSqFt)
        assertEquals(2.716, cs.totalCubicYards)
        assertEquals(123, cs.bags80Lb)

        val sc = HomeCalculators.sonotubeConcrete(12.0, 36.0, 4, 10.0)
        assertEquals(4, sc.tubeCount)
        assertEquals(18, sc.bags80Lb)

        val at = HomeCalculators.asphaltTonnage(40.0, 12.0, 3.0, 145.0, 5.0)
        assertEquals(480.0, at.areaSqFt)
        assertEquals(9.14, at.estimatedTons)

        val db = HomeCalculators.deckBoards(16.0, 12.0, 5.5, 0.125, 12.0, 10.0)
        assertEquals(26, db.boardRows)
        assertEquals(39, db.boardsNeeded)

        val rb = HomeCalculators.railingBalusters(10.0, 1.5, 4.0)
        assertEquals(22, rb.balustersNeeded)
        assertTrue(rb.actualClearSpacingIn <= 4.0)

        val fm = HomeCalculators.fenceMaterials(100.0, 8.0, 3, 5.5, 0.25, 2, 10.0)
        assertEquals(13, fm.sections)
        assertEquals(14, fm.postsNeeded)
        assertEquals(39, fm.railsNeeded)
        assertEquals(28, fm.concreteBagsNeeded)

        val bf = HomeCalculators.boardFeet(2.0, 6.0, 10.0, 8)
        assertEquals(10.0, bf.boardFeetPerPiece)
        assertEquals(80.0, bf.totalBoardFeet)

        val sg = HomeCalculators.stairGeometry(108.0, 7.25, 10.5)
        assertEquals(15, sg.riserCount)
        assertEquals(14, sg.treadCount)
        assertEquals(147.0, sg.totalRunIn)

        val wr = HomeCalculators.wheelchairRampSlope(24.0, 12.0, 30.0)
        assertEquals(24.0, wr.runFeet)
        assertEquals(0, wr.intermediateLandings)

        val pc = HomeCalculators.paintCoverage(800.0, 2, 350.0, 100.0)
        assertEquals(700.0, pc.netAreaSqFt)
        assertEquals(4, pc.gallonsToBuy)

        val ds = HomeCalculators.drywallSheets(640.0, 8.0, 4.0, 10.0)
        assertEquals(22, ds.sheetsNeeded)
        assertEquals(704, ds.screwsEstimated)

        val tm = HomeCalculators.tileAndMortar(200.0, 12.0, 12.0, 10.0, 80.0, 100.0)
        assertEquals(220, tm.tilesNeeded)
        assertEquals(3, tm.thinset50LbBags)
        assertEquals(3, tm.grout10LbBags)

        val bt = HomeCalculators.backsplashTile(120.0, 18.0, 6.0, 3.0, 15.0)
        assertEquals(15.0, bt.netAreaSqFt)
        assertEquals(138, bt.tilesNeeded)

        val hf = HomeCalculators.hardwoodFlooring(20.0, 15.0, 20.0, 10.0)
        assertEquals(300.0, hf.netAreaSqFt)
        assertEquals(17, hf.boxesNeeded)

        val ca = HomeCalculators.carpetArea(15.0, 12.0, 12.0, 10.0)
        assertEquals(198.0, ca.totalSqFt)
        assertEquals(22.0, ca.totalSqYd)
        assertEquals(16.5, ca.linearFeetOfRoll)

        val ai = HomeCalculators.atticInsulation(1200.0, 49.0, 14.0, 3.5, 40.0)
        assertEquals(35.0, ai.addedRValue)
        assertEquals(10.0, ai.addedDepthIn)
        assertEquals(30, ai.bagsNeeded)

        val hv = HomeCalculators.btuHvacSizing(2000.0, 8.0, 25.0)
        assertEquals(50000, hv.estimatedBtuPerHr)
        assertEquals(4.5, hv.nominalHalfTonStep)

        val cfm = HomeCalculators.cfmAirflow(20.0, 15.0, 8.0, 6.0)
        assertEquals(2400.0, cfm.roomVolumeCuFt)
        assertEquals(240.0, cfm.requiredCfm)

        val fan = HomeCalculators.bathroomExhaustFan(80.0, 9.0)
        assertEquals(96, fan.recommendedMinCfm)

        val deh = HomeCalculators.dehumidifierSizing(1000.0, "moderate")
        assertEquals(35, deh.recommendedPintsPerDay)

        val wh = HomeCalculators.waterHeaterSizing(4, 2, 1, 2.0, 1.0)
        assertEquals(5.0, wh.peakDemandGpm)
        assertEquals(88, wh.recommendedTankFhrGallons)

        val ep = HomeCalculators.electricalPanelLoad(2000.0, 2, 1, 10000.0, 240.0)
        assertEquals(10500, ep.generalConnectedVa)
        assertEquals(5625, ep.generalDemandVa)
        assertEquals(15625, ep.totalDemandVa)

        val sb = HomeCalculators.solarBatterySizing(30.0, 1.0, 0.85, 0.90)
        assertEquals(30.0, sb.usableKwhRequired)
        assertEquals(39.22, sb.nominalBatteryKwh)

        val mv = HomeCalculators.mulchVolume(400.0, 3.0, 2.0)
        assertEquals(100.0, mv.cubicFeet)
        assertEquals(50, mv.bagsNeeded)

        val gv = HomeCalculators.gravelVolume(20.0, 10.0, 4.0, 1.4, 10.0)
        assertEquals(2.716, gv.cubicYards)
        assertEquals(3.8, gv.estimatedTons)

        val atf = HomeCalculators.artificialTurfArea(30.0, 15.0, 15.0, 1.5, 10.0)
        assertEquals(450.0, atf.netAreaSqFt)
        assertEquals(33.0, atf.rollLinearFeet)
        assertEquals(675.0, atf.infillPounds)

        val gs = HomeCalculators.grassSeed(5000.0, 5.0)
        assertEquals(25.0, gs.seedPounds)

        val pp = HomeCalculators.poolPumpSizing(15000.0, 8.0)
        assertEquals(31.25, pp.requiredGpm)

        val sf = HomeCalculators.squareFootage(40.0, 25.0)
        assertEquals(1000.0, sf.squareFeet)
        assertEquals(111.111, sf.squareYards)

        val cy = HomeCalculators.cubicYards(9.0, 6.0, 3.0)
        assertEquals(162.0, cy.cubicFeet)
        assertEquals(6.0, cy.cubicYards)

        val pv = HomeCalculators.pipeVolume(4.0, 100.0)
        assertTrue(pv.usGallons > 65.0)
        assertTrue(pv.liters > 245.0)

        val tv = HomeCalculators.tankVolumeCylinder(6.0, 8.0)
        assertTrue(tv.usGallons > 1690.0)
        assertTrue(tv.liters > 6400.0)
    }

    @Test
    fun validationErrorsThrow() {
        assertFailsWith<IllegalArgumentException> { HomeCalculators.concreteSlab(-1.0, 10.0, 4.0, 10.0) }
        assertFailsWith<IllegalArgumentException> { HomeCalculators.concreteSlab(Double.NaN, 10.0, 4.0, 10.0) }
        assertFailsWith<IllegalArgumentException> { HomeCalculators.sidingMaterials(100.0, 100.0, 10.0, 10.0) }
        assertFailsWith<IllegalArgumentException> { HomeCalculators.dehumidifierSizing(500.0, "flooded") }
        assertFailsWith<IllegalArgumentException> { HomeCalculators.solarBatterySizing(20.0, 1.0, 1.2, 0.9) }
        assertFailsWith<IllegalArgumentException> { HomeCalculators.waterHeaterSizing(0, 2, 1, 2.0, 1.0) }
    }

    @Test
    fun ohqsV170FormFiveModulePackAndOverlayValidation() {
        val form = OhqsValidator.OhqsForm(
            schemaVersion = "1.0",
            packId = "water_heater.repair",
            packVersion = 1,
            license = "CC-BY-4.0",
            jobMode = "repair",
            reviewedOn = "2026-12-28",
            trade = OhqsValidator.TradeRef("plumber"),
            questions = listOf(
                OhqsValidator.OhqsQuestion(
                    id = "repair_symptom",
                    order = 10,
                    priority = "changes_scope",
                    label = OhqsValidator.LocalizedText("Symptom", "Síntoma"),
                    ask = OhqsValidator.LocalizedText("What symptom are you seeing?", "¿Qué síntoma observa?"),
                    answer = OhqsValidator.AnswerSpec(
                        type = "choice",
                        unsureOk = true,
                        options = listOf(
                            OhqsValidator.LocalizedText("Leaking water", "Fuga de agua"),
                            OhqsValidator.LocalizedText("No hot water", "Sin agua caliente"),
                        ),
                    ),
                ),
                OhqsValidator.OhqsQuestion(
                    id = "leak_source_area",
                    order = 20,
                    priority = "changes_scope",
                    label = OhqsValidator.LocalizedText("Leak area", "Área de fuga"),
                    ask = OhqsValidator.LocalizedText("Where is the water coming from?", "¿De dónde sale el agua?"),
                    answer = OhqsValidator.AnswerSpec(type = "text", unsureOk = true),
                    whenRule = OhqsValidator.WhenRule("repair_symptom", listOf("leaking water", "leak", "water on the floor")),
                ),
            ),
        )
        OhqsValidator.validateForm(form)

        val visEs = OhqsValidator.visibleQuestions(form, mapOf("repair_symptom" to "Fuga de agua"))
        assertEquals(listOf("repair_symptom", "leak_source_area"), visEs.map { it.id })

        val visTrap = OhqsValidator.visibleQuestions(form, mapOf("repair_symptom" to "bleak"))
        assertEquals(listOf("repair_symptom"), visTrap.map { it.id })

        val pack = OhqsValidator.FiveModulePack(
            schemaVersion = "1.0",
            packId = "roof.replacement",
            packVersion = 1,
            blueprintVersion = "5-module",
            jobMode = "replacement",
            trade = OhqsValidator.TradeRef("roofer"),
            reviewedOn = "2026-12-28",
            license = "CC-BY-4.0",
            scopeItems = listOf(
                OhqsValidator.ScopeItem(
                    id = "tear_off",
                    publicText = OhqsValidator.LocalizedText("Remove existing shingles to deck.", "Retirar las tejas existentes hasta la cubierta."),
                ),
            ),
            siteMeasurements = listOf(
                OhqsValidator.SiteMeasurement(
                    id = "footprint_sqft",
                    label = OhqsValidator.LocalizedText("Roof footprint", "Área de techo"),
                    unit = "sq_ft",
                    requiredToBid = true,
                ),
            ),
            exclusions = listOf(
                OhqsValidator.ScopeExclusion(
                    id = "structural_rafters",
                    publicText = OhqsValidator.LocalizedText("Structural rafter replacement beyond decking.", "Reemplazo estructural de vigas más allá del tablero."),
                ),
            ),
            questions = listOf(
                OhqsValidator.OhqsQuestion(
                    id = "roof_material",
                    order = 10,
                    priority = "changes_scope",
                    label = OhqsValidator.LocalizedText("Material", "Material"),
                    ask = OhqsValidator.LocalizedText("What roofing material is planned?", "¿Qué material de techo se planea?"),
                    answer = OhqsValidator.AnswerSpec(type = "text", unsureOk = true),
                ),
            ),
        )
        OhqsValidator.validateFiveModulePack(pack)

        val dcOverlay = OhqsValidator.CityOverlay(
            overlayId = "dc-washington__roof-replacement",
            city = "Washington",
            state = "DC",
            county = "District of Columbia",
            tradeSlug = "roofer",
            packIds = listOf("roof.replacement"),
            localBuildingDepartment = "District of Columbia Department of Buildings (DOB)",
            ordinanceOrPacket = "DC DOB Postcard & Building Permit Guidance",
            checkedOn = "2026-12-28",
            permitRequiredSummary = OhqsValidator.LocalizedText(
                "DC DOB publishes postcard and full permit guidance for residential roof work.",
                "DC DOB publica guías de permisos residenciales para techos.",
            ),
            submittalChecklist = listOf("Completed permit application"),
            sourceUrls = listOf("https://dob.dc.gov/"),
            publicDisclaimer = "Local permit and code examples are provided for general informational context as of 2026-12-28 and are not legal advice.",
            license = "CC-BY-4.0",
        )
        OhqsValidator.validateCityOverlay(dcOverlay)

        assertFailsWith<IllegalArgumentException> {
            OhqsValidator.validateCityOverlay(dcOverlay.copy(sourceUrls = listOf("https://example.com/permits")))
        }
        assertFailsWith<IllegalArgumentException> {
            OhqsValidator.validateCityOverlay(dcOverlay.copy(technicalRules = listOf("Permit fee is " + "$" + "50")))
        }
    }
}
