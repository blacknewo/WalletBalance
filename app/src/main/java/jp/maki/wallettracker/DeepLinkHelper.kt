package jp.maki.wallettracker

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * 外部アプリからの追加リクエスト（maki-wallet://add?...）を表すデータクラス。
 */
data class DeepLinkAddRequest(
    val type: String, // "income" or "expense"
    val amount: Int,  // 正の整数
    val memo: String,
    val externalId: String?
) {
    fun toTransaction(): Transaction = Transaction(
        type = type,
        amount = amount,
        memo = memo,
        externalId = externalId
    )
}

/**
 * `maki-wallet://add?amount=-648&memo=はちみつ&id=...` 形式の URI を解析する。
 * 不正なスキーム・ホスト・金額（0 や数値以外）の場合は null を返す。
 */
fun parseWalletDeepLink(uriString: String?): DeepLinkAddRequest? {
    if (uriString.isNullOrBlank()) return null

    val uri = try {
        URI(uriString.trim())
    } catch (_: Exception) {
        return null
    }

    if (!"maki-wallet".equals(uri.scheme, ignoreCase = true)) return null
    if (!"add".equals(uri.host, ignoreCase = true)) return null

    val params = parseQueryParameters(uri.rawQuery)
    val rawAmount = params["amount"]?.toIntOrNull() ?: return null
    if (rawAmount == 0 || rawAmount == Int.MIN_VALUE) return null

    val type = if (rawAmount > 0) "income" else "expense"
    val absAmount = if (rawAmount > 0) rawAmount else -rawAmount
    val memo = params["memo"] ?: ""
    val externalId = params["id"]?.takeIf { it.isNotBlank() }

    return DeepLinkAddRequest(
        type = type,
        amount = absAmount,
        memo = memo,
        externalId = externalId
    )
}

private fun parseQueryParameters(rawQuery: String?): Map<String, String> {
    if (rawQuery.isNullOrEmpty()) return emptyMap()
    val result = LinkedHashMap<String, String>()
    for (pair in rawQuery.split('&')) {
        if (pair.isEmpty()) continue
        val idx = pair.indexOf('=')
        val rawKey = if (idx >= 0) pair.substring(0, idx) else pair
        val rawValue = if (idx >= 0) pair.substring(idx + 1) else ""
        val key = decodeQueryComponent(rawKey)
        val value = decodeQueryComponent(rawValue)
        result[key] = value
    }
    return result
}

private fun decodeQueryComponent(value: String): String {
    return try {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    } catch (_: Exception) {
        value
    }
}
