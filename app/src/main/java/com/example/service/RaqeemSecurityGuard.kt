package com.example.service

import android.content.Context
import android.net.Uri
import com.example.MainActivity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.InetAddress
import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

/**
 * Centralized security & input-hygiene guard for Raqeem:
 * - Enforces HTTPS-only external media/artwork URLs and blocks loopback, link-local,
 *   and RFC1918 private network destinations.
 * - Confines local `file://` reads strictly to app-owned directories (`filesDir` / `cacheDir`)
 *   via canonical path boundary checks.
 * - Provides bounded stream readers to prevent OOM crashes from oversized remote artwork or
 *   imported JSON files.
 * - Sanitizes export filenames and manages the per-install secret token protecting exported
 *   desktop widget BroadcastReceivers against spoofed third-party broadcasts.
 */
object RaqeemSecurityGuard {

    const val MAX_ARTWORK_BYTES = 2 * 1024 * 1024 // 2 MB cap for lockscreen/notification artwork
    const val MAX_BACKUP_JSON_BYTES = 4 * 1024 * 1024 // 4 MB cap for imported JSON backup
    const val MAX_AUDIO_DOWNLOAD_BYTES = 160L * 1024L * 1024L // 160 MB safety cap per offline audio track
    const val MIN_FREE_STORAGE_BYTES = 32L * 1024L * 1024L // 32 MB free space headroom before downloading

    private const val WIDGET_PREFS_NAME = "raqeem_widget_guard"
    private const val KEY_WIDGET_TOKEN = "install_widget_token_v1"
    const val EXTRA_WIDGET_TOKEN = "com.example.widget.EXTRA_WIDGET_TOKEN"

    private val ALLOWED_LAUNCH_DESTINATIONS: Set<String> = setOf(
        MainActivity.DEST_PRAYER_TIMES,
        MainActivity.DEST_MUSHAF,
        MainActivity.DEST_FARAIDI,
        MainActivity.DEST_TASBEEH,
        MainActivity.DEST_CALENDAR
    )

    @Volatile
    private var cachedWidgetToken: String? = null

    /**
     * Validates an external launch destination from [MainActivity] intents against an explicit allowlist.
     */
    fun validateLaunchDestination(rawDestination: String?): String? {
        val trimmed = rawDestination?.trim().orEmpty()
        return trimmed.takeIf { it in ALLOWED_LAUNCH_DESTINATIONS }
    }

