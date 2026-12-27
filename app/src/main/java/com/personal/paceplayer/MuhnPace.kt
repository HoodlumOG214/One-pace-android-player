package com.personal.paceplayer

import android.content.Context
import org.json.JSONObject

object MuhnPace {
    private var data: JSONObject? = null

    private fun load(ctx: Context): JSONObject {
        data?.let { return it }
        val json = runCatching {
            ctx.assets.open("muhn_pace_dubs.json").bufferedReader().use { it.readText() }
        }.getOrNull()
        return (if (json != null) JSONObject(json) else JSONObject()).also { data = it }
    }

    private fun normalize(s: String): String =
        s.lowercase()
            .replace("-", " ")
            .replace("'", "")
            .replace(Regex("""[^a-z0-9\s]"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()

    fun find(ctx: Context, ep: Episode): String? {
        val root = load(ctx)
        val wantTitle = normalize(ep.arcTitle)
        val wantSlug = normalize(ep.arcSlug)
        val epKey = ep.number.toString()

        val keys = root.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val nk = normalize(k)
            if (nk == wantTitle || nk == wantSlug || nk.contains(wantTitle) || wantTitle.contains(nk)) {
                val eps = root.optJSONObject(k) ?: continue
                val url = eps.optString(epKey)
                if (url.startsWith("http")) return url
            }
        }
        return null
    }
}
