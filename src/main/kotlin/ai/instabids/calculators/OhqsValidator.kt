package ai.instabids.calculators

import java.net.URI
import java.util.Locale

/**
 * Offline Open Home Quote Standard (OHQS v1.7.0) RFC 0001 conditional branching
 * resolver and structural, URL, and zero-pricing validator for forms, 5-module packs,
 * and municipal `.gov` permit overlays across 35 U.S. states + DC.
 */
object OhqsValidator {

    private val VALID_MODES = setOf("repair", "replacement", "installation", "renovation", "maintenance")
    private val VALID_TYPES = setOf("choice", "text", "measurement", "yes_no")
    private val DOLLAR_RE = Regex("\\$\\d[\\d,\\.]*")
    private val ISO_DATE_RE = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val STATE_CODE_RE = Regex("^[A-Z]{2}$")

    /** Paired English and Spanish text required by OHQS v1. */
    data class LocalizedText(val en: String, val es: String)

    /** Public trade slug reference on an OHQS form or 5-module pack. */
    data class TradeRef(val publicSlug: String)

    /** Conditional visibility rule referencing a strictly earlier question. */
    data class WhenRule(val question: String, val anyOf: List<String>)

    /** Answer input specification for an OHQS v1 question. */
    data class AnswerSpec(
        val type: String,
        val unsureOk: Boolean,
        val options: List<LocalizedText>? = null,
    )

    /** Single ordered bilingual OHQS v1 form prompt. */
    data class OhqsQuestion(
        val id: String,
        val order: Int,
        val priority: String,
        val label: LocalizedText,
        val ask: LocalizedText,
        val answer: AnswerSpec,
        val whenRule: WhenRule? = null,
    )

    /** Open Home Quote Standard (OHQS v1) bilingual scope form. */
    data class OhqsForm(
        val schemaVersion: String,
        val packId: String,
        val packVersion: Int,
        val license: String,
        val jobMode: String,
        val reviewedOn: String,
        val trade: TradeRef,
        val questions: List<OhqsQuestion>,
    )

    /** Single scope item inside an OHQS v1 5-module pack. */
    data class ScopeItem(
        val id: String,
        val publicText: LocalizedText,
        val importance: String = "standard",
    )

    /** Site measurement specification inside an OHQS v1 5-module pack. */
    data class SiteMeasurement(
        val id: String,
        val label: LocalizedText,
        val unit: String,
        val requiredToBid: Boolean,
    )

    /** Exclusion item inside an OHQS v1 5-module pack. */
    data class ScopeExclusion(
        val id: String,
        val publicText: LocalizedText,
        val askBidder: LocalizedText? = null,
    )

    /** Open Home Quote Standard (OHQS v1.7.0) 5-module residential trade pack. */
    data class FiveModulePack(
        val schemaVersion: String,
        val packId: String,
        val packVersion: Int,
        val blueprintVersion: String,
        val jobMode: String,
        val trade: TradeRef,
        val reviewedOn: String,
        val license: String,
        val scopeItems: List<ScopeItem>,
        val siteMeasurements: List<SiteMeasurement>,
        val exclusions: List<ScopeExclusion>,
        val questions: List<OhqsQuestion>,
    )

    /** Verbatim official primary-source quote attached to a municipal permit overlay. */
    data class VerbatimQuote(val sourceId: String, val quote: String)

    /** OHQS v1.7.0 flagship municipal permit overlay record (57 overlays across 35 states + DC). */
    data class CityOverlay(
        val overlayId: String,
        val city: String,
        val state: String,
        val county: String,
        val tradeSlug: String,
        val packIds: List<String>,
        val localBuildingDepartment: String,
        val ordinanceOrPacket: String,
        val checkedOn: String,
        val permitRequiredSummary: LocalizedText,
        val submittalChecklist: List<String> = emptyList(),
        val technicalRules: List<String> = emptyList(),
        val prohibitedAreas: List<String> = emptyList(),
        val verbatimQuotes: List<VerbatimQuote> = emptyList(),
        val sourceUrls: List<String> = emptyList(),
        val publicDisclaimer: String,
        val license: String,
    )

