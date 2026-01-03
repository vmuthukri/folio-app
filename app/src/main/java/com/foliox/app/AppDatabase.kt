package com.foliox.app

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.foliox.app.data.local.Converters
import com.foliox.app.data.local.FamilyDao
import com.foliox.app.data.local.FamilyMemberEntity

@Database(entities = [FamilyMemberEntity::class], version = 1)
@TypeConverters(Converters::class) // <--- ADD THIS LINE HERE
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
}