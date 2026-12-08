package com.demo.merchantdashboard.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.demo.merchantdashboard.data.local.dao.MerchantDao
import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity

@Database(
    entities = [
        OwnerProfileEntity::class,
        PaymentEntity::class,
        DisputeEntity::class,
        CustomerEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class MerchantDatabase : RoomDatabase() {
    abstract fun merchantDao(): MerchantDao

    companion object {
        @Volatile
        private var INSTANCE: MerchantDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `customers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `shortName` TEXT NOT NULL,
                        `upiIdMasked` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): MerchantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MerchantDatabase::class.java,
                    "merchant_demo_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
