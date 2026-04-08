package com.example.myapplication.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.model.Account
import com.example.myapplication.model.Card
import com.example.myapplication.model.Identity
import com.example.myapplication.model.User

/**
 * DatabaseHelper - SQLite veritabanı yöneticisi
 * Tüm CRUD operasyonlarını yönetir
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "nwex_manager.db"
        private const val DATABASE_VERSION = 2

        // Users tablosu
        private const val TABLE_USERS = "users"
        private const val COL_USER_ID = "id"
        private const val COL_USERNAME = "username"
        private const val COL_PASSWORD_HASH = "password_hash"
        private const val COL_SALT = "salt"

        // Accounts tablosu
        private const val TABLE_ACCOUNTS = "accounts"
        private const val COL_ACCOUNT_ID = "id"
        private const val COL_ACCOUNT_USER_ID = "user_id"
        private const val COL_SITE_NAME = "site_name"
        private const val COL_ACCOUNT_USERNAME = "username"
        private const val COL_ENCRYPTED_PASSWORD = "encrypted_password"

        // Identities tablosu
        private const val TABLE_IDENTITIES = "identities"
        private const val COL_IDENTITY_ID = "id"
        private const val COL_IDENTITY_USER_ID = "user_id"
        private const val COL_FIRST_NAME = "first_name"
        private const val COL_LAST_NAME = "last_name"
        private const val COL_TC_NO = "tc_no"
        private const val COL_BIRTH_DATE = "birth_date"
        private const val COL_SERIAL_NO = "serial_no"

        // Cards tablosu
        private const val TABLE_CARDS = "cards"
        private const val COL_CARD_ID = "id"
        private const val COL_CARD_USER_ID = "user_id"
        private const val COL_CARD_NAME = "card_name"
        private const val COL_ENCRYPTED_CARD_NUMBER = "encrypted_card_number"
        private const val COL_ENCRYPTED_EXPIRY = "encrypted_expiry"
        private const val COL_ENCRYPTED_CVV = "encrypted_cvv"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Users tablosu
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT UNIQUE NOT NULL,
                $COL_PASSWORD_HASH TEXT NOT NULL,
                $COL_SALT TEXT NOT NULL
            )
        """.trimIndent())

        // Accounts tablosu
        db.execSQL("""
            CREATE TABLE $TABLE_ACCOUNTS (
                $COL_ACCOUNT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ACCOUNT_USER_ID INTEGER NOT NULL,
                $COL_SITE_NAME TEXT NOT NULL,
                $COL_ACCOUNT_USERNAME TEXT NOT NULL,
                $COL_ENCRYPTED_PASSWORD TEXT NOT NULL,
                FOREIGN KEY ($COL_ACCOUNT_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent())

        // Identities tablosu
        db.execSQL("""
            CREATE TABLE $TABLE_IDENTITIES (
                $COL_IDENTITY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_IDENTITY_USER_ID INTEGER NOT NULL,
                $COL_FIRST_NAME TEXT NOT NULL,
                $COL_LAST_NAME TEXT NOT NULL,
                $COL_TC_NO TEXT NOT NULL,
                $COL_BIRTH_DATE TEXT NOT NULL,
                $COL_SERIAL_NO TEXT NOT NULL,
                FOREIGN KEY ($COL_IDENTITY_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent())

        // Cards tablosu
        db.execSQL("""
            CREATE TABLE $TABLE_CARDS (
                $COL_CARD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CARD_USER_ID INTEGER NOT NULL,
                $COL_CARD_NAME TEXT NOT NULL,
                $COL_ENCRYPTED_CARD_NUMBER TEXT NOT NULL,
                $COL_ENCRYPTED_EXPIRY TEXT NOT NULL,
                $COL_ENCRYPTED_CVV TEXT NOT NULL,
                FOREIGN KEY ($COL_CARD_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CARDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_IDENTITIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ACCOUNTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ==================== USER OPERATIONS ====================

    /**
     * Yeni kullanıcı kaydet
     * @return Kullanıcı ID veya -1 (hata)
     */
    fun registerUser(username: String, passwordHash: String, salt: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD_HASH, passwordHash)
            put(COL_SALT, salt)
        }
        return try {
            db.insertOrThrow(TABLE_USERS, null, values)
        } catch (e: Exception) {
            -1
        }
    }

    /**
     * Kullanıcı adına göre kullanıcıyı getir
     */
    fun getUserByUsername(username: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COL_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                User(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_USER_ID)),
                    username = it.getString(it.getColumnIndexOrThrow(COL_USERNAME)),
                    passwordHash = it.getString(it.getColumnIndexOrThrow(COL_PASSWORD_HASH)),
                    salt = it.getString(it.getColumnIndexOrThrow(COL_SALT))
                )
            } else null
        }
    }

    /**
     * Kullanıcı adının mevcut olup olmadığını kontrol et
     */
    fun isUsernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        return cursor.use { it.count > 0 }
    }

    /**
     * Kullanıcıyı ve kullanıcıya ait TÜM verileri sil (Hesap Sil özelliği)
     */
    fun deleteUser(userId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            // Kullanıcıya ait tüm verileri sil
            db.delete(TABLE_ACCOUNTS, "$COL_ACCOUNT_USER_ID = ?", arrayOf(userId.toString()))
            db.delete(TABLE_IDENTITIES, "$COL_IDENTITY_USER_ID = ?", arrayOf(userId.toString()))
            db.delete(TABLE_CARDS, "$COL_CARD_USER_ID = ?", arrayOf(userId.toString()))
            
            // Kullanıcı profilini sil
            val deletedRows = db.delete(TABLE_USERS, "$COL_USER_ID = ?", arrayOf(userId.toString()))
            
            db.setTransactionSuccessful()
            true // Herhangi bir hata oluşmadıysa başarılı kabul et (Kullanıcı zaten silinmiş olsa bile)
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    // ==================== ACCOUNT OPERATIONS ====================

    fun addAccount(account: Account): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_ACCOUNT_USER_ID, account.userId)
            put(COL_SITE_NAME, account.siteName)
            put(COL_ACCOUNT_USERNAME, account.username)
            put(COL_ENCRYPTED_PASSWORD, account.encryptedPassword)
        }
        return db.insert(TABLE_ACCOUNTS, null, values)
    }

    fun getAccountsByUser(userId: Long): List<Account> {
        val accounts = mutableListOf<Account>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ACCOUNTS,
            null,
            "$COL_ACCOUNT_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$COL_SITE_NAME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                accounts.add(
                    Account(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_ACCOUNT_ID)),
                        userId = it.getLong(it.getColumnIndexOrThrow(COL_ACCOUNT_USER_ID)),
                        siteName = it.getString(it.getColumnIndexOrThrow(COL_SITE_NAME)),
                        username = it.getString(it.getColumnIndexOrThrow(COL_ACCOUNT_USERNAME)),
                        encryptedPassword = it.getString(it.getColumnIndexOrThrow(COL_ENCRYPTED_PASSWORD))
                    )
                )
            }
        }
        return accounts
    }

    fun deleteAccount(accountId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_ACCOUNTS, "$COL_ACCOUNT_ID = ?", arrayOf(accountId.toString()))
    }

    // ==================== IDENTITY OPERATIONS ====================

    fun addIdentity(identity: Identity): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_IDENTITY_USER_ID, identity.userId)
            put(COL_FIRST_NAME, identity.firstName)
            put(COL_LAST_NAME, identity.lastName)
            put(COL_TC_NO, identity.tcNo)
            put(COL_BIRTH_DATE, identity.birthDate)
            put(COL_SERIAL_NO, identity.serialNo)
        }
        return db.insert(TABLE_IDENTITIES, null, values)
    }

    fun getIdentitiesByUser(userId: Long): List<Identity> {
        val identities = mutableListOf<Identity>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_IDENTITIES,
            null,
            "$COL_IDENTITY_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$COL_FIRST_NAME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                identities.add(
                    Identity(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_IDENTITY_ID)),
                        userId = it.getLong(it.getColumnIndexOrThrow(COL_IDENTITY_USER_ID)),
                        firstName = it.getString(it.getColumnIndexOrThrow(COL_FIRST_NAME)),
                        lastName = it.getString(it.getColumnIndexOrThrow(COL_LAST_NAME)),
                        tcNo = it.getString(it.getColumnIndexOrThrow(COL_TC_NO)),
                        birthDate = it.getString(it.getColumnIndexOrThrow(COL_BIRTH_DATE)),
                        serialNo = it.getString(it.getColumnIndexOrThrow(COL_SERIAL_NO))
                    )
                )
            }
        }
        return identities
    }

    fun deleteIdentity(identityId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_IDENTITIES, "$COL_IDENTITY_ID = ?", arrayOf(identityId.toString()))
    }

    // ==================== CARD OPERATIONS ====================

    fun addCard(card: Card): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_CARD_USER_ID, card.userId)
            put(COL_CARD_NAME, card.cardName)
            put(COL_ENCRYPTED_CARD_NUMBER, card.encryptedCardNumber)
            put(COL_ENCRYPTED_EXPIRY, card.encryptedExpiry)
            put(COL_ENCRYPTED_CVV, card.encryptedCvv)
        }
        return db.insert(TABLE_CARDS, null, values)
    }

    fun getCardsByUser(userId: Long): List<Card> {
        val cards = mutableListOf<Card>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CARDS,
            null,
            "$COL_CARD_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$COL_CARD_NAME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                cards.add(
                    Card(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_CARD_ID)),
                        userId = it.getLong(it.getColumnIndexOrThrow(COL_CARD_USER_ID)),
                        cardName = it.getString(it.getColumnIndexOrThrow(COL_CARD_NAME)),
                        encryptedCardNumber = it.getString(it.getColumnIndexOrThrow(COL_ENCRYPTED_CARD_NUMBER)),
                        encryptedExpiry = it.getString(it.getColumnIndexOrThrow(COL_ENCRYPTED_EXPIRY)),
                        encryptedCvv = it.getString(it.getColumnIndexOrThrow(COL_ENCRYPTED_CVV))
                    )
                )
            }
        }
        return cards
    }

    fun deleteCard(cardId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_CARDS, "$COL_CARD_ID = ?", arrayOf(cardId.toString()))
    }
}
