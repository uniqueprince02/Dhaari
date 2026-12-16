package com.example.data

import android.util.Xml
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JobPortalSource(
    val id: String,
    val name: String,
    val baseUrl: String,
    val wpJsonUrl: String? = null,
    val rssFeedUrl: String? = null,
    val category: String,
    val description: String,
    val badge: String
)

data class LiveJobAlert(
    val id: String,
    val title: String,
    val summary: String,
    val publishedDate: String,
    val url: String,
    val sourceId: String,
    val sourceName: String,
    val qualificationTag: String,
    val sectorTag: String
)

data class JobAlertsFetchResult(
    val alerts: List<LiveJobAlert>,
    val failedSources: List<String>,
    val fetchedAtLabel: String
)

object JobPortalDirectory {
    val portals: List<JobPortalSource> = listOf(
        JobPortalSource(
            id = "udyogadeepa",
            name = "Udyoga Deepa",
            baseUrl = "https://udyogadeepa.net/",
            wpJsonUrl = "https://udyogadeepa.net/wp-json/wp/v2/posts?per_page=15&_fields=id,date,link,title,excerpt",
            rssFeedUrl = "https://udyogadeepa.net/feed/",
            category = "Karnataka & Central Job Alerts",
            description = "Daily Karnataka state & central government recruitment updates, SSLC/PUC/ITI/Diploma/Degree vacancies, admit cards & results.",
            badge = "Live Feed"
        ),
        JobPortalSource(
            id = "karnatakacareers",
            name = "Karnataka Careers",
            baseUrl = "https://www.karnatakacareers.org/",
            wpJsonUrl = "https://www.karnatakacareers.org/wp-json/wp/v2/posts?per_page=15&_fields=id,date,link,title,excerpt",
            rssFeedUrl = "https://www.karnatakacareers.org/feed/",
            category = "Karnataka & Govt Job Portal",
            description = "Curated Karnataka Govt notifications (KPSC, KEA, Police, Forest, Gram Panchayat, Courts), banking & PSU job alerts.",
            badge = "Live Feed"
        ),
        JobPortalSource(
            id = "kea",
            name = "KEA (Karnataka Examinations Authority)",
            baseUrl = "https://cetonline.karnataka.gov.in/kea/",
            category = "State Recruitment & CET",
            description = "Official portal for KCET, DCET, PGCET and Karnataka govt board recruitments (KPTCL, Village Accountant, BMTC, KSRTC).",
            badge = "Official Govt"
        ),
        JobPortalSource(
            id = "kpsc",
            name = "KPSC (Karnataka Public Service)",
            baseUrl = "https://kpsc.kar.nic.in/",
            category = "KAS, FDA, SDA & Group A/B/C",
            description = "Official Karnataka state civil services, PDO, FDA, SDA, Junior Engineer & department exam notifications.",
            badge = "Official Govt"
        ),
        JobPortalSource(
            id = "ksp",
            name = "Karnataka State Police (KSP)",
            baseUrl = "https://ksp.karnataka.gov.in/",
            category = "Police Constable & PSI",
            description = "Official recruitment portal for Civil/Armed Police Constable (PUC) and Police Sub-Inspector (Degree).",
            badge = "Official Govt"
        ),
        JobPortalSource(
            id = "ncs",
            name = "National Career Service (NCS)",
            baseUrl = "https://www.ncs.gov.in/",
            category = "All-India Govt & Private Jobs",
            description = "Ministry of Labour & Employment portal for verified private sector openings, job fairs & career counselling.",
            badge = "Govt of India"
        ),
        JobPortalSource(
            id = "naps",
            name = "Apprenticeship India (NAPS)",
            baseUrl = "https://www.apprenticeshipindia.gov.in/",
            category = "ITI & Diploma Paid Apprenticeships",
            description = "Official NAPS/NATS portal for paid 1-year apprenticeships at BHEL, HAL, BEL, Railways, ISRO & private factories.",
            badge = "Official Skill"
        ),
        JobPortalSource(
            id = "kaushalkar",
            name = "Kaushalkar (Karnataka Skill Portal)",
            baseUrl = "https://www.kaushalkar.com/",
            category = "Karnataka Skill & Placement",
            description = "Karnataka Skill Development Corporation (KSDC) free training, Udyoga Mela drives & placement support.",
            badge = "State Skill"
        ),
        JobPortalSource(
            id = "ssc",
            name = "Staff Selection Commission (SSC)",
            baseUrl = "https://ssc.gov.in/",
            category = "MTS, CHSL, CGL, GD & JE",
            description = "Central Govt jobs for 10th (MTS/GD), 12th/PUC (CHSL), Diploma (SSC JE) & Graduates (SSC CGL).",
            badge = "Central Govt"
        ),
        JobPortalSource(
            id = "rrb_bnc",
            name = "RRB Bengaluru (Indian Railways)",
            baseUrl = "https://www.rrbbnc.gov.in/",
            category = "ALP, Technician, NTPC & JE",
            description = "Railway Recruitment Board Bengaluru notifications for 10th+ITI, Diploma & Degree engineering posts.",
            badge = "Railways"
        ),
        JobPortalSource(
            id = "ibps",
            name = "IBPS Banking Portal",
            baseUrl = "https://www.ibps.in/",
            category = "Bank PO, Clerk & RRB Officer",
            description = "Official Common Recruitment Process for Public Sector & Regional Rural Banks across Karnataka & India.",
            badge = "Banking"
        ),
        JobPortalSource(
            id = "indiapost",
            name = "India Post GDS Online",
            baseUrl = "https://indiapostgdsonline.gov.in/",
            category = "10th Pass Gramin Dak Sevak",
            description = "Merit-based recruitment (no written exam) for 10th/SSLC pass candidates across Karnataka postal circles.",
            badge = "10th Pass"
        )
    )

