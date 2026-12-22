package com.example.prayer

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One administrative division (wilaya, governorate, state, region...) of a country. */
data class DivisionOption(
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val placeCount: Int
)

/**
 * Offline world location dataset (GeoNames, CC-BY), split per country under
 * assets/locations/<CC>.tsv.gz so only the opened country is parsed — light on
 * weak phones. 237,324 places / 245 countries; Algeria = 69 wilayas (2026
 * division) with its communes. Israel is excluded, Palestine is included.
 */
object LocationDataset {

    private val cache = HashMap<String, CountryData>()
    @Volatile private var countsCache: Map<String, Int>? = null

    class CountryData(
        val divisions: List<DivisionOption>,
        val places: List<CityOption>,
        val placesByDivision: Map<String, List<CityOption>>,
        // Pre-normalised search text per place/division, built once in background
        // at load so typing never re-normalises thousands of names on the UI path.
        val placeSearchText: List<String> = emptyList(),
        val divisionSearchText: List<String> = emptyList()
    )

    /** A division of any country, for searching a wilaya/governorate by name
     *  directly from the country step. */
    data class DivisionHit(
        val countryCode: String,
        val divisionCode: String,
        val nameAr: String,
        val nameEn: String
    )

    @Volatile private var divisionIndexCache: List<DivisionHit>? = null
    @Volatile private var divisionIndexSearchText: List<String> = emptyList()

