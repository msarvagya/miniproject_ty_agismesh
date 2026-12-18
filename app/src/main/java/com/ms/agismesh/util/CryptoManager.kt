package com.ms.agismesh.util

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@Suppress("unused")
object CryptoManager {
    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val KEY_SIZE = 256

    fun generateNewKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(ALGORITHM)
        keyGenerator.init(KEY_SIZE, SecureRandom())
        return keyGenerator.generateKey()
    }

    fun keyToBase64(key: SecretKey): String {
        return Base64.encodeToString(key.encoded, Base64.NO_WRAP)
    }

    fun base64ToKey(base64: String): SecretKey {
        val decodedKey = Base64.decode(base64, Base64.NO_WRAP)
        return SecretKeySpec(decodedKey, 0, decodedKey.size, ALGORITHM)
    }

    fun encrypt(plainText: ByteArray, secretKey: SecretKey): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = ByteArray(GCM_IV_LENGTH)
        SecureRandom().nextBytes(iv)
        val parameterSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec)
        
        val cipherText = cipher.doFinal(plainText)
        
        val cipherTextWithIv = ByteArray(GCM_IV_LENGTH + cipherText.size)
        System.arraycopy(iv, 0, cipherTextWithIv, 0, GCM_IV_LENGTH)
        System.arraycopy(cipherText, 0, cipherTextWithIv, GCM_IV_LENGTH, cipherText.size)
        
        return cipherTextWithIv
    }

    fun decrypt(cipherTextWithIv: ByteArray, secretKey: SecretKey): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        
        val iv = ByteArray(GCM_IV_LENGTH)
        System.arraycopy(cipherTextWithIv, 0, iv, 0, GCM_IV_LENGTH)
        
        val cipherText = ByteArray(cipherTextWithIv.size - GCM_IV_LENGTH)
        System.arraycopy(cipherTextWithIv, GCM_IV_LENGTH, cipherText, 0, cipherText.size)
        
        val parameterSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec)
        
        return cipher.doFinal(cipherText)
    }
}