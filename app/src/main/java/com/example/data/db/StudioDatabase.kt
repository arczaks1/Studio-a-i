package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.StudioDao
import com.example.data.model.BookingRequest
import com.example.data.model.ClientProject
import com.example.data.model.PaymentInvoice
import com.example.data.model.PortfolioItem
import com.example.data.model.ProjectMilestone
import com.example.data.model.ProjectUpdate

@Database(
    entities = [
        ClientProject::class,
        ProjectMilestone::class,
        ProjectUpdate::class,
        BookingRequest::class,
        PaymentInvoice::class,
        PortfolioItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {

    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getDatabase(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "studio_ai_ng.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
