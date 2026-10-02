package com.flyinghumanoids.shimmer.data.local

import androidx.room.TypeConverter
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus

// ASCII unit separator: can't appear in typed tags or file paths, unlike a comma.
private const val LIST_DELIMITER = "\u001F"

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(LIST_DELIMITER)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(LIST_DELIMITER)

    @TypeConverter
    fun fromItemStatus(value: ItemStatus): String = value.name

    @TypeConverter
    fun toItemStatus(value: String): ItemStatus = ItemStatus.valueOf(value)
}
