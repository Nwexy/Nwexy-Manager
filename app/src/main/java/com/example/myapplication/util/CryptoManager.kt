package com.example.myapplication.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

/**
 * CryptoManager - AES-256-GCM şifreleme yöneticisi
 * Android Keystore ile güvenli anahtar depolama
 */
object CryptoManager {

    private const val KEY_ALIAS = "nwex_manager_master_key"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128
    private const val GCM_IV_LENGTH = 12
    private const val PBKDF2_ITERATIONS = 65536
    private const val PBKDF2_KEY_LENGTH = 256

    /**
     * Android Keystore'dan AES-256 anahtarını alır veya oluşturur
     */
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        // Mevcut anahtarı kontrol et
        keyStore.getEntry(KEY_ALIAS, null)?.let { entry ->
            return (entry as KeyStore.SecretKeyEntry).secretKey
        }

        // Yeni anahtar oluştur
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return keyGenerator.generateKey()
    }

    /**
     * AES-256-GCM ile şifrele
     * @param plainText Şifrelenecek metin
     * @return Base64 kodlanmış (IV + şifreli veri)
     */
    fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())

        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        // IV + encrypted data birleştir
        val combined = ByteArray(iv.size + encryptedBytes.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    /**
     * AES-256-GCM ile çöz
     * @param cipherText Base64 kodlanmış şifreli metin
     * @return Çözülmüş metin
     */
    fun decrypt(cipherText: String): String {
        val combined = Base64.decode(cipherText, Base64.NO_WRAP)

        val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
        val encryptedBytes = combined.copyOfRange(GCM_IV_LENGTH, combined.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), spec)

        return String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
    }

    /**
     * PBKDF2 ile şifre hash'le (kullanıcı master şifresi için)
     * @param password Kullanıcı şifresi
     * @param salt Tuz değeri
     * @return Base64 kodlanmış hash
     */
    fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            PBKDF2_ITERATIONS,
            PBKDF2_KEY_LENGTH
        )
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    /**
     * Rastgele salt oluştur
     * @return 32 byte salt
     */
    fun generateSalt(): ByteArray {
        val salt = ByteArray(32)
        SecureRandom().nextBytes(salt)
        return salt
    }

    /**
     * Salt'ı Base64 string'e çevir (veritabanına kayıt için)
     */
    fun saltToString(salt: ByteArray): String {
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    /**
     * Base64 string'i salt byte array'e çevir
     */
    fun stringToSalt(saltString: String): ByteArray {
        return Base64.decode(saltString, Base64.NO_WRAP)
    }

    /**
     * Şifre doğrulama - girilen şifreyi hash'le ve kayıtlı hash ile karşılaştır
     */
    fun verifyPassword(password: String, storedHash: String, salt: ByteArray): Boolean {
        val computedHash = hashPassword(password, salt)
        return computedHash == storedHash
    }
}
