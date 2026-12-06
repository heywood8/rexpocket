package me.leaver.rexpocket.net

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import me.leaver.rexpocket.core.TailnetPath

/** What the user filled in for the built-in Tailscale node. */
data class TailscaleConfig(val authKey: String, val hostname: String)

/** What the node reports about itself: Tailscale's own state machine. */
data class TailscaleStatus(
    val backendState: String = "",
    val text: String = "",
    val authUrl: String = "",
    val networkName: String = "",
)

class TailscaleException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Tag shared by the tailnet diagnostics. */
const val LOG_TAG = "RexPocketTS"

/**
 * Fork: the built-in Tailscale node (tsnet through the `tailnet` Go module, behind an
 * unauthenticated SOCKS5 proxy on loopback) is removed. Tailnet hosts are reached through the
 * phone's own Tailscale app, TailscaleMode.External. This stub keeps the upstream API so the rest
 * of the app compiles unchanged and upstream merges stay small: the node never runs, [proxyPort]
 * is always 0, and connections go over the system network.
 */
class TailscaleBox(@Suppress("UNUSED_PARAMETER") context: Context) {
    @Volatile var bypassVpn: Boolean = true

    private val _status = MutableStateFlow(TailscaleStatus())
    val status: StateFlow<TailscaleStatus> = _status

    val proxyPort: Int get() = 0

    fun start(config: TailscaleConfig): Int =
        throw TailscaleException("the built-in Tailscale node is not part of this build; use the Tailscale app")

    fun knows(host: String): Boolean = false

    suspend fun awaitPeer(host: String, timeoutMs: Long): Boolean = false

    fun probePath(host: String, pings: Int = 0): TailnetPath =
        TailnetPath.Unreachable("the built-in Tailscale node is not part of this build")

    fun resetNetwork(reason: String) = Unit

    fun leave() = Unit

    fun returned() = Unit

    fun stop() = Unit

    fun stopAsync() = Unit
}

/** Tailscale only accepts lowercase letters, digits and dashes in a node name. */
fun sanitizeHostname(raw: String): String = raw.lowercase()
    .map { if (it in 'a'..'z' || it in '0'..'9') it else '-' }
    .joinToString("")
    .trim('-')
    .take(63)

/** Node name Tailscale registers when the settings leave the hostname empty. */
fun defaultHostname(): String = sanitizeHostname(
    listOf(Build.MANUFACTURER, Build.MODEL).filter { it.isNotBlank() }.joinToString("-"),
).ifBlank { "rexpocket" }