    private fun normalizeTokens(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append(' ')
        var inSpace = true
        for (ch in value.lowercase(Locale.ROOT)) {
            if (ch.isLetterOrDigit()) {
                sb.append(ch)
                inSpace = false
            } else if (!inSpace) {
                sb.append(' ')
                inSpace = true
            }
        }
        if (!inSpace) sb.append(' ')
        return sb.toString()
    }

    private fun hasDollarFigure(s: String?): Boolean = s != null && DOLLAR_RE.containsMatchIn(s)

    /** Evaluates RFC 0001 conditional `when` rules in memory across English or Spanish answers. */
    fun visibleQuestions(form: OhqsForm, answers: Map<String, String>): List<OhqsQuestion> {
        val seen = HashMap<String, OhqsQuestion>()
        val visible = ArrayList<OhqsQuestion>(form.questions.size)

        for (q in form.questions) {
            val rule = q.whenRule
            if (rule != null) {
                val parent = seen[rule.question]
                val raw = answers[rule.question]
                if (parent == null || raw.isNullOrBlank()) continue
                val trimmed = raw.trim()
                val canonical = parent.answer.options
                    ?.firstOrNull { trimmed == it.en || trimmed == it.es }
                    ?.en ?: trimmed
                val haystack = normalizeTokens(canonical)
                val matched = rule.anyOf.any { phrase ->
                    val needle = normalizeTokens(phrase)
                    needle.length > 2 && haystack.contains(needle)
                }
                if (!matched) continue
            }
            seen[q.id] = q
            visible.add(q)
        }
        return visible.toList()
    }

    /** Validates an OHQS v1 form against RFC 0001 bilingual, ordering, and zero-pricing rules. */
    fun validateForm(form: OhqsForm) {
        require(form.schemaVersion == "1.0") { "schema_version must be 1.0" }
        require(form.jobMode in VALID_MODES) { "invalid job_mode: ${form.jobMode}" }
        require(form.packId.endsWith(".${form.jobMode}")) { "pack_id must end with .${form.jobMode}" }
        require(form.packVersion >= 1) { "pack_version must be >= 1" }
        require(form.license == "CC-BY-4.0") { "license must be CC-BY-4.0" }
        require(ISO_DATE_RE.matches(form.reviewedOn)) { "reviewed_on must be YYYY-MM-DD" }
        require(form.trade.publicSlug.isNotBlank()) { "trade.public_slug required" }
        require(form.questions.isNotEmpty()) { "questions must not be empty" }

        val seen = HashSet<String>()
        var prevOrder = 0

        for (q in form.questions) {
            require(q.id.isNotBlank() && seen.add(q.id)) { "duplicate or empty question id: ${q.id}" }
            require(q.order > prevOrder) { "question order must be strictly ascending at ${q.id}" }
            require(
                q.label.en.isNotBlank() && q.label.es.isNotBlank() &&
                    q.ask.en.isNotBlank() && q.ask.es.isNotBlank(),
            ) { "bilingual en/es required on ${q.id}" }
            require(
                !hasDollarFigure(q.label.en) && !hasDollarFigure(q.label.es) &&
                    !hasDollarFigure(q.ask.en) && !hasDollarFigure(q.ask.es),
            ) { "dollar figure prohibited in ${q.id}" }
            require(q.answer.type in VALID_TYPES) { "invalid answer.type on ${q.id}" }
            require(q.answer.unsureOk) { "unsure_ok must be true on ${q.id}" }

            if (q.answer.type == "choice") {
                val opts = q.answer.options
                require(opts != null && opts.size in 2..4) { "choice question ${q.id} requires 2..4 options" }
                for (opt in opts) {
                    require(opt.en.isNotBlank() && opt.es.isNotBlank()) { "choice option missing en/es on ${q.id}" }
                    require(!hasDollarFigure(opt.en) && !hasDollarFigure(opt.es)) { "dollar figure prohibited in choice option on ${q.id}" }
                }
            } else {
                require(q.answer.options.isNullOrEmpty()) { "non-choice question ${q.id} must omit options" }
            }

            val rule = q.whenRule
            if (rule != null) {
                require(rule.question in seen && rule.question != q.id) {
                    "when.question must reference an earlier question on ${q.id}"
                }
                require(rule.anyOf.isNotEmpty()) { "when.any_of must not be empty on ${q.id}" }
            }
            prevOrder = q.order
        }
    }

