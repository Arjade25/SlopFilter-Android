package io.github.arjade25.slopfilter.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RulesDao {
    @Query("SELECT * FROM blocked_creators ORDER BY addedAt DESC")
    fun blockedCreators(): Flow<List<BlockedCreator>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addCreator(creator: BlockedCreator)

    @Query("DELETE FROM blocked_creators WHERE handle = :handle")
    suspend fun removeCreator(handle: String)

    @Query("SELECT * FROM keywords ORDER BY addedAt DESC")
    fun keywords(): Flow<List<KeywordRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addKeyword(rule: KeywordRule)

    @Query("DELETE FROM keywords WHERE keyword = :keyword")
    suspend fun removeKeyword(keyword: String)
}
