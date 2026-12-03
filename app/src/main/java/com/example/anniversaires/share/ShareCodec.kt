package com.example.anniversaires.share

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/** Une personne échangée par QR code (année nulle si inconnue). */
data class SharedPerson(
    val name: String,
    val day: Int,
    val month: Int,
    val year: Int? = null
)

/**
 * Format du texte contenu dans les QR codes :
 *
 *     BDAY1:<Base64 URL-safe de (GZIP de [["Nom",jour,mois,année|null], ...])>
 *
 * Le même format sert pour le QR « mon profil » (1 personne) et pour le QR
 * « tous mes anniversaires » (jusqu'à quelques dizaines de personnes).
 */
object ShareCodec {

    private const val PREFIX = "BDAY1:"
    private const val MAX_PEOPLE = 500
    private const val MAX_NAME_LENGTH = 100
    private const val B64_FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING

    fun encode(people: List<SharedPerson>): String {
        val array = JSONArray()
        people.forEach { p ->
            array.put(
                JSONArray()
                    .put(p.name)
                    .put(p.day)
                    .put(p.month)
                    .put(p.year ?: JSONObject.NULL)
            )
        }
        val buffer = ByteArrayOutputStream()
        GZIPOutputStream(buffer).use { it.write(array.toString().toByteArray(Charsets.UTF_8)) }
        return PREFIX + Base64.encodeToString(buffer.toByteArray(), B64_FLAGS)
    }

    /**
     * Décode le contenu d'un QR code. Renvoie null si le texte n'est pas au bon format.
     * Les entrées invalides (nom vide, date inexistante…) sont ignorées.
     */
    fun decode(text: String): List<SharedPerson>? {
        if (!text.startsWith(PREFIX)) return null
        return try {
            val bytes = Base64.decode(text.removePrefix(PREFIX), B64_FLAGS)
            val json = GZIPInputStream(bytes.inputStream())
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(json)
            if (array.length() > MAX_PEOPLE) return null

            (0 until array.length()).mapNotNull { i ->
                val entry = array.getJSONArray(i)
                val name = entry.getString(0).trim()
                val day = entry.getInt(1)
                val month = entry.getInt(2)
                val year = if (entry.isNull(3)) null else entry.getInt(3)

                val validDate = runCatching { LocalDate.of(year ?: 2000, month, day) }.getOrNull()
                if (name.isBlank() || name.length > MAX_NAME_LENGTH || validDate == null) {
                    null
                } else {
                    SharedPerson(name, day, month, year)
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
