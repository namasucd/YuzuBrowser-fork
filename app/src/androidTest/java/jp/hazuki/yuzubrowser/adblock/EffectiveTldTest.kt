/*
 * Copyright (C) 2017-2021 Hazuki
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package jp.hazuki.yuzubrowser.adblock

import androidx.test.ext.junit.runners.AndroidJUnit4
import jp.hazuki.yuzubrowser.adblock.filter.unified.element.ElementContainer.Companion.removeEffectiveTld
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The public suffix list comes from OkHttp's Android assets, so this runs on a device.
 * If the list cannot be read, every lookup returns null and third-party checks silently pass.
 */
@RunWith(AndroidJUnit4::class)
class EffectiveTldTest {

    @Test
    fun effectiveTldPlusOne() {
        assertEquals("example.com", "www.example.com".effectiveTldPlusOne())
        assertEquals("example.com", "example.com".effectiveTldPlusOne())
        assertEquals("yahoo.co.jp", "news.yahoo.co.jp".effectiveTldPlusOne())
        assertEquals("example.github.io", "a.example.github.io".effectiveTldPlusOne())
        assertNull("com".effectiveTldPlusOne())
        assertNull("co.jp".effectiveTldPlusOne())
        assertNull("localhost".effectiveTldPlusOne())
        assertNull("bad host".effectiveTldPlusOne())
    }

    @Test
    fun removeEffectiveTld() {
        assertEquals("www.example.", "www.example.com".removeEffectiveTld())
        assertEquals("news.yahoo.", "news.yahoo.co.jp".removeEffectiveTld())
        assertNull("co.jp".removeEffectiveTld())
    }
}
