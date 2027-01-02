package foodies.domain.household

import java.security.MessageDigest
import java.security.SecureRandom

private const val SECRET_BYTES = 16
private const val BITS_PER_LETTER = 5
private const val BITS_PER_BYTE = 8
private const val LETTERS = 28
private const val GROUP = 4
private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
private val lookalikes = mapOf('O' to '0', 'I' to '1', 'L' to '1')

class FamilyCode private constructor(secret: ByteArray) {
    private val bytes = secret.copyOf()

    val secret: ByteArray get() = bytes.copyOf()

    val text: String get() = encode(bytes + checksum(bytes)).chunked(GROUP).joinToString("-")

    override fun equals(other: Any?) = other is FamilyCode && MessageDigest.isEqual(bytes, other.bytes)

    override fun hashCode() = bytes.contentHashCode()

    override fun toString() = "FamilyCode"

    companion object {
        fun random(random: SecureRandom = SecureRandom()) =
            FamilyCode(ByteArray(SECRET_BYTES).also(random::nextBytes))

        fun parse(text: String): FamilyCode? {
            val letters = text.uppercase().map { lookalikes[it] ?: it }.filter(Char::isLetterOrDigit)
            if (letters.size != LETTERS || letters.any { it !in ALPHABET }) return null
            val decoded = decode(letters)
            val secret = decoded.copyOf(SECRET_BYTES)
            return if (decoded[SECRET_BYTES] == checksum(secret)) FamilyCode(secret) else null
        }
    }
}

private fun checksum(secret: ByteArray): Byte = MessageDigest.getInstance("SHA-256").digest(secret).first()

private fun encode(bytes: ByteArray): String {
    val bits = bytes.joinToString("") { it.toUByte().toString(radix = 2).padStart(BITS_PER_BYTE, '0') }
    return bits.padEnd(LETTERS * BITS_PER_LETTER, '0').chunked(BITS_PER_LETTER)
        .joinToString("") { ALPHABET[it.toInt(radix = 2)].toString() }
}

private fun decode(letters: List<Char>): ByteArray {
    val bits = letters.joinToString("") {
        ALPHABET.indexOf(it).toString(radix = 2).padStart(BITS_PER_LETTER, '0')
    }
    return ByteArray(SECRET_BYTES + 1) { index ->
        bits.substring(index * BITS_PER_BYTE, (index + 1) * BITS_PER_BYTE).toUByte(radix = 2).toByte()
    }
}
