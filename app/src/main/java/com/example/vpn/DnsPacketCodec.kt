package com.example.vpn

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

data class ParsedDnsPacket(
    val ipHeaderLen: Int,
    val srcIp: ByteArray,
    val dstIp: ByteArray,
    val srcPort: Int,
    val dstPort: Int,
    val dnsPayload: ByteArray,
    val queryDomain: String,
    val queryType: Int,
    val queryEndOffsetInDns: Int,
)

object DnsPacketCodec {

    fun parseIpUdpDns(packet: ByteArray, length: Int): ParsedDnsPacket? {
        if (length < 28) return null
        val version = (packet[0].toInt() ushr 4) and 0x0F
        if (version != 4) return null

        val ipHeaderLen = (packet[0].toInt() and 0x0F) * 4
        if (ipHeaderLen < 20 || length < ipHeaderLen + 8) return null

        val protocol = packet[9].toInt() and 0xFF
        if (protocol != 17) return null // UDP only

        val srcIp = packet.copyOfRange(12, 16)
        val dstIp = packet.copyOfRange(16, 20)

        val srcPort = ((packet[ipHeaderLen].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLen + 1].toInt() and 0xFF)
        val dstPort = ((packet[ipHeaderLen + 2].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLen + 3].toInt() and 0xFF)
        if (dstPort != 53) return null

        val udpLength = ((packet[ipHeaderLen + 4].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLen + 5].toInt() and 0xFF)
        val dnsOffset = ipHeaderLen + 8
        val dnsLen = minOf(udpLength - 8, length - dnsOffset)
        if (dnsLen < 12) return null

        val dnsPayload = packet.copyOfRange(dnsOffset, dnsOffset + dnsLen)
        val qdCount = ((dnsPayload[4].toInt() and 0xFF) shl 8) or (dnsPayload[5].toInt() and 0xFF)
        if (qdCount < 1) return null

        val (domain, nextOffset) = readDnsName(dnsPayload, 12) ?: return null
        if (nextOffset + 4 > dnsPayload.size) return null

        val qType = ((dnsPayload[nextOffset].toInt() and 0xFF) shl 8) or
            (dnsPayload[nextOffset + 1].toInt() and 0xFF)

        return ParsedDnsPacket(
            ipHeaderLen = ipHeaderLen,
            srcIp = srcIp,
            dstIp = dstIp,
            srcPort = srcPort,
            dstPort = dstPort,
            dnsPayload = dnsPayload,
            queryDomain = domain,
            queryType = qType,
            queryEndOffsetInDns = nextOffset + 4,
        )
    }

    fun buildBlockedDnsResponse(request: ParsedDnsPacket, useZeroIp: Boolean): ByteArray {
        val reqDns = request.dnsPayload
        val qEnd = request.queryEndOffsetInDns.coerceAtMost(reqDns.size)

        val out = ByteArrayOutputStream(qEnd + 32)
        // Transaction ID
        out.write(reqDns[0].toInt())
        out.write(reqDns[1].toInt())

        val rd = reqDns[2].toInt() and 0x01
        // Flags: QR=1, Opcode=0, AA=0, TC=0, RD=req.RD | RA=1, Z=0, RCODE=0 (if zero IP) or 3 (NXDOMAIN)
        out.write(0x80 or rd)
        val canReturnZeroIp = useZeroIp && (request.queryType == 1 || request.queryType == 28)
        out.write(if (canReturnZeroIp) 0x80 else 0x83)

        // QDCOUNT = 1
        out.write(0x00)
        out.write(0x01)
        // ANCOUNT = 1 if zero IP, else 0
        out.write(0x00)
        out.write(if (canReturnZeroIp) 0x01 else 0x00)
        // NSCOUNT = 0, ARCOUNT = 0
        out.write(0x00); out.write(0x00)
        out.write(0x00); out.write(0x00)

        // Copy Question Section
        out.write(reqDns, 12, qEnd - 12)

        if (canReturnZeroIp) {
            // Pointer to QNAME at offset 12 (0xC00C)
            out.write(0xC0); out.write(0x0C)
            if (request.queryType == 1) {
                // TYPE A, CLASS IN, TTL 60s, RDLENGTH 4, 0.0.0.0
                out.write(0x00); out.write(0x01)
                out.write(0x00); out.write(0x01)
                out.write(0x00); out.write(0x00); out.write(0x00); out.write(0x3C)
                out.write(0x00); out.write(0x04)
                out.write(0x00); out.write(0x00); out.write(0x00); out.write(0x00)
            } else {
                // TYPE AAAA, CLASS IN, TTL 60s, RDLENGTH 16, ::
                out.write(0x00); out.write(0x1C)
                out.write(0x00); out.write(0x01)
                out.write(0x00); out.write(0x00); out.write(0x00); out.write(0x3C)
                out.write(0x00); out.write(0x10)
                repeat(16) { out.write(0x00) }
            }
        }

        return wrapDnsInIpUdp(request, out.toByteArray())
    }

