package foo.starred.konfig.ui.util

import foo.starred.cascade.graphics.font.CascadeFonts

object KonfigTextWrapUtil {
    fun wrap(raw: String, width: Float, size: Float): List<String> = buildList {
        for (paragraph in raw.split('\n')) {
            var builder = StringBuilder()

            for (word in paragraph.split(' ')) {
                val candidate = "$builder $word".trimStart()

                if (builder.isEmpty() || CascadeFonts.sans.width(candidate, size) <= width) {
                    builder = StringBuilder(candidate)
                    continue
                }

                add(builder.toString())
                builder = StringBuilder(word)
            }

            add(builder.toString())
        }
    }
}
