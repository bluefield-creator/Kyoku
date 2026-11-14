package app.kyoku.store

import app.kyoku.booru.Credentials
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CodecTest {
    @Test
    fun `string list survives a round trip`() {
        val values = listOf("1girl solo", "\"quoted\"", "line\nbreak", "back\\slash", "日本語", "")

        assertEquals(values, StringListCodec.decode(StringListCodec.encode(values)))
    }

    @Test
    fun `empty string list survives a round trip`() {
        assertEquals(emptyList(), StringListCodec.decode(StringListCodec.encode(emptyList())))
    }

    @Test
    fun `string list encodes as a json array`() {
        assertEquals("""["a","b"]""", StringListCodec.encode(listOf("a", "b")))
    }

    @Test
    fun `missing string list decodes as empty`() {
        assertTrue(StringListCodec.decode(null).isEmpty())
    }

    @Test
    fun `corrupt string list decodes as empty`() {
        assertTrue(StringListCodec.decode("not json").isEmpty())
        assertTrue(StringListCodec.decode("""{"a":1}""").isEmpty())
        assertTrue(StringListCodec.decode("""["a",""").isEmpty())
    }

    @Test
    fun `credentials survive a round trip`() {
        val credentials = Credentials("nene \"momo\"", "k3y/with+symbols=")

        assertEquals(credentials, CredentialsCodec.decode(CredentialsCodec.encode(credentials)))
    }

    @Test
    fun `missing credentials decode as null`() {
        assertNull(CredentialsCodec.decode(null))
    }

    @Test
    fun `corrupt credentials decode as null`() {
        assertNull(CredentialsCodec.decode("not json"))
        assertNull(CredentialsCodec.decode("""{"user":"nene"}"""))
        assertNull(CredentialsCodec.decode("[]"))
    }
}
