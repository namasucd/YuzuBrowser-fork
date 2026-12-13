package jp.hazuki.yuzubrowser.bookmark.netscape

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFailure
import assertk.assertions.isInstanceOf
import jp.hazuki.yuzubrowser.bookmark.item.BookmarkFolder
import jp.hazuki.yuzubrowser.bookmark.item.BookmarkSite
import jp.hazuki.yuzubrowser.favicon.FaviconManager
import org.junit.Test
import org.mockito.Mockito.mock
import java.io.BufferedWriter
import java.io.StringWriter

/** HTML bookmark import / export (Netscape format, as other browsers write it). */
class NetscapeBookmarkTest {

    private fun parse(html: String): BookmarkFolder {
        val root = BookmarkFolder(null, null, -1)
        // Only used when an <A> has an ICON data URL; none of these inputs do.
        val favicon = mock(FaviconManager::class.java)
        NetscapeBookmarkParser(root, favicon).parse(html.byteInputStream())
        return root
    }

    private fun create(root: BookmarkFolder): String {
        val out = StringWriter()
        BufferedWriter(out).use { NetscapeBookmarkCreator(root).create(it) }
        return out.toString()
    }

    @Test
    fun parsesNestedFolders() {
        val html = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=UTF-8">
            <TITLE>Bookmarks</TITLE>
            <H1>Bookmarks</H1>
            <DL><p>
                <DT><A HREF="https://example.com/" ADD_DATE="1600000000">Example</A>
                <DT><H3 ADD_DATE="1600000000">Folder</H3>
                <DL><p>
                    <DT><A HREF="https://example.jp/?q=a&amp;b=c">日本語</A>
                    <DT><A HREF="">empty href is skipped</A>
                </DL><p>
            </DL><p>
        """.trimIndent()

        val root = parse(html)

        assertThat(root.size()).isEqualTo(2)
        val site = root[0] as BookmarkSite
        assertThat(site.title).isEqualTo("Example")
        assertThat(site.url).isEqualTo("https://example.com/")

        val folder = root[1] as BookmarkFolder
        assertThat(folder.title).isEqualTo("Folder")
        assertThat(folder.size()).isEqualTo(1)
        val child = folder[0] as BookmarkSite
        assertThat(child.title).isEqualTo("日本語")
        assertThat(child.url).isEqualTo("https://example.jp/?q=a&b=c")
    }

    @Test
    fun rejectsOtherDocType() {
        val html = "<!DOCTYPE html><html><body><dl></dl></body></html>"
        assertThat { parse(html) }.isFailure().isInstanceOf(NetscapeBookmarkException::class)
    }

    @Test
    fun writesNetscapeFormat() {
        val root = BookmarkFolder(null, null, -1)
        root.add(BookmarkSite("Example", "https://example.com/", 1600000000000L))
        val folder = BookmarkFolder("Folder", root, 1600000001000L)
        folder.add(BookmarkSite("Child", "https://example.jp/", 1600000002000L))
        root.add(folder)

        val expected = "<!DOCTYPE NETSCAPE-Bookmark-file-1>\n" +
                "<!-- This is an automatically generated file.\n" +
                "     It will be read and overwritten.\n" +
                "     DO NOT EDIT! -->\n" +
                "<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n" +
                "<TITLE>Bookmarks</TITLE>\n" +
                "<H1>Bookmarks</H1>\n" +
                "<DL><p>\n" +
                "    <DT><A HREF=\"https://example.com/\" ADD_DATE=\"1600000000\" LAST_VISIT=\"1600000000\" LAST_MODIFIED=\"1600000000\">Example</A>\n" +
                "    <DT><H3 ADD_DATE=\"1600000001\" LAST_MODIFIED=\"1600000001\">Folder</H3>\n" +
                "    <DL><p>\n" +
                "        <DT><A HREF=\"https://example.jp/\" ADD_DATE=\"1600000002\" LAST_VISIT=\"1600000002\" LAST_MODIFIED=\"1600000002\">Child</A>\n" +
                "    </DL><p>\n" +
                "</DL><p>\n"

        assertThat(create(root)).isEqualTo(expected)
    }

    @Test
    fun exportThenImport() {
        val root = BookmarkFolder(null, null, -1)
        root.add(BookmarkSite("Example", "https://example.com/", 1600000000000L))
        val folder = BookmarkFolder("Folder", root, 1600000001000L)
        folder.add(BookmarkSite("Child", "https://example.jp/", 1600000002000L))
        root.add(folder)

        val imported = parse(create(root))

        assertThat(imported.size()).isEqualTo(2)
        assertThat((imported[0] as BookmarkSite).url).isEqualTo("https://example.com/")
        val importedFolder = imported[1] as BookmarkFolder
        assertThat(importedFolder.title).isEqualTo("Folder")
        assertThat((importedFolder[0] as BookmarkSite).url).isEqualTo("https://example.jp/")
    }
}
