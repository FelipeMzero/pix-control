package com.pixcontrol.app.domain.parser

import com.pixcontrol.app.data.local.entity.PixType
import java.security.MessageDigest
import java.text.Normalizer

data class ParsedPixNotification(
    val type: PixType,
    val amountCents: Long,
    val counterpartyName: String?,
    val dedupHash: String
)

/**
 * Parser puro para notificações de envio e recebimento de Pix de bancos brasileiros.
 * Ignora compras no cartão, faturas, propagandas e avisos não transacionais.
 */
object PixNotificationParser {

    private val amountRegex = Regex("""R\$\s*([0-9]{1,3}(?:\.[0-9]{3})*,[0-9]{2}|[0-9]+,[0-9]{2}|[0-9]+\.[0-9]{2})""")

    private val receivedKeywords = listOf(
        "recebeu um pix",
        "pix recebido",
        "voce recebeu",
        "transferencia recebida",
        "pix no valor de",
        "credito pix"
    )

    private val sentKeywords = listOf(
        "enviou um pix",
        "pix enviado",
        "transferencia pix realizada",
        "transferencia realizada",
        "pagamento pix",
        "pix realizado",
        "voce transferiu",
        "voce enviou"
    )

    private val ignoredKeywords = listOf(
        "compra aprovada",
        "compra no credito",
        "compra no debito",
        "cartao de credito",
        "fatura",
        "agendamento",
        "agendado",
        "chave pix",
        "limite",
        "oferta",
        "cashback",
        "boleto"
    )

    private val counterpartyFromRegex = Regex(
        """(?i)\b(?:de|por)\s+([A-Za-zÀ-ÖØ-öø-ÿ0-9 .'-]{2,50}?)(?=\s+(?:no valor|via|em|às|as)\b|[.!?,]|$)"""
    )

    private val counterpartyToRegex = Regex(
        """(?i)\bpara\s+([A-Za-zÀ-ÖØ-öø-ÿ0-9 .'-]{2,50}?)(?=\s+(?:no valor|via|em|às|as)\b|[.!?,]|$)"""
    )

    fun parse(
        bankPackage: String,
        title: String,
        text: String,
        timestampMillis: Long
    ): ParsedPixNotification? {
        val fullRaw = "$title $text".trim()
        if (fullRaw.isBlank()) return null

        val normalized = normalize(fullRaw)

        // Precisa mencionar Pix explicitamente
        if (!normalized.contains("pix")) return null

        // Ignorar notificações que não são transferência Pix concluída
        if (ignoredKeywords.any { normalized.contains(it) }) return null

        val type = when {
            receivedKeywords.any { normalized.contains(it) } -> PixType.RECEIVED
            sentKeywords.any { normalized.contains(it) } -> PixType.SENT
            else -> return null
        }

        val amountCents = extractAmountCents(fullRaw) ?: return null
        if (amountCents <= 0L) return null

        val counterparty = extractCounterparty(fullRaw, type)
        val dedupHash = buildDedupHash(bankPackage, type, amountCents, normalized, timestampMillis)

        return ParsedPixNotification(
            type = type,
            amountCents = amountCents,
            counterpartyName = counterparty,
            dedupHash = dedupHash
        )
    }

    internal fun extractAmountCents(raw: String): Long? {
        val match = amountRegex.find(raw) ?: return null
        val numberStr = match.groupValues[1]
        return if (numberStr.contains(",")) {
            val clean = numberStr.replace(".", "").replace(",", "")
            clean.toLongOrNull()
        } else {
            val clean = numberStr.replace(".", "")
            clean.toLongOrNull()
        }
    }

    private fun extractCounterparty(raw: String, type: PixType): String? {
        val regex = if (type == PixType.RECEIVED) counterpartyFromRegex else counterpartyToRegex
        val amountMatch = amountRegex.find(raw)
        val searchArea = if (amountMatch != null && amountMatch.range.last + 1 < raw.length) {
            raw.substring(amountMatch.range.last + 1)
        } else {
            raw
        }
        val match = regex.find(searchArea) ?: regex.find(raw) ?: return null
        val candidate = match.groupValues[1].trim().trimEnd('.', ',', '-', ' ')
        return candidate.takeIf {
            it.length >= 2 && !it.startsWith("R$", ignoreCase = true)
        }
    }

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
    }

    /**
     * Gera hash com janela de 1 minuto para evitar duplicação caso o app do banco
     * atualize ou reenvie a mesma notificação em sequência.
     */
    private fun buildDedupHash(
        bankPackage: String,
        type: PixType,
        amountCents: Long,
        normalizedText: String,
        timestampMillis: Long
    ): String {
        val minuteBucket = timestampMillis / 60_000L
        val payload = "$bankPackage|${type.name}|$amountCents|$minuteBucket|$normalizedText"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
