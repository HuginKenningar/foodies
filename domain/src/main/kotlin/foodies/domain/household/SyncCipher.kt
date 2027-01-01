package foodies.domain.household

import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal const val SESSION_ID_BYTES = 16
private const val KEY_LABEL = "foodies-sync-1"
private const val MAC_ALGORITHM = "HmacSHA256"
private const val TAG_BITS = 128
private const val NONCE_BYTES = 12

internal class SyncCipher(code: FamilyCode, ownId: ByteArray, otherId: ByteArray) {
    private val sendKey = sessionKey(code, ownId, otherId)
    private val receiveKey = sessionKey(code, otherId, ownId)
    private var sent = 0
    private var received = 0

    fun seal(message: ByteArray): ByteArray = cipher(Cipher.ENCRYPT_MODE, sendKey, sent++).doFinal(message)

    fun open(message: ByteArray): ByteArray? = try {
        cipher(Cipher.DECRYPT_MODE, receiveKey, received++).doFinal(message)
    } catch (_: GeneralSecurityException) {
        null
    }

    private fun cipher(mode: Int, key: SecretKeySpec, counter: Int): Cipher {
        val nonce = ByteBuffer.allocate(NONCE_BYTES).putInt(counter).array()
        return Cipher.getInstance("AES/GCM/NoPadding").apply { init(mode, key, GCMParameterSpec(TAG_BITS, nonce)) }
    }
}

private fun sessionKey(code: FamilyCode, senderId: ByteArray, receiverId: ByteArray): SecretKeySpec {
    val mac = Mac.getInstance(MAC_ALGORITHM).apply { init(SecretKeySpec(code.secret, MAC_ALGORITHM)) }
    return SecretKeySpec(mac.doFinal(KEY_LABEL.encodeToByteArray() + senderId + receiverId), "AES")
}
