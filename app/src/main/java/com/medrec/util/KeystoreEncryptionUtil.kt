package com.medrec.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Verschlüsselung sensibler Daten über den Android-Keystore.
 *
 * - Schlüssel: AES-256, liegt ausschließlich im hardwaregeschützten
 *   Android-Keystore und verlässt das Gerät nie.
 * - Verfahren: AES/GCM/NoPadding mit zufälligem IV pro Vorgang.
 * - Ausgabe: Base64(IV || Ciphertext)
 *
 * Es wird bewusst eine eigene, kleine Umsetzung statt einer Cloud- oder
 * geräteübergreifenden Lösung verwendet (Produktvorgabe: rein lokal).
 */
object KeystoreEncryptionUtil {

    private const val KEY_ALIAS = "medrec_secret_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH_BYTES = 12
    private const val GCM_TAG_LENGTH_BITS = 128

    /** Erzeugt den Schlüssel beim ersten Verwendung, falls noch nicht vorhanden. */
    @Synchronized
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let {
            return it.secretKey
        }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    /**
     * Verschlüsselt einen Klartext-String.
     * @throws IllegalStateException wenn die Verschlüsselung nicht möglich ist.
     *           In diesem Fall wird ausdrücklich **nicht** im Klartext gespeichert.
     */
    fun encrypt(plain: String): String {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(cipher.iv + ciphertext, Base64.NO_WRAP)
        } catch (e: Exception) {
            throw IllegalStateException("Verschlüsselung nicht möglich: ${e.javaClass.simpleName}", e)
        }
    }

    /**
     * Entschlüsselt einen zuvor mit [encrypt] erzeugten String.
     * @return Klartext oder null, wenn die Entschlüsselung fehlschlägt
     *         (z. B. beschädigte Daten oder geänderter Geräteschlüssel).
     */
    fun decrypt(encoded: String?): String? {
        if (encoded.isNullOrEmpty()) return null
        return try {
            val data = Base64.decode(encoded, Base64.NO_WRAP)
            if (data.size <= IV_LENGTH_BYTES) return null
            val iv = data.copyOfRange(0, IV_LENGTH_BYTES)
            val ciphertext = data.copyOfRange(IV_LENGTH_BYTES, data.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    /** Verschlüsselt nur, wenn ein Wert vorhanden ist (null bleibt null). */
    fun encryptOrNull(value: String?): String? = value?.let { encrypt(it) }

    /** Entschlüsselt nur, wenn ein Wert vorhanden ist (null bleibt null). */
    fun decryptOrNull(value: String?): String? = value?.let { decrypt(it) }
}