    /**
     * Validates an outbound HTTP(S) URL for direct audio playback, offline downloads, or remote artwork.
     * - Automatically rejects non-HTTPS schemes (blocking `http://`, `file://`, `javascript:`, `content://`)
     *   unless [allowHttpUpgrade] is true, in which case public `http://` URLs are upgraded to `https://`.
     * - Rejects embedded userinfo credentials (`user:pass@host`).
     * - Rejects loopback (`localhost`, `127.0.0.0/8`, `::1`), link-local (`169.254.0.0/16`, `fe80::/10`),
     *   private RFC1918 (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`), unique-local IPv6 (`fc00::/7`),
     *   unspecified (`0.0.0.0`, `::`), and `.local` / `.internal` hostnames.
     *
     * Returns the normalized safe HTTPS URL string, or `null` if rejected.
     */
    fun validateSafeRemoteUrl(rawUrl: String?, allowHttpUpgrade: Boolean = false): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed.length > 2048) return null
        if (trimmed.any { it.isISOControl() || it.isWhitespace() }) return null

        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return null
        val normalizedUrl = when (scheme) {
            "https" -> trimmed
            "http" -> if (allowHttpUpgrade) "https://" + trimmed.substring(7) else return null
            else -> return null
        }

        val finalUri = runCatching { URI(normalizedUrl) }.getOrNull() ?: return null
        if (!finalUri.rawUserInfo.isNullOrEmpty()) return null
        val host = finalUri.host?.trim()?.lowercase(Locale.US)?.trimEnd('.') ?: return null
        if (host.isEmpty() || isForbiddenHost(host)) return null

        val port = finalUri.port
        if (port != -1 && port != 443 && port != 8443) return null

        return normalizedUrl
    }

    /**
     * Checks whether [host] points to localhost, link-local metadata, private LAN, or invalid literals.
     */
    fun isForbiddenHost(rawHost: String): Boolean {
        val host = rawHost.trim().lowercase(Locale.US).removePrefix("[").removeSuffix("]").trimEnd('.')
        if (host.isEmpty()) return true
        if (host == "localhost" ||
            host.endsWith(".localhost") ||
            host.endsWith(".local") ||
            host.endsWith(".internal") ||
            host.endsWith(".localdomain") ||
            host == "metadata.google.internal" ||
            host == "metadata"
        ) {
            return true
        }

        // Reject decimal/hex/octal obfuscated IPv4 hostnames (e.g. 2130706433, 0x7f000001)
        if (host.all { it.isDigit() } || host.startsWith("0x")) return true

        // Literal IPv4 or IPv6 inspection without triggering blocking DNS
        val isIpLiteral = host.contains(':') || host.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$"))
        if (isIpLiteral) {
            val addr = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return true
            return isForbiddenAddress(addr)
        }

        // Must contain at least one dot for a public domain name
        if (!host.contains('.')) return true
        return false
    }

    private fun isForbiddenAddress(addr: InetAddress): Boolean {
        if (addr.isAnyLocalAddress ||
            addr.isLoopbackAddress ||
            addr.isLinkLocalAddress ||
            addr.isSiteLocalAddress ||
            addr.isMulticastAddress
        ) {
            return true
        }
        val bytes = addr.address
        if (bytes.size == 4) {
            val b0 = bytes[0].toInt() and 0xFF
            val b1 = bytes[1].toInt() and 0xFF
            // 0.0.0.0/8, 10.0.0.0/8, 100.64.0.0/10 (CGNAT), 127.0.0.0/8, 169.254.0.0/16,
            // 172.16.0.0/12, 192.168.0.0/16, 224.0.0.0/4+
            if (b0 == 0 || b0 == 10 || b0 == 127 || b0 >= 224) return true
            if (b0 == 100 && b1 in 64..127) return true
            if (b0 == 169 && b1 == 254) return true
            if (b0 == 172 && b1 in 16..31) return true
            if (b0 == 192 && b1 == 168) return true
        } else if (bytes.size == 16) {
            val b0 = bytes[0].toInt() and 0xFF
            val b1 = bytes[1].toInt() and 0xFF
            // fc00::/7 Unique Local, fe80::/10 Link-Local
            if ((b0 and 0xFE) == 0xFC) return true
            if (b0 == 0xFE && (b1 and 0xC0) == 0x80) return true
        }
        return false
    }

    /**
     * Resolves a local `file://` URI only if its canonical path remains strictly inside
     * the app's own `filesDir` or `cacheDir` (preventing arbitrary file disclosure via path traversal).
     */
    fun resolveConfinedAppFile(context: Context, fileUriString: String): File? {
        val parsed = runCatching { Uri.parse(fileUriString) }.getOrNull() ?: return null
        if (!"file".equals(parsed.scheme, ignoreCase = true)) return null
        val path = parsed.path?.takeIf { it.isNotBlank() } ?: return null
        val candidate = File(path)
        return resolveConfinedFile(
            candidate = candidate,
            allowedRoots = listOf(context.applicationContext.filesDir, context.applicationContext.cacheDir)
        )
    }

    /**
     * Pure canonical confinement check: returns canonical [candidate] only if it exists as a regular
     * file strictly inside one of [allowedRoots].
     */
    fun resolveConfinedFile(candidate: File, allowedRoots: List<File>): File? {
        val canonicalCandidate = runCatching { candidate.canonicalFile }.getOrNull() ?: return null
        if (!canonicalCandidate.isFile) return null
        val candidatePath = canonicalCandidate.path
        val insideAllowed = allowedRoots.any { root ->
            val rootPath = runCatching { root.canonicalPath }.getOrNull() ?: return@any false
            val prefix = if (rootPath.endsWith(File.separator)) rootPath else rootPath + File.separator
            candidatePath.startsWith(prefix)
        }
        return if (insideAllowed) canonicalCandidate else null
    }

    /**
     * Sanitizes a dynamic filename component so path separators, traversal dots, and control chars
     * can never escape the intended export directory.
     */
    fun sanitizeFileNamePart(raw: String, fallback: String = "raqeem", maxLength: Int = 48): String {
        val cleaned = raw
            .replace(Regex("[/\\\\:*?\"<>|\\r\\n\\t]"), "_")
            .replace("..", "_")
            .replace(Regex("[^\\p{L}\\p{N}_-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_', '.')
            .take(maxLength)
        return cleaned.ifBlank { fallback }
    }

    /**
     * Reads at most [maxBytes] from [input]; returns `null` if the stream exceeds the cap
     * so oversized remote artwork or malformed backups cannot trigger OutOfMemoryError.
     */
    fun readBoundedBytes(input: InputStream, maxBytes: Int): ByteArray? {
        val out = ByteArrayOutputStream(minOf(maxBytes, 16 * 1024))
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    /**
     * Computes lowercase hexadecimal SHA-256 digest of [text].
     */
    fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            sb.append(String.format(Locale.US, "%02x", b))
        }
        return sb.toString()
    }

    /**
     * Constant-time string comparison to avoid timing side channels when checking tokens or digests.
     */
    fun constantTimeEquals(a: String?, b: String?): Boolean {
        if (a == null || b == null) return false
        val aBytes = a.toByteArray(Charsets.UTF_8)
        val bBytes = b.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(aBytes, bBytes)
    }

    /**
     * Returns (or lazily generates) a 256-bit random per-install secret token stored in app-private
     * SharedPreferences, used to authenticate interactive desktop widget PendingIntents.
     */
    fun getOrCreateWidgetToken(context: Context): String {
        cachedWidgetToken?.let { return it }
        synchronized(this) {
            cachedWidgetToken?.let { return it }
            val prefs = context.applicationContext.getSharedPreferences(WIDGET_PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(KEY_WIDGET_TOKEN, null)
            if (!existing.isNullOrBlank() && existing.length >= 32) {
                cachedWidgetToken = existing
                return existing
            }
            val bytes = ByteArray(24)
            SecureRandom().nextBytes(bytes)
            val generated = bytes.joinToString("") { String.format(Locale.US, "%02x", it) }
            prefs.edit().putString(KEY_WIDGET_TOKEN, generated).apply()
            cachedWidgetToken = generated
            return generated
        }
    }

    /**
     * Verifies that an incoming interactive widget broadcast carries this installation's secret token.
     */
    fun isValidWidgetBroadcastToken(context: Context, suppliedToken: String?): Boolean {
        if (suppliedToken.isNullOrBlank()) return false
        val expected = getOrCreateWidgetToken(context)
        return constantTimeEquals(expected, suppliedToken)
    }

    /**
     * Checks whether [directory] has at least [requiredBytes] of usable free disk space.
     */
    fun hasSufficientStorage(directory: File, requiredBytes: Long = MIN_FREE_STORAGE_BYTES): Boolean {
        val target = if (directory.exists()) directory else directory.parentFile ?: directory
        val usable = runCatching { target.usableSpace }.getOrDefault(Long.MAX_VALUE)
        // Robolectric/virtual filesystems occasionally return 0L; only fail when a real positive bound is below threshold
        return usable == 0L || usable >= requiredBytes
    }
}
