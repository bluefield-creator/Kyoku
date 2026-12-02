package app.kyoku.settings

import app.kyoku.store.CustomSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SiteAddressTest {
    @Test
    fun `a bare host becomes an https site named after the host`() {
        assertEquals(
            CustomSource("custom:www.booru.example", "booru.example", "https://www.booru.example/"),
            customSourceOf("www.booru.example", ""),
        )
    }

    @Test
    fun `paths and queries are dropped and the given name wins`() {
        assertEquals(
            CustomSource("custom:booru.example:8443", "Example", "https://booru.example:8443/"),
            customSourceOf(" https://booru.example:8443/posts?tags=blue ", " Example "),
        )
    }

    @Test
    fun `blank and unparsable addresses are rejected`() {
        assertNull(customSourceOf("  ", "Example"))
        assertNull(customSourceOf("https://", "Example"))
    }
}
