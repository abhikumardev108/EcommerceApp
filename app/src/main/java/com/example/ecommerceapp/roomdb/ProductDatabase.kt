package com.example.ecommerceapp.roomdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(entities = [Product::class], version = 6)
abstract class ProductDatabase : RoomDatabase() {

    abstract val productDao: ProductDao


    companion object {


        @Volatile
        private var INSTANCE: ProductDatabase? = null   // database is empty at the start...


        fun getInstance(context: Context?): ProductDatabase {

            // synchronized -->  this ensures that,only one thread can execute the block at the code that is inside the synchronized, at the point of time.
            synchronized(this) {

                var instance = INSTANCE
                if (instance == null) {

                    // creating the db object
                    instance = Room.databaseBuilder(
                        context = context!!.applicationContext,
                        klass = ProductDatabase::class.java,
                        name = "product_db"
                    ).addMigrations(MIGRATION_4_6)
                        .allowMainThreadQueries().build()
                }
                INSTANCE = instance
                return instance
            }
        }
    }
}



val MIGRATION_4_6 = object : Migration(4, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
//        db.execSQL("ALTER TABLE product_table DROP COLUMN productPrice")
        db.execSQL("ALTER TABLE product_table ADD COLUMN productPriceKg INTEGER")
        db.execSQL("ALTER TABLE product_table ADD COLUMN productPriceLtr INTEGER")
    }
}