    fun wrapDnsInIpUdp(request: ParsedDnsPacket, dnsResponse: ByteArray): ByteArray {
        val ipHeaderLen = 20
        val udpLen = 8 + dnsResponse.size
        val totalLen = ipHeaderLen + udpLen
        val packet = ByteArray(totalLen)
        val buf = ByteBuffer.wrap(packet)

        // IPv4 Header (20 bytes)
        buf.put(0x45.toByte()) // Version 4, IHL 5
        buf.put(0x00.toByte()) // DSCP / ECN
        buf.putShort(totalLen.toShort())
        buf.putShort(0.toShort()) // Identification
        buf.putShort(0x4000.toShort()) // Don't fragment
        buf.put(64.toByte()) // TTL
        buf.put(17.toByte()) // Protocol UDP
        buf.putShort(0.toShort()) // Checksum placeholder
        // Swap src and dst IP
        buf.put(request.dstIp)
        buf.put(request.srcIp)

        // Compute IPv4 header checksum
        val ipChecksum = computeChecksum(packet, 0, ipHeaderLen)
        packet[10] = ((ipChecksum ushr 8) and 0xFF).toByte()
        packet[11] = (ipChecksum and 0xFF).toByte()

        // UDP Header (8 bytes) - swap src and dst port
        buf.putShort(request.dstPort.toShort())
        buf.putShort(request.srcPort.toShort())
        buf.putShort(udpLen.toShort())
        buf.putShort(0.toShort()) // UDP checksum (optional for IPv4, 0 = disabled, or compute below)

        // DNS Payload
        buf.put(dnsResponse)

        // Compute UDP checksum with pseudo-header
        val udpChecksum = computeUdpChecksum(packet, ipHeaderLen, udpLen, request.dstIp, request.srcIp)
        packet[ipHeaderLen + 6] = ((udpChecksum ushr 8) and 0xFF).toByte()
        packet[ipHeaderLen + 7] = (udpChecksum and 0xFF).toByte()

        return packet
    }

    private fun readDnsName(dns: ByteArray, startOffset: Int): Pair<String, Int>? {
        val labels = ArrayList<String>()
        var offset = startOffset
        var jumped = false
        var endOffset = startOffset
        var safety = 0

        while (offset < dns.size && safety++ < 64) {
            val len = dns[offset].toInt() and 0xFF
            if (len == 0) {
                if (!jumped) endOffset = offset + 1
                break
            }
            if ((len and 0xC0) == 0xC0) {
                if (offset + 1 >= dns.size) return null
                if (!jumped) endOffset = offset + 2
                val ptr = ((len and 0x3F) shl 8) or (dns[offset + 1].toInt() and 0xFF)
                offset = ptr
                jumped = true
            } else {
                offset++
                if (offset + len > dns.size) return null
                labels.add(String(dns, offset, len, Charsets.US_ASCII))
                offset += len
            }
        }
        if (labels.isEmpty()) return null
        return labels.joinToString(".") to endOffset
    }

    private fun computeChecksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0L
        var i = offset
        val end = offset + length
        while (i < end - 1) {
            val word = ((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)
            sum += word
            i += 2
        }
        if (i < end) {
            sum += (data[i].toInt() and 0xFF) shl 8
        }
        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        return (sum.inv() and 0xFFFF).toInt()
    }

    private fun computeUdpChecksum(
        packet: ByteArray,
        udpOffset: Int,
        udpLen: Int,
        srcIp: ByteArray,
        dstIp: ByteArray,
    ): Int {
        var sum = 0L
        // Pseudo-header
        for (i in 0 until 4 step 2) {
            sum += ((srcIp[i].toInt() and 0xFF) shl 8) or (srcIp[i + 1].toInt() and 0xFF)
            sum += ((dstIp[i].toInt() and 0xFF) shl 8) or (dstIp[i + 1].toInt() and 0xFF)
        }
        sum += 17L // UDP protocol
        sum += udpLen.toLong()

        var i = udpOffset
        val end = udpOffset + udpLen
        while (i < end - 1) {
            val word = ((packet[i].toInt() and 0xFF) shl 8) or (packet[i + 1].toInt() and 0xFF)
            sum += word
            i += 2
        }
        if (i < end) {
            sum += (packet[i].toInt() and 0xFF) shl 8
        }
        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        val checksum = (sum.inv() and 0xFFFF).toInt()
        return if (checksum == 0) 0xFFFF else checksum
    }
}