    suspend fun divisionIndex(context: Context): List<DivisionHit> = withContext(Dispatchers.IO) {
        divisionIndexCache?.let { return@withContext it }
        val list = ArrayList<DivisionHit>()
        try {
            context.assets.open("locations/divisions_index.tsv").bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val p = line.split('\t')
                    if (p.size >= 4) list.add(DivisionHit(p[0], p[1], p[2], p[3]))
                }
            }
        } catch (_: Exception) { }
        divisionIndexSearchText = list.map { normalize(it.nameAr) + " " + normalize(it.nameEn) }
        divisionIndexCache = list
        list
    }

    /** Ranked division search across all countries (exact, then prefix, then contains). */
    fun searchDivisions(index: List<DivisionHit>, normalizedQuery: String, limit: Int = 40): List<DivisionHit> {
        if (normalizedQuery.length < 2) return emptyList()
        val variants = queryVariants(normalizedQuery)
        val scored = ArrayList<Pair<Int, DivisionHit>>()
        for (i in index.indices) {
            val text = divisionIndexSearchText.getOrNull(i) ?: continue
            val score = scoreMatch(text, variants)
            if (score >= 0) scored.add(score to index[i])
        }
        return scored.sortedBy { it.first }.take(limit).map { it.second }
    }

    // Division-level words people naturally type before the name
    // («ولاية بومرداس», «بلدية بغلية», "wilaya of Boumerdes"...). They are
    // not part of any name in the dataset, so they must be stripped or the
    // whole query fails to match.
    private val QUERY_STOPWORDS = setOf(
        "ولايه", "محافظه", "بلديه", "مدينه", "منطقه", "جهه", "اقليم", "اماره",
        "مقاطعه", "كانتون", "قسم", "جزيره", "معتمديه", "دائره", "مركز", "قضاء",
        "لواء", "مديريه", "محليه", "اقليم", "بلده", "قريه",
        "wilaya", "governorate", "province", "state", "region", "city",
        "municipality", "commune", "district", "county", "prefecture",
        "department", "of", "the"
    )

    /** Strip division words from a normalised query: «ولايه بومرداس» -> «بومرداس». */
    fun cleanQuery(normalizedQuery: String): String {
        val tokens = normalizedQuery.trim().split(' ').filter { it.isNotBlank() }
        val kept = tokens.filter { it !in QUERY_STOPWORDS }
        return if (kept.isEmpty()) normalizedQuery.trim() else kept.joinToString(" ")
    }

    /** Cleaned query plus the same query without the definite article, so
     *  «ولاية بومرداس», «بومرداس», «الجزائر» and «جزائر» all find their wilaya. */
    fun queryVariants(normalizedQuery: String): List<String> {
        val q = cleanQuery(normalizedQuery)
        val out = ArrayList<String>(2)
        out.add(q)
        if (q.startsWith("ال") && q.length > 3) out.add(q.substring(2))
        return out
    }

    private fun scoreMatch(searchText: String, variants: List<String>): Int {
        var best = -1
        for (v in variants) {
            val score = when {
                searchText == v || searchText.startsWith("$v ") -> 0
                searchText.startsWith(v) -> 1
                searchText.contains(" $v") -> 2
                searchText.contains(v) -> 3
                else -> -1
            }
            if (score >= 0 && (best < 0 || score < best)) best = score
        }
        return best
    }

    /** Ranked place search inside one country, using the precomputed index.
     *  When the query names a division («ولاية بومرداس»), every municipality
     *  of that division is shown right after the exact-name place, so typing
     *  a wilaya name lists its communes. */
    fun searchPlaces(
        data: CountryData, normalizedQuery: String, divisionCode: String?,
        matchedDivisionCodes: Set<String> = emptySet(), limit: Int = 80
    ): List<CityOption> {
        val variants = queryVariants(normalizedQuery)
        val scored = ArrayList<Pair<Int, CityOption>>()
        for (i in data.places.indices) {
            val place = data.places[i]
            if (divisionCode != null && place.divisionCode != divisionCode) continue
            val text = data.placeSearchText.getOrNull(i) ?: continue
            var score = scoreMatch(text, variants)
            if (place.divisionCode in matchedDivisionCodes) {
                // Municipality of the named wilaya: always included, ranked
                // just after an exact city-name match.
                score = if (score == 0) 0 else 1
            }
            if (score >= 0) scored.add(score to place)
        }
        val effectiveLimit = if (matchedDivisionCodes.isEmpty()) limit else maxOf(limit, 400)
        return scored.sortedWith(compareBy({ it.first }, { it.second.cityAr }))
            .take(effectiveLimit).map { it.second }
    }

    /** Divisions of the opened country matching the query (shown first). */
    fun searchCountryDivisions(data: CountryData, normalizedQuery: String): List<DivisionOption> {
        val variants = queryVariants(normalizedQuery)
        val scored = ArrayList<Pair<Int, DivisionOption>>()
        for (i in data.divisions.indices) {
            val text = data.divisionSearchText.getOrNull(i) ?: continue
            val score = scoreMatch(text, variants)
            if (score >= 0) scored.add(score to data.divisions[i])
        }
        return scored.sortedBy { it.first }.map { it.second }
    }

    /** Local names of the division levels, per country system. (level1Ar, level2Ar, level1En, level2En) */
    fun divisionLabels(countryCode: String): Array<String> =
        LABELS[countryCode.uppercase()] ?: arrayOf("التقسيم", "مدينة / بلدية", "Region", "City / Municipality")

    private val LABELS: Map<String, Array<String>> = mapOf(
        "DZ" to arrayOf("ولاية", "بلدية", "Wilaya", "Commune"),
        "EG" to arrayOf("محافظة", "مدينة / مركز", "Governorate", "City / District"),
        "SA" to arrayOf("منطقة", "محافظة / مدينة", "Region", "Governorate / City"),
        "MA" to arrayOf("جهة", "إقليم / مدينة", "Region", "Province / City"),
        "TN" to arrayOf("ولاية", "معتمدية / مدينة", "Governorate", "Delegation / City"),
        "LY" to arrayOf("بلدية", "مدينة", "Municipality", "City"),
        "PS" to arrayOf("محافظة", "مدينة / بلدة", "Governorate", "City / Town"),
        "JO" to arrayOf("محافظة", "لواء / مدينة", "Governorate", "District / City"),
        "LB" to arrayOf("محافظة", "قضاء / مدينة", "Governorate", "District / City"),
        "SY" to arrayOf("محافظة", "منطقة / مدينة", "Governorate", "District / City"),
        "IQ" to arrayOf("محافظة", "قضاء / مدينة", "Governorate", "District / City"),
        "YE" to arrayOf("محافظة", "مديرية / مدينة", "Governorate", "District / City"),
        "AE" to arrayOf("إمارة", "مدينة", "Emirate", "City"),
        "QA" to arrayOf("بلدية", "مدينة", "Municipality", "City"),
        "KW" to arrayOf("محافظة", "منطقة", "Governorate", "Area"),
        "BH" to arrayOf("محافظة", "مدينة", "Governorate", "City"),
        "OM" to arrayOf("محافظة", "ولاية / مدينة", "Governorate", "Wilaya / City"),
        "SD" to arrayOf("ولاية", "محلية / مدينة", "State", "Locality / City"),
        "MR" to arrayOf("ولاية", "مقاطعة / مدينة", "Region", "Department / City"),
        "SO" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "DJ" to arrayOf("منطقة", "مدينة", "Region", "City"),
        "KM" to arrayOf("جزيرة", "مدينة", "Island", "City"),
        "TR" to arrayOf("محافظة", "قضاء / مدينة", "Province", "District / City"),
        "PK" to arrayOf("إقليم", "مدينة", "Province", "City"),
        "ID" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "MY" to arrayOf("ولاية", "مدينة", "State", "City"),
        "BD" to arrayOf("قسم", "مدينة", "Division", "City"),
        "IN" to arrayOf("ولاية", "مدينة", "State", "City"),
        "IR" to arrayOf("محافظة", "مدينة", "Province", "City"),
        "AF" to arrayOf("ولاية", "مدينة", "Province", "City"),
        "UZ" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "KZ" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "FR" to arrayOf("جهة", "بلدية / مدينة", "Region", "Commune / City"),
        "DE" to arrayOf("ولاية", "مدينة", "State", "City"),
        "GB" to arrayOf("منطقة", "مدينة", "Region", "City"),
        "ES" to arrayOf("منطقة ذاتية الحكم", "بلدية / مدينة", "Autonomous Community", "Municipality / City"),
        "IT" to arrayOf("إقليم", "بلدية / مدينة", "Region", "Municipality / City"),
        "NL" to arrayOf("مقاطعة", "بلدية / مدينة", "Province", "Municipality / City"),
        "BE" to arrayOf("إقليم", "بلدية / مدينة", "Region", "Municipality / City"),
        "CH" to arrayOf("كانتون", "بلدية / مدينة", "Canton", "Municipality / City"),
        "AT" to arrayOf("ولاية", "بلدية / مدينة", "State", "Municipality / City"),
        "SE" to arrayOf("مقاطعة", "بلدية / مدينة", "County", "Municipality / City"),
        "NO" to arrayOf("مقاطعة", "بلدية / مدينة", "County", "Municipality / City"),
        "DK" to arrayOf("إقليم", "بلدية / مدينة", "Region", "Municipality / City"),
        "FI" to arrayOf("إقليم", "بلدية / مدينة", "Region", "Municipality / City"),
        "PT" to arrayOf("منطقة", "بلدية / مدينة", "Region", "Municipality / City"),
        "GR" to arrayOf("إقليم", "بلدية / مدينة", "Region", "Municipality / City"),
        "PL" to arrayOf("محافظة", "مدينة", "Voivodeship", "City"),
        "RU" to arrayOf("إقليم / جمهورية", "مدينة", "Region / Republic", "City"),
        "UA" to arrayOf("إقليم", "مدينة", "Oblast", "City"),
        "US" to arrayOf("ولاية", "مدينة", "State", "City"),
        "CA" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "MX" to arrayOf("ولاية", "بلدية / مدينة", "State", "Municipality / City"),
        "BR" to arrayOf("ولاية", "بلدية / مدينة", "State", "Municipality / City"),
        "AR" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "AU" to arrayOf("ولاية", "مدينة", "State", "City"),
        "CN" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "JP" to arrayOf("محافظة", "مدينة", "Prefecture", "City"),
        "KR" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "NG" to arrayOf("ولاية", "مدينة", "State", "City"),
        "ZA" to arrayOf("مقاطعة", "مدينة", "Province", "City"),
        "KE" to arrayOf("مقاطعة", "مدينة", "County", "City"),
        "ET" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "GH" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "SN" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "ML" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "NE" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "TD" to arrayOf("إقليم", "مدينة", "Region", "City"),
        "AO" to arrayOf("مقاطعة", "بلدية / مدينة", "Province", "Municipality / City")
    )

    suspend fun placeCounts(context: Context): Map<String, Int> = withContext(Dispatchers.IO) {
        countsCache?.let { return@withContext it }
        val map = HashMap<String, Int>()
        try {
            context.assets.open("locations/counts.tsv").bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val p = line.split('\t')
                    if (p.size >= 2) map[p[0]] = p[1].toIntOrNull() ?: 0
                }
            }
        } catch (_: Exception) { }
        countsCache = map
        map
    }

    suspend fun loadCountry(context: Context, country: CountryOption): CountryData =
        withContext(Dispatchers.IO) {
            val code = country.code.uppercase()
            synchronized(cache) { cache[code]?.let { return@withContext it } }

            // Divisions (level 1)
            val divNames = HashMap<String, Pair<String, String>>() // code -> (ar, en)
            try {
                openGz(context, "locations/${code}_div.tsv.gz")?.useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val p = line.split('\t')
                        if (p.size >= 6 && p[0] == "1") {
                            val ar = p[5].ifBlank { p[3] }
                            divNames[p[2]] = ar to p[3]
                        }
                    }
                }
            } catch (_: Exception) { }

            val places = ArrayList<CityOption>()
            try {
                openGz(context, "locations/$code.tsv.gz")?.useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val p = line.split('\t')
                        if (p.size >= 11) {
                            val div = divNames[p[4]]
                            places.add(
                                CityOption(
                                    cityAr = p[10].ifBlank { p[1] },
                                    cityEn = p[2].ifBlank { p[1] },
                                    countryAr = country.nameAr,
                                    countryEn = country.nameEn,
                                    latitude = p[6].toDoubleOrNull() ?: 0.0,
                                    longitude = p[7].toDoubleOrNull() ?: 0.0,
                                    countryCode = code,
                                    divisionAr = div?.first ?: "",
                                    divisionEn = div?.second ?: "",
                                    divisionCode = p[4]
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) { }

            // Safety net: never show the same place twice in one division
            // (dataset once had city + municipality rows for one commune).
            val deduped = places.distinctBy {
                it.divisionCode + "|" + normalize(it.cityAr)
            }
            places.clear(); places.addAll(deduped)

            val byDiv = places.groupBy { it.divisionCode }
            val divisions = divNames.entries
                .map { (divCode, names) ->
                    DivisionOption(divCode, names.first, names.second, byDiv[divCode]?.size ?: 0)
                }
                .filter { it.placeCount > 0 }
                .sortedBy { it.code }
            val placeSearchText = places.map {
                normalize(it.cityAr) + " " + normalize(it.cityEn) + " " +
                    normalize(it.divisionAr) + " " + normalize(it.divisionEn)
            }
            val divisionSearchText = divisions.map {
                normalize(it.nameAr) + " " + normalize(it.nameEn)
            }
            val data = CountryData(divisions, places, byDiv, placeSearchText, divisionSearchText)
            synchronized(cache) { cache[code] = data }
            data
        }

    /** Haversine distance in km (pure, unit-tested). */
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        return 2 * r * kotlin.math.asin(kotlin.math.sqrt(a))
    }

    /** Nearest known place in [countryCode] within [maxKm], offline.
     *  Names a GPS fix by its real commune (بغلية) instead of the wilaya
     *  capital (الجزائر) a coarse geocoder returns. */
    suspend fun nearestPlace(
        context: Context, countryCode: String, lat: Double, lon: Double, maxKm: Double = 25.0
    ): CityOption? {
        val country = WorldCountriesData.countries.firstOrNull {
            it.code.equals(countryCode, ignoreCase = true)
        } ?: return null
        val data = loadCountry(context, country)
        return data.places
            .map { it to distanceKm(lat, lon, it.latitude, it.longitude) }
            .filter { it.second <= maxKm }
            .minByOrNull { it.second }?.first
    }

    private fun openGz(context: Context, path: String): BufferedReader? {
        // AAPT may strip the .gz suffix and store the asset already decompressed.
        try {
            return BufferedReader(InputStreamReader(GZIPInputStream(context.assets.open(path)), Charsets.UTF_8))
        } catch (_: Exception) { }
        return try {
            BufferedReader(InputStreamReader(context.assets.open(path.removeSuffix(".gz")), Charsets.UTF_8))
        } catch (_: Exception) { null }
    }

    /** Normalise Arabic for search: strip diacritics/tatweel, unify hamza forms. */
    fun normalize(s: String): String {
        // Strip Latin accents too, so "Boumerdes" finds "Boumerdès".
        val plain = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        val sb = StringBuilder(plain.length)
        for (ch in plain.lowercase()) {
            when (ch) {
                'أ', 'إ', 'آ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                'ـ' -> {}
                in 'ً'..'ٟ' -> {}
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .replace(Regex("\\s+"), " ").trim()
    }

    fun matches(place: CityOption, normalizedQuery: String): Boolean =
        normalize(place.cityAr).contains(normalizedQuery) ||
            place.cityEn.lowercase().contains(normalizedQuery) ||
            normalize(place.divisionAr).contains(normalizedQuery) ||
            place.divisionEn.lowercase().contains(normalizedQuery)
}
