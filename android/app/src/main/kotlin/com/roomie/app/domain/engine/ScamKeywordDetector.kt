package com.roomie.app.domain.engine

/**
 * Lightweight client-side rental scam keyword detector for in-app chat safety banners.
 */
object ScamKeywordDetector {

  private val riskPatterns = listOf(
    Regex("\\btoken\\b", RegexOption.IGNORE_CASE),
    Regex("\\badvance\\s*(money|rent|deposit|amount)?\\b", RegexOption.IGNORE_CASE),
    Regex("\\bbooking\\s*(amount|fee|charge)\\b", RegexOption.IGNORE_CASE),
    Regex("\\bvisiting\\s*(fee|charge|pass)\\b", RegexOption.IGNORE_CASE),
    Regex("\\b(upi|gpay|google\\s*pay|phonepe|paytm)\\b", RegexOption.IGNORE_CASE),
    Regex("\\b(transfer|send|pay)\\s+(money|deposit|advance|now|first)\\b", RegexOption.IGNORE_CASE),
    Regex("\\bgate\\s*pass\\s*(fee|charge)\\b", RegexOption.IGNORE_CASE),
  )

  fun containsScamTrigger(message: String): Boolean {
    if (message.isBlank()) return false
    return riskPatterns.any { it.containsMatchIn(message) }
  }

  fun matchedKeywords(messages: List<String>): List<String> {
    val found = mutableSetOf<String>()
    messages.forEach { text ->
      riskPatterns.forEach { pattern ->
        pattern.findAll(text).forEach { match -> found += match.value.trim() }
      }
    }
    return found.toList()
  }
}
