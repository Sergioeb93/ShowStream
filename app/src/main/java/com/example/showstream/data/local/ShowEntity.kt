package com.example.showstream.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.intellij.lang.annotations.Language

@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String?,
    val imageLargeUrl: String?,
    val genres: String?,
    val status: String?,
    val language: String?,
    val premiered: String?,
    val rating: Double?,
    val network: String?,
    val officialSite: String?,
    val summary: String?,

)