    /** Validates an OHQS v1.7.0 5-module trade pack (scope items, measurements, exclusions, questions). */
    fun validateFiveModulePack(pack: FiveModulePack) {
        require(pack.blueprintVersion == "5-module") { "blueprint_version must be 5-module" }
        validateForm(
            OhqsForm(
                schemaVersion = pack.schemaVersion,
                packId = pack.packId,
                packVersion = pack.packVersion,
                license = pack.license,
                jobMode = pack.jobMode,
                reviewedOn = pack.reviewedOn,
                trade = pack.trade,
                questions = pack.questions,
            ),
        )
        require(pack.scopeItems.isNotEmpty()) { "scope_items must not be empty in ${pack.packId}" }
        for (item in pack.scopeItems) {
            require(item.id.isNotBlank() && item.publicText.en.isNotBlank() && item.publicText.es.isNotBlank()) {
                "scope_item requires id and en/es text in ${pack.packId}"
            }
            require(!hasDollarFigure(item.publicText.en) && !hasDollarFigure(item.publicText.es)) {
                "dollar figure prohibited in scope_item ${item.id}"
            }
        }
        for (m in pack.siteMeasurements) {
            require(m.id.isNotBlank() && m.unit.isNotBlank() && m.label.en.isNotBlank() && m.label.es.isNotBlank()) {
                "site_measurement requires id, unit, and en/es label in ${pack.packId}"
            }
            require(!hasDollarFigure(m.label.en) && !hasDollarFigure(m.label.es)) {
                "dollar figure prohibited in site_measurement ${m.id}"
            }
        }
        for (ex in pack.exclusions) {
            require(ex.id.isNotBlank() && ex.publicText.en.isNotBlank() && ex.publicText.es.isNotBlank()) {
                "exclusion requires id and en/es text in ${pack.packId}"
            }
            require(!hasDollarFigure(ex.publicText.en) && !hasDollarFigure(ex.publicText.es)) {
                "dollar figure prohibited in exclusion ${ex.id}"
            }
            val ask = ex.askBidder
            if (ask != null) {
                require(!hasDollarFigure(ask.en) && !hasDollarFigure(ask.es)) {
                    "dollar figure prohibited in exclusion.askBidder ${ex.id}"
                }
            }
        }
    }

    /** Validates an OHQS v1.7.0 flagship municipal permit overlay record. */
    fun validateCityOverlay(overlay: CityOverlay) {
        require(overlay.overlayId.isNotBlank()) { "overlay_id required" }
        require(STATE_CODE_RE.matches(overlay.state)) { "invalid state code: ${overlay.state}" }
        require(overlay.license == "CC-BY-4.0") { "overlay license must be CC-BY-4.0" }
        require(ISO_DATE_RE.matches(overlay.checkedOn)) { "checked_on must be YYYY-MM-DD" }
        require(overlay.permitRequiredSummary.en.isNotBlank() && overlay.permitRequiredSummary.es.isNotBlank()) {
            "permit_required_summary requires en and es text"
        }
        require("not legal advice" in overlay.publicDisclaimer) {
            "public_disclaimer must include required informational notice"
        }
        require(overlay.sourceUrls.isNotEmpty()) { "source_urls must contain at least one official HTTPS URL" }

        for (rawUrl in overlay.sourceUrls) {
            val uri = URI.create(rawUrl)
            val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
            require(uri.scheme.equals("https", ignoreCase = true) && host.isNotEmpty()) {
                "source_url must use https: $rawUrl"
            }
            require(host.endsWith(".gov") || host.endsWith(".fl.us") || host == "flrules.org") {
                "source_url host must be .gov/.fl.us/flrules.org: $rawUrl"
            }
        }

        val texts = buildList {
            add(overlay.permitRequiredSummary.en)
            add(overlay.permitRequiredSummary.es)
            addAll(overlay.submittalChecklist)
            addAll(overlay.technicalRules)
            addAll(overlay.prohibitedAreas)
            overlay.verbatimQuotes.forEach { add(it.quote) }
        }
        for (txt in texts) {
            require(!hasDollarFigure(txt)) { "dollar figure prohibited in overlay ${overlay.overlayId}" }
        }
    }
}
