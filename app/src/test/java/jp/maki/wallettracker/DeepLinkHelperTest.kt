package jp.maki.wallettracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkHelperTest {

    @Test
    fun parseExpenseWithJapaneseMemo() {
        val result = parseWalletDeepLink("maki-wallet://add?amount=-648&memo=はちみつ")
        assertEquals(
            DeepLinkAddRequest(
                type = "expense",
                amount = 648,
                memo = "はちみつ",
                externalId = null
            ),
            result
        )
    }

    @Test
    fun parseIncomeWithEncodedMemoAndId() {
        val result = parseWalletDeepLink(
            "maki-wallet://add?amount=1500&memo=%E3%81%8A%E5%B0%8F%E9%81%A3%E3%81%84&id=muzu-001"
        )
        assertEquals(
            DeepLinkAddRequest(
                type = "income",
                amount = 1500,
                memo = "お小遣い",
                externalId = "muzu-001"
            ),
            result
        )
    }

    @Test
    fun parseWithoutMemoAndBlankId() {
        val result = parseWalletDeepLink("maki-wallet://add?amount=-100&id=%20%20")
        assertEquals(
            DeepLinkAddRequest(
                type = "expense",
                amount = 100,
                memo = "",
                externalId = null
            ),
            result
        )
    }

    @Test
    fun rejectZeroOrInvalidAmount() {
        assertNull(parseWalletDeepLink("maki-wallet://add?amount=0&memo=test"))
        assertNull(parseWalletDeepLink("maki-wallet://add?amount=abc&memo=test"))
        assertNull(parseWalletDeepLink("maki-wallet://add?memo=test"))
    }

    @Test
    fun rejectUnsupportedSchemeOrHost() {
        assertNull(parseWalletDeepLink("https://add?amount=-100"))
        assertNull(parseWalletDeepLink("maki-wallet://other?amount=-100"))
        assertNull(parseWalletDeepLink(null))
        assertNull(parseWalletDeepLink(""))
    }
}
