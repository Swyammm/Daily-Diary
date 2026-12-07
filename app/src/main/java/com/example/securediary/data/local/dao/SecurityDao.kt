package com.example.securediary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.securediary.data.local.entities.SecurityMetadataEntity

@Dao
interface SecurityDao {

    @Query("SELECT * FROM security_metadata WHERE `key` = :key LIMIT 1")
    suspend fun getMetadata(key: String): SecurityMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMetadata(entity: SecurityMetadataEntity)

    @Query("DELETE FROM security_metadata WHERE `key` = :key")
    suspend fun deleteMetadata(key: String)
}
