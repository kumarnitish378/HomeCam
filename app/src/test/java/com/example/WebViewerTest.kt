package com.example

import com.example.core.WebOrigins
import com.example.pairing.PairingInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class WebViewerTest {

    @Test
    fun allowsGithubPagesAndLocalhost() {
        assertTrue(WebOrigins.isAllowed("https://kumarnitish378.github.io"))
        assertTrue(WebOrigins.isAllowed("https://someone-else.github.io"))
        assertTrue(WebOrigins.isAllowed("http://localhost:8000"))
        assertTrue(WebOrigins.isAllowed("http://127.0.0.1:5500"))
    }

    @Test
    fun rejectsOtherOrigins() {
        assertFalse(WebOrigins.isAllowed("http://kumarnitish378.github.io")) // not HTTPS
        assertFalse(WebOrigins.isAllowed("https://evil.com"))
        assertFalse(WebOrigins.isAllowed("https://github.io.evil.com"))
        assertFalse(WebOrigins.isAllowed("https://a.b.github.io"))
        assertFalse(WebOrigins.isAllowed("null"))
    }

    private val remoteCam = PairingInfo(
        name = "Front Door",
        host = "192.168.1.5",
        port = 8080,
        token = "abc123",
        remoteHost = "nitishcam.duckdns.org",
        remotePort = 8443,
        certFp = "ab".repeat(32)
    )

    @Test
    fun webLinkCarriesPairingAfterHash() {
        val url = remoteCam.toWebViewerUrl("https://x.github.io/HomeCam/")!!
        assertTrue(url.startsWith("https://x.github.io/HomeCam/#pair="))
        assertFalse(url.contains("+"))
        val inner = URLDecoder.decode(url.substringAfter("#pair="), "UTF-8")
        val back = PairingInfo.fromUriString(inner)!!
        assertEquals("Front Door", back.name)
        assertEquals("nitishcam.duckdns.org", back.remoteHost)
        assertEquals(remoteCam.certFp, back.certFp)
        assertEquals("abc123", back.token)
    }

    @Test
    fun noWebLinkWithoutInternetAccess() {
        assertNull(remoteCam.copy(remoteHost = "").toWebViewerUrl())
        assertNull(remoteCam.copy(certFp = "").toWebViewerUrl())
    }
}
