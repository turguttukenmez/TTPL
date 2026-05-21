package com.ttstream.plus.data.remote.parser

import com.ttstream.plus.domain.model.Channel
import javax.inject.Inject
import javax.inject.Singleton

// M3U playlist dosyasını parse eder
@Singleton
class M3UParser @Inject constructor() {

    // M3U metnini kanal listesine dönüştürür
    fun parse(content: String, sourceId: Long): List<Channel> {
        val channels = mutableListOf<Channel>()
        val lines    = content.lines()
        var index    = 0

        while (index < lines.size) {
            val line = lines[index].trim()

            if (line.startsWith("#EXTINF:")) {
                val name       = extractName(line)
                val logoUrl    = extractAttribute(line, "tvg-logo")
                val groupTitle = extractAttribute(line, "group-title")
                val tvgId      = extractAttribute(line, "tvg-id")
                val tvgName    = extractAttribute(line, "tvg-name")

                // Bir sonraki satır stream URL'si olmalı
                val urlLine = lines.getOrNull(index + 1)?.trim() ?: ""
                if (urlLine.startsWith("http") || urlLine.startsWith("rtmp")) {
                    channels.add(
                        Channel(
                            sourceId   = sourceId,
                            name       = name,
                            streamUrl  = urlLine,
                            logoUrl    = logoUrl,
                            groupTitle = groupTitle,
                            tvgId      = tvgId,
                            tvgName    = tvgName,
                            sortOrder  = channels.size
                        )
                    )
                    index += 2
                    continue
                }
            }
            index++
        }

        return channels
    }

    private fun extractName(extinfLine: String): String {
        val commaIndex = extinfLine.lastIndexOf(',')
        return if (commaIndex >= 0) extinfLine.substring(commaIndex + 1).trim() else ""
    }

    private fun extractAttribute(line: String, attribute: String): String {
        val regex = Regex("""$attribute="([^"]*)"""")
        return regex.find(line)?.groupValues?.getOrNull(1) ?: ""
    }
}