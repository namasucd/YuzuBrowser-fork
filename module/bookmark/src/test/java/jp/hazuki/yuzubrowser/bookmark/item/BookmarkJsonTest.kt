package jp.hazuki.yuzubrowser.bookmark.item

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isSameAs
import assertk.assertions.isTrue
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import okio.Buffer
import org.junit.Test

/**
 * The on-disk format of bookmark1.dat (BookmarkManager.load / save).
 * Pins the format so that library upgrades cannot silently change it.
 */
class BookmarkJsonTest {

    // As written by the current code: type "0", title "1", id "3", then data "2"
    // (a URL for a site, a child list for a folder).
    private val stored = """[""" +
            """{"0":2,"1":"Example","3":1600000000000,"2":"https://example.com/"},""" +
            """{"0":1,"1":"Folder","3":1600000000001,"2":[""" +
            """{"0":2,"1":"日本語","3":1600000000002,"2":"https://example.jp/?q=a&b=c"}""" +
            """]}""" +
            """]"""

    private fun read(json: String): Pair<Boolean, BookmarkFolder> {
        val root = BookmarkFolder(null, null, -1)
        val ok = JsonReader.of(Buffer().writeUtf8(json)).use { root.readForRoot(it) }
        return ok to root
    }

    private fun write(root: BookmarkFolder): String {
        val buffer = Buffer()
        JsonWriter.of(buffer).use { root.writeForRoot(it) }
        return buffer.readUtf8()
    }

    @Test
    fun readsStoredFormat() {
        val (ok, root) = read(stored)

        assertThat(ok).isTrue()
        assertThat(root.size()).isEqualTo(2)

        val site = root[0] as BookmarkSite
        assertThat(site.title).isEqualTo("Example")
        assertThat(site.id).isEqualTo(1600000000000L)
        assertThat(site.url).isEqualTo("https://example.com/")

        val folder = root[1] as BookmarkFolder
        assertThat(folder.title).isEqualTo("Folder")
        assertThat(folder.id).isEqualTo(1600000000001L)
        assertThat(folder.parent).isSameAs(root)
        assertThat(folder.size()).isEqualTo(1)

        val child = folder[0] as BookmarkSite
        assertThat(child.title).isEqualTo("日本語")
        assertThat(child.url).isEqualTo("https://example.jp/?q=a&b=c")
    }

    @Test
    fun writesSameFormat() {
        val root = BookmarkFolder(null, null, -1)
        root.add(BookmarkSite("Example", "https://example.com/", 1600000000000L))
        val folder = BookmarkFolder("Folder", root, 1600000000001L)
        folder.add(BookmarkSite("日本語", "https://example.jp/?q=a&b=c", 1600000000002L))
        root.add(folder)

        assertThat(write(root)).isEqualTo(stored)
    }

    @Test
    fun roundTrip() {
        val (_, root) = read(stored)
        assertThat(write(root)).isEqualTo(stored)
    }

    @Test
    fun missingIdGetsNewId() {
        val (ok, root) = read("""[{"0":2,"1":"No id","2":"https://example.com/"}]""")

        assertThat(ok).isTrue()
        assertThat(root[0]).isInstanceOf(BookmarkSite::class)
        assertThat(root[0].id > 0).isTrue()
    }

    @Test
    fun unknownTypeFails() {
        val (ok, _) = read("""[{"0":9,"1":"?","3":1,"2":"x"}]""")
        assertThat(ok).isFalse()
    }

    @Test
    fun notAnArrayFails() {
        val (ok, root) = read("""{"0":2}""")
        assertThat(ok).isFalse()
        assertThat(root.size()).isEqualTo(0)
    }
}
