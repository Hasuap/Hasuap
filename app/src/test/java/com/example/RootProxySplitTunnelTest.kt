package com.example

import com.example.model.SplitTunnelMode
import com.example.vpn.HasuapVpnService
import com.example.vpn.RootSystemHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootProxySplitTunnelTest {

    @Test
    fun `bypass mode clears old chains, returns for bypassed UIDs and redirects remaining TCP`() {
        val cmds = RootSystemHelper.buildNatProxyCommands(
            selfUid = 10250,
            redirectPort = 2081,
            splitMode = SplitTunnelMode.BYPASS,
            targetUids = listOf(10311, 10250, 10305, 10311, -5, 1051)
        )

        assertTrue(cmds.first().contains("-D OUTPUT -p tcp -j ${RootSystemHelper.NAT_CHAIN_NAME}"))
        assertTrue(cmds.contains("iptables -t nat -N ${RootSystemHelper.NAT_CHAIN_NAME}"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 10250 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 0 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 1051 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -d 127.0.0.0/8 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 10305 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 10311 -j RETURN"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -p tcp -j REDIRECT --to-ports 2081"))
        assertEquals("iptables -t nat -A OUTPUT -p tcp -j ${RootSystemHelper.NAT_CHAIN_NAME}", cmds.last())

        val bypassIdx = cmds.indexOf("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -m owner --uid-owner 10305 -j RETURN")
        val redirectIdx = cmds.indexOf("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -p tcp -j REDIRECT --to-ports 2081")
        assertTrue(bypassIdx in 0 until redirectIdx)
    }

    @Test
    fun `only mode redirects solely selected UIDs and skips catch-all redirect`() {
        val cmds = RootSystemHelper.buildNatProxyCommands(
            selfUid = 10250,
            redirectPort = 2081,
            splitMode = SplitTunnelMode.ONLY,
            targetUids = listOf(10401, 10402)
        )

        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -p tcp -m owner --uid-owner 10401 -j REDIRECT --to-ports 2081"))
        assertTrue(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -p tcp -m owner --uid-owner 10402 -j REDIRECT --to-ports 2081"))
        assertFalse(cmds.contains("iptables -t nat -A ${RootSystemHelper.NAT_CHAIN_NAME} -p tcp -j REDIRECT --to-ports 2081"))
        assertEquals("iptables -t nat -A OUTPUT -p tcp -j ${RootSystemHelper.NAT_CHAIN_NAME}", cmds.last())
    }

    @Test
    fun `only mode with empty uids and all mode emit cleanup commands only`() {
        val clearCmds = RootSystemHelper.buildClearNatProxyCommands()
        val onlyEmpty = RootSystemHelper.buildNatProxyCommands(
            selfUid = 10250,
            redirectPort = 2081,
            splitMode = SplitTunnelMode.ONLY,
            targetUids = emptyList()
        )
        val allMode = RootSystemHelper.buildNatProxyCommands(
            selfUid = 10250,
            redirectPort = 2081,
            splitMode = SplitTunnelMode.ALL,
            targetUids = listOf(10401)
        )

        assertEquals(clearCmds, onlyEmpty)
        assertEquals(clearCmds, allMode)
    }

    @Test
    fun `quic drop commands mirror split mode per-app selection`() {
        val bypassQuic = RootSystemHelper.buildQuicDropCommands(
            selfUid = 10250,
            splitMode = SplitTunnelMode.BYPASS,
            targetUids = listOf(10305)
        )
        assertTrue(bypassQuic.contains("iptables -t filter -A ${RootSystemHelper.QUIC_CHAIN_NAME} -m owner --uid-owner 10305 -j RETURN"))
        assertTrue(bypassQuic.contains("iptables -t filter -A ${RootSystemHelper.QUIC_CHAIN_NAME} -p udp --dport 443 -j REJECT"))

        val onlyQuic = RootSystemHelper.buildQuicDropCommands(
            selfUid = 10250,
            splitMode = SplitTunnelMode.ONLY,
            targetUids = listOf(10401)
        )
        assertTrue(onlyQuic.contains("iptables -t filter -A ${RootSystemHelper.QUIC_CHAIN_NAME} -p udp --dport 443 -m owner --uid-owner 10401 -j REJECT"))
        assertFalse(onlyQuic.contains("iptables -t filter -A ${RootSystemHelper.QUIC_CHAIN_NAME} -p udp --dport 443 -j REJECT"))
    }

    @Test
    fun `defaultRedirectPortFor avoids mixed port collision including 65535 boundary`() {
        assertEquals(2081, HasuapVpnService.defaultRedirectPortFor(2080))
        assertEquals(65534, HasuapVpnService.defaultRedirectPortFor(65535))
    }
}
