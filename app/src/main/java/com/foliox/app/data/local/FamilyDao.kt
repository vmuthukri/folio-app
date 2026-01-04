package com.foliox.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {
    // Get all members as a live stream
    @Query("SELECT * FROM family_members")
    fun getAllMembers(): Flow<List<FamilyMemberEntity>>

    // Get a specific member (Used when you need to fetch before updating)
    @Query("SELECT * FROM family_members WHERE id = :id")
    suspend fun getMemberById(id: String): FamilyMemberEntity?

    // Standard Insert/Update
    // If the ID exists, it replaces the row (updating the data)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity)

    @Delete
    suspend fun deleteMember(member: FamilyMemberEntity)

    // Note: 'updateTokens' was removed.
    // Logic: Fetch the member -> modify 'otherData' map in Kotlin -> call insertMember() again.
}