package com.ttstream.plus.data.remote.parser

import android.util.Xml
import com.ttstream.plus.data.remote.dto.EpgProgramDto
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

// XMLTV formatındaki EPG dosyasını parse eder
@Singleton
class XmltvParser @Inject constructor() {

    private val dateFormat = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)

    fun parse(inputStream: InputStream): List<EpgProgramDto> {
        val programs = mutableListOf<EpgProgramDto>()
        val parser   = Xml.newPullParser()
        parser.setInput(inputStream, "UTF-8")

        var channelId   = ""
        var title       = ""
        var description = ""
        var startTime   = 0L
        var endTime     = 0L
        var category    = ""
        var inProgramme = false
        var inTitle     = false
        var inDesc      = false
        var inCategory  = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "programme" -> {
                            inProgramme = true
                            channelId   = parser.getAttributeValue(null, "channel") ?: ""
                            startTime   = parseTime(parser.getAttributeValue(null, "start") ?: "")
                            endTime     = parseTime(parser.getAttributeValue(null, "stop") ?: "")
                            title       = ""
                            description = ""
                            category    = ""
                        }
                        "title"    -> if (inProgramme) inTitle    = true
                        "desc"     -> if (inProgramme) inDesc     = true
                        "category" -> if (inProgramme) inCategory = true
                    }
                }
                XmlPullParser.TEXT -> {
                    when {
                        inTitle    -> title       += parser.text ?: ""
                        inDesc     -> description += parser.text ?: ""
                        inCategory -> category    += parser.text ?: ""
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "programme" -> {
                            if (channelId.isNotEmpty() && title.isNotEmpty()) {
                                programs.add(
                                    EpgProgramDto(
                                        channelId   = channelId,
                                        title       = title.trim(),
                                        description = description.trim(),
                                        startTime   = startTime,
                                        endTime     = endTime,
                                        category    = category.trim()
                                    )
                                )
                            }
                            inProgramme = false
                        }
                        "title"    -> inTitle    = false
                        "desc"     -> inDesc     = false
                        "category" -> inCategory = false
                    }
                }
            }
            event = parser.next()
        }

        return programs
    }

    private fun parseTime(raw: String): Long {
        return try {
            dateFormat.parse(raw)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
}