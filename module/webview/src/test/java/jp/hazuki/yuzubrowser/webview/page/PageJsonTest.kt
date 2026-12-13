package jp.hazuki.yuzubrowser.webview.page

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Test

/** The back/forward index of a tab, saved with the tab state (LimitCacheWebView). */
class PageJsonTest {

    private val adapter: JsonAdapter<List<Page>> = Moshi.Builder().build()
            .adapter(Types.newParameterizedType(List::class.java, Page::class.java))

    private val stored = """[{"id":1,"title":"Example","url":"https://example.com/"},{"id":2}]"""

    private val pages = listOf(
            Page(1, "Example", "https://example.com/"),
            Page(2, null, null)
    )

    @Test
    fun readsStoredFormat() {
        assertEquals(pages, adapter.fromJson(stored))
    }

    @Test
    fun writesSameFormat() {
        // Moshi leaves out null properties by default.
        assertEquals(stored, adapter.toJson(pages))
    }
}
