package com.example

import com.example.domain.engine.DomainRuleEntry
import com.example.domain.engine.FilterEngine
import com.example.domain.model.TrackerCategory
import com.example.vpn.DnsPacketCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class FilterEngineTest {

    @Test
    fun parseHostsLines_supportsHostsAbpAndPlainFormats() {
        val raw = """
            # Comment line
            127.0.0.1 localhost
            0.0.0.0 ads.doubleclick.net # inline comment
            127.0.0.1 tracker.example.org
            ||analytics.tiktok.com^
            @@||allow.example.com^
            metrics.samsung.com
        """.trimIndent()

        val parsed = FilterEngine.parseHostsLines(BufferedReader(StringReader(raw)))
        assertEquals(
            listOf(
                "ads.doubleclick.net",
                "tracker.example.org",
                "analytics.tiktok.com",
                "metrics.samsung.com",
            ),
            parsed,
        )
    }

    @Test
    fun evaluateDomain_respectsAllowlistAndSubdomainHierarchy() {
        val engine = FilterEngine()
        engine.updateSnapshot(
            allowlist = setOf("safe.doubleclick.net"),
            customBlocklist = setOf("telemetry.vendor.io"),
            blockedDomains = mapOf(
                "doubleclick.net" to DomainRuleEntry(
                    category = TrackerCategory.ADVERTISING,
                    sourceName = "AdAway Official Hosts",
                ),
            ),
        )

        val blockedSubdomain = engine.evaluateDomain("ad-12.doubleclick.net")
        assertTrue(blockedSubdomain.isBlocked)
        assertEquals("doubleclick.net", blockedSubdomain.matchedRule)

        val allowedOverride = engine.evaluateDomain("safe.doubleclick.net")
        assertFalse(allowedOverride.isBlocked)
        assertEquals("User Allowlist", allowedOverride.sourceName)

        val customBlocked = engine.evaluateDomain("sub.telemetry.vendor.io")
        assertTrue(customBlocked.isBlocked)
        assertEquals(TrackerCategory.CUSTOM_BLOCK, customBlocked.category)
    }

    @Test
    fun dnsPacketCodec_parsesIpv4UdpQueryAndBuildsNxdomainResponse() {
        val qName = byteArrayOf(
            3, 'a'.code.toByte(), 'd'.code.toByte(), 's'.code.toByte(),
            7, 'e'.code.toByte(), 'x'.code.toByte(), 'a'.code.toByte(),
            'm'.code.toByte(), 'p'.code.toByte(), 'l'.code.toByte(), 'e'.code.toByte(),
            3, 'c'.code.toByte(), 'o'.code.toByte(), 'm'.code.toByte(),
            0,
        )
        val dnsQuery = ByteArray(12 + qName.size + 4)
        dnsQuery[0] = 0x12; dnsQuery[1] = 0x34 // Tx ID
        dnsQuery[2] = 0x01; dnsQuery[3] = 0x00 // Standard query RD=1
        dnsQuery[5] = 0x01 // QDCOUNT = 1
        System.arraycopy(qName, 0, dnsQuery, 12, qName.size)
        val qEnd = 12 + qName.size
        dnsQuery[qEnd] = 0x00; dnsQuery[qEnd + 1] = 0x01 // QTYPE A
        dnsQuery[qEnd + 2] = 0x00; dnsQuery[qEnd + 3] = 0x01 // QCLASS IN

        val udpLen = 8 + dnsQuery.size
        val totalLen = 20 + udpLen
        val packet = ByteArray(totalLen)
        packet[0] = 0x45.toByte()
        packet[2] = ((totalLen ushr 8) and 0xFF).toByte()
        packet[3] = (totalLen and 0xFF).toByte()
        packet[9] = 17 // UDP
        // src 10.111.222.1 -> dst 10.111.222.2
        packet[12] = 10; packet[13] = 111; packet[14] = 222.toByte(); packet[15] = 1
        packet[16] = 10; packet[17] = 111; packet[18] = 222.toByte(); packet[19] = 2
        // src port 51234, dst port 53
        packet[20] = 0xC8.toByte(); packet[21] = 0x22
        packet[22] = 0x00; packet[23] = 53
        packet[24] = ((udpLen ushr 8) and 0xFF).toByte()
        packet[25] = (udpLen and 0xFF).toByte()
        System.arraycopy(dnsQuery, 0, packet, 28, dnsQuery.size)

        val parsed = DnsPacketCodec.parseIpUdpDns(packet, packet.size)
        assertNotNull(parsed)
        assertEquals("ads.example.com", parsed!!.queryDomain)

        val response = DnsPacketCodec.buildBlockedDnsResponse(parsed, useZeroIp = false)
        assertTrue(response.size > 28)
        assertEquals(0x83.toByte(), response[28 + 3]) // RA=1, RCODE=3 (NXDOMAIN)
    }
}
