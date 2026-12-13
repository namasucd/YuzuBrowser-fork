package jp.hazuki.yuzubrowser.legacy

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import jp.hazuki.yuzubrowser.legacy.readitlater.ReadItem
import jp.hazuki.yuzubrowser.legacy.useragent.UserAgent
import jp.hazuki.yuzubrowser.legacy.webencode.WebTextEncode
import org.junit.Test

/**
 * Lists stored as JSON with the Moshi codegen adapters
 * (UserAgentList, WebTextEncodeList, ReadItLaterIndex).
 */
class JsonModelTest {

    private val moshi = Moshi.Builder().build()

    private inline fun <reified T> listAdapter(): JsonAdapter<List<T>> =
            moshi.adapter(Types.newParameterizedType(List::class.java, T::class.java))

    private fun <T> assertRoundTrip(adapter: JsonAdapter<List<T>>, json: String, value: List<T>) {
        assertThat(adapter.fromJson(json)).isEqualTo(value)
        assertThat(adapter.toJson(value)).isEqualTo(json)
    }

    @Test
    fun userAgent() {
        assertRoundTrip(
                listAdapter<UserAgent>(),
                """[{"1":"Test UA","0":"Mozilla/5.0 (Test)"}]""",
                listOf(UserAgent("Test UA", "Mozilla/5.0 (Test)"))
        )
    }

    @Test
    fun webTextEncode() {
        assertRoundTrip(
                listAdapter<WebTextEncode>(),
                """[{"0":"UTF-8"},{"0":"Shift_JIS"}]""",
                listOf(WebTextEncode("UTF-8"), WebTextEncode("Shift_JIS"))
        )
    }

    @Test
    fun readItem() {
        assertRoundTrip(
                listAdapter<ReadItem>(),
                """[{"time":1600000000000,"url":"https://example.com/","title":"Example"}]""",
                listOf(ReadItem(1600000000000L, "https://example.com/", "Example"))
        )
    }
}
