package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tribes")
data class Tribe(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val regionAr: String,
    val regionEn: String,
    val lifestyleAr: String,
    val lifestyleEn: String,
    val historyAr: String,
    val historyEn: String,
    val locationsAr: String,
    val locationsEn: String,
    val traditionsAr: String,
    val traditionsEn: String,
    val languagesAr: String,
    val languagesEn: String,
    val isBookmarked: Boolean = false,
    val userNotes: String = ""
)
