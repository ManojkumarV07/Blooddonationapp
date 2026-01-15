package com.blood.blood.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [User::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "blood_donation_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    val cursor = database.query("PRAGMA table_info(users)")
                    var columnExists = false
                    while (cursor.moveToNext()) {
                        if (cursor.getString(1) == "phoneNumber") {
                            columnExists = true
                            break
                        }
                    }
                    cursor.close()

                    if (!columnExists) {
                        database.execSQL("ALTER TABLE users ADD COLUMN phoneNumber TEXT NOT NULL DEFAULT ''")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Migration 1_2 failed: ${e.message}")
                }
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    val cursor = database.query("PRAGMA table_info(users)")
                    var idColumnExists = false
                    while (cursor.moveToNext()) {
                        if (cursor.getString(1) == "id") {
                            idColumnExists = true
                            break
                        }
                    }
                    cursor.close()

                    if (!idColumnExists) {
                        database.execSQL("""
                            CREATE TABLE IF NOT EXISTS users_new (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                email TEXT NOT NULL,
                                name TEXT NOT NULL,
                                password TEXT NOT NULL,
                                isAdmin INTEGER NOT NULL DEFAULT 0,
                                bloodType TEXT NOT NULL DEFAULT '',
                                phoneNumber TEXT NOT NULL DEFAULT '',
                                createdAt INTEGER NOT NULL,
                                lastModified INTEGER NOT NULL
                            )
                        """.trimIndent())
                        
                        database.execSQL("""
                            INSERT INTO users_new (email, name, password, isAdmin, bloodType, phoneNumber, createdAt, lastModified)
                            SELECT email, name, password, isAdmin, bloodType, phoneNumber, createdAt, lastModified
                            FROM users
                        """.trimIndent())
                        
                        database.execSQL("DROP TABLE IF EXISTS users")
                        
                        database.execSQL("ALTER TABLE users_new RENAME TO users")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Migration 2_3 failed: ${e.message}")
                }
            }
        }
    }
} 