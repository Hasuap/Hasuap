package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {

    data class MockSearchItem(
        val id: String,
        val title: String,
        val description: String,
        val category: String,
        val keywords: List<String> = emptyList()
    )

    private val sampleItems = listOf(
        MockSearchItem(
            id = "dns_remote",
            title = "Удаленный DNS (DoH/DoT)",
            description = "DNS резолвер для прокси-трафика",
            category = "Ядро",
            keywords = listOf("dns", "remote", "doh", "dot", "cloudflare")
        ),
        MockSearchItem(
            id = "tls_fragment",
            title = "Фрагментация TLS (Anti-DPI)",
            description = "Дробление Client Hello для обхода ТСПУ",
            category = "VPN и сеть",
            keywords = listOf("fragment", "фрагментация", "dpi", "тспу", "обход", "трюки")
        ),
        MockSearchItem(
            id = "theme_mode",
            title = "Тема оформления",
            description = "Системная, светлая, тёмная тема",
            category = "Внешний вид",
            keywords = listOf("тема", "theme", "темная", "светлая", "dark", "light")
        ),
        MockSearchItem(
            id = "app_root_vpn_icon",
            title = "Скрытие значка ключа VPN (Root)",
            description = "Скрытие иконки ключа в статус-баре",
            category = "Внешний вид",
            keywords = listOf("значок", "иконка", "ключ", "vpn icon", "root", "статусбар")
        ),
        MockSearchItem(
            id = "core_memory_limit",
            title = "Лимит памяти ядра",
            description = "Принудительный лимит памяти и сборщик мусора Go",
            category = "Ядро",
            keywords = listOf("память", "лимит", "ram", "memory", "gc")
        )
    )

    private fun filterItems(query: String): List<MockSearchItem> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val terms = q.split(" ").filter { it.isNotBlank() }
        return sampleItems.filter { item ->
            terms.all { term ->
                item.title.lowercase().contains(term) ||
                item.description.lowercase().contains(term) ||
                item.category.lowercase().contains(term) ||
                item.keywords.any { it.lowercase().contains(term) }
            }
        }
    }

    @Test
    fun testSearchByKeyword() {
        val resultsDns = filterItems("DNS")
        assertEquals(1, resultsDns.size)
        assertEquals("dns_remote", resultsDns[0].id)

        val resultsTricks = filterItems("трюки")
        assertEquals(1, resultsTricks.size)
        assertEquals("tls_fragment", resultsTricks[0].id)
    }

    @Test
    fun testSearchByCategory() {
        val resultsAppearance = filterItems("Внешний вид")
        assertEquals(2, resultsAppearance.size)
        assertTrue(resultsAppearance.any { it.id == "theme_mode" })
        assertTrue(resultsAppearance.any { it.id == "app_root_vpn_icon" })
    }

    @Test
    fun testSearchMultiWordQuery() {
        val results = filterItems("ядро память")
        assertEquals(1, results.size)
        assertEquals("core_memory_limit", results[0].id)
    }

    @Test
    fun testEmptyQueryReturnsEmpty() {
        val results = filterItems("   ")
        assertTrue(results.isEmpty())
    }
}