    val feedPortals: List<JobPortalSource>
        get() = portals.filter { !it.wpJsonUrl.isNullOrBlank() || !it.rssFeedUrl.isNullOrBlank() }
}

object JobPortalFetcher {
    private const val CONNECT_TIMEOUT_MS = 9000
    private const val READ_TIMEOUT_MS = 10000

    suspend fun fetchLiveJobAlerts(): JobAlertsFetchResult = withContext(Dispatchers.IO) {
        val sources = JobPortalDirectory.feedPortals
        val results = coroutineScope {
            sources.map { source ->
                async { fetchSource(source) }
            }.awaitAll()
        }
        val allAlerts = results.flatMap { it.first }
            .distinctBy { it.url.ifBlank { it.id } }
            .sortedByDescending { it.publishedDate }
        val failed = results.mapNotNull { it.second }
        val nowLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())
        JobAlertsFetchResult(
            alerts = allAlerts,
            failedSources = failed,
            fetchedAtLabel = nowLabel
        )
    }

    private fun fetchSource(source: JobPortalSource): Pair<List<LiveJobAlert>, String?> {
        val wpUrl = source.wpJsonUrl
        if (!wpUrl.isNullOrBlank()) {
            val wpItems = runCatching {
                val raw = httpGet(wpUrl)
                parseWordPressJson(raw, source)
            }.getOrDefault(emptyList())
            if (wpItems.isNotEmpty()) return wpItems to null
        }

        val rssUrl = source.rssFeedUrl
        if (!rssUrl.isNullOrBlank()) {
            val rssItems = runCatching {
                val raw = httpGet(rssUrl)
                parseRssOrAtomXml(raw, source)
            }.getOrDefault(emptyList())
            if (rssItems.isNotEmpty()) return rssItems to null
        }

        return emptyList<LiveJobAlert>() to source.name
    }

    private fun httpGet(urlString: String): String {
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "DhaariStudentGuide/1.0 (Android)")
            setRequestProperty("Accept", "application/json, application/rss+xml, application/xml, text/xml")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseWordPressJson(raw: String, source: JobPortalSource): List<LiveJobAlert> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val out = mutableListOf<LiveJobAlert>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawTitle = obj.optJSONObject("title")?.optString("rendered").orEmpty()
            val title = cleanHtmlText(rawTitle)
            if (title.isBlank()) continue
            val rawExcerpt = obj.optJSONObject("excerpt")?.optString("rendered").orEmpty()
            val summary = cleanHtmlText(rawExcerpt).take(220)
            val link = obj.optString("link").ifBlank { source.baseUrl }
            val dateIso = obj.optString("date").take(10)
            val postId = obj.opt("id")?.toString()?.ifBlank { null } ?: i.toString()
            out += LiveJobAlert(
                id = "${source.id}_$postId",
                title = title,
                summary = summary,
                publishedDate = dateIso,
                url = link,
                sourceId = source.id,
                sourceName = source.name,
                qualificationTag = inferQualificationTag("$title $summary"),
                sectorTag = inferSectorTag("$title $summary")
            )
        }
        return out
    }

    private fun parseRssOrAtomXml(raw: String, source: JobPortalSource): List<LiveJobAlert> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(raw))

        val out = mutableListOf<LiveJobAlert>()
        var inEntry = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var index = 0

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && out.size < 15) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase()
                    if (tag == "item" || tag == "entry") {
                        inEntry = true
                        title = ""
                        link = ""
                        description = ""
                        pubDate = ""
                    } else if (inEntry) {
                        when (tag) {
                            "title" -> title = cleanHtmlText(safeNextText(parser))
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href").orEmpty()
                                link = href.ifBlank { safeNextText(parser).trim() }
                            }
                            "description", "summary", "content:encoded" -> {
                                if (description.isBlank()) {
                                    description = cleanHtmlText(safeNextText(parser)).take(220)
                                }
                            }
                            "pubdate", "published", "updated" -> {
                                if (pubDate.isBlank()) {
                                    pubDate = normalizeDateString(safeNextText(parser))
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.lowercase()
                    if ((tag == "item" || tag == "entry") && inEntry) {
                        if (title.isNotBlank()) {
                            out += LiveJobAlert(
                                id = "${source.id}_rss_${index++}_${title.hashCode()}",
                                title = title,
                                summary = description,
                                publishedDate = pubDate,
                                url = link.ifBlank { source.baseUrl },
                                sourceId = source.id,
                                sourceName = source.name,
                                qualificationTag = inferQualificationTag("$title $description"),
                                sectorTag = inferSectorTag("$title $description")
                            )
                        }
                        inEntry = false
                    }
                }
            }
            eventType = parser.next()
        }
        return out
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return runCatching {
            if (parser.next() == XmlPullParser.TEXT) parser.text.orEmpty() else ""
        }.getOrDefault("")
    }

    private fun normalizeDateString(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.length >= 10 && trimmed[4] == '-' && trimmed[7] == '-') {
            return trimmed.take(10)
        }
        val rfcPatterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "dd MMM yyyy"
        )
        for (pattern in rfcPatterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).parse(trimmed)
            }.getOrNull()
            if (parsed != null) {
                return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(parsed)
            }
        }
        return trimmed.take(16)
    }

    private fun cleanHtmlText(raw: String): String {
        if (raw.isBlank()) return ""
        return HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun inferQualificationTag(text: String): String {
        val lower = text.lowercase()
        val has10th = "10th" in lower || "sslc" in lower || "matric" in lower
        val hasPuc = "puc" in lower || "12th" in lower || "10+2" in lower
        val hasItiDip = "iti" in lower || "diploma" in lower || "polytechnic" in lower || "apprentice" in lower
        val hasDeg = "degree" in lower || "graduate" in lower || "b.e" in lower || "b.tech" in lower || "b.sc" in lower || "b.com" in lower || "any grad" in lower
        return when {
            has10th && hasItiDip -> "10th / ITI / Dip"
            hasItiDip -> "ITI / Diploma"
            has10th && hasPuc -> "10th / PUC"
            has10th -> "10th / SSLC"
            hasPuc && hasDeg -> "PUC / Degree"
            hasPuc -> "PUC / 12th"
            hasDeg -> "Degree / PG"
            else -> "All Quals"
        }
    }

    private fun inferSectorTag(text: String): String {
        val lower = text.lowercase()
        val privateHits = listOf("private", "walk-in", "mnc", "wipro", "infosys", "tcs", "accenture", "campus", "fresher drive", "company")
        val govtHits = listOf("kpsc", "kea", "upsc", "ssc", "rrb", "ibps", "police", "ksp", "govt", "government", "psu", "bhel", "hal", "bel", "isro", "drdo", "india post", "bank", "court", "district", "gram", "panchayat", "angawadi", "anganwadi")
        val hasGovt = govtHits.any { it in lower }
        val hasPriv = privateHits.any { it in lower }
        return when {
            hasPriv && !hasGovt -> "Private"
            hasGovt -> "Government"
            else -> "Career Alert"
        }
    }

    fun encodeAlertsJson(alerts: List<LiveJobAlert>): String {
        val arr = JSONArray()
        alerts.take(40).forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("title", a.title)
                put("summary", a.summary)
                put("publishedDate", a.publishedDate)
                put("url", a.url)
                put("sourceId", a.sourceId)
                put("sourceName", a.sourceName)
                put("qualificationTag", a.qualificationTag)
                put("sectorTag", a.sectorTag)
            })
        }
        return arr.toString()
    }

    fun parseAlertsJson(raw: String?): List<LiveJobAlert> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title")
                if (title.isBlank()) return@mapNotNull null
                LiveJobAlert(
                    id = obj.optString("id", "alert_$i"),
                    title = title,
                    summary = obj.optString("summary", ""),
                    publishedDate = obj.optString("publishedDate", ""),
                    url = obj.optString("url", "https://udyogadeepa.net/"),
                    sourceId = obj.optString("sourceId", "udyogadeepa"),
                    sourceName = obj.optString("sourceName", "Udyoga Deepa"),
                    qualificationTag = obj.optString("qualificationTag", "All Quals"),
                    sectorTag = obj.optString("sectorTag", "Career Alert")
                )
            }
        }.getOrDefault(emptyList())
    }
}
