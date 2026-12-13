package jp.hazuki.yuzubrowser.search.model.provider

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.squareup.moshi.Moshi
import org.junit.Test

/**
 * The format of searchUrl.json (SearchUrlManager), read and written by the
 * Moshi codegen adapter. Guards against Kotlin / Moshi upgrades changing it.
 */
class SearchSettingsJsonTest {

    private val adapter = Moshi.Builder().build().adapter(SearchSettings::class.java)

    private val stored = """{"sel":2,"idc":3,"item":[""" +
            """{"3":1,"0":"Google","1":"https://www.google.com/search?q=%s","2":-1,"4":true},""" +
            """{"3":2,"0":"Bing","1":"https://www.bing.com/search?q=%s","2":-16776961,"4":false}""" +
            """]}"""

    private val settings = SearchSettings(2, 3, listOf(
            SearchUrl(1, "Google", "https://www.google.com/search?q=%s", -1, true),
            SearchUrl(2, "Bing", "https://www.bing.com/search?q=%s", -16776961, false)
    ))

    @Test
    fun readsStoredFormat() {
        assertThat(adapter.fromJson(stored)).isEqualTo(settings)
    }

    @Test
    fun writesSameFormat() {
        assertThat(adapter.toJson(settings)).isEqualTo(stored)
    }

    @Test
    fun missingUseFaviconDefaultsToTrue() {
        // Files written before "4" (isUseFavicon) existed.
        val old = """{"sel":0,"idc":1,"item":[{"3":0,"0":"Old","1":"https://example.com/?q=%s","2":0}]}"""

        val item = adapter.fromJson(old)!!.items[0]

        assertThat(item.isUseFavicon).isEqualTo(true)
    }
}
