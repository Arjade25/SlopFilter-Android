package io.github.arjade25.slopfilter.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_creators")
data class BlockedCreator(
    @PrimaryKey val handle: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "keywords")
data class KeywordRule(
    @PrimaryKey val keyword: String,
    val addedAt: Long = System.currentTimeMillis(),
)
