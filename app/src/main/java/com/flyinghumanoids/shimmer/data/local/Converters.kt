package com.flyinghumanoids.shimmer.data.local

import androidx.room.TypeConverter
import com.flyinghumanoids.shimmer.data.local.entity.ItemStatus

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString("")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("")

    @TypeConverter
    fun fromItemStatus(value: ItemStatus): String = value.name

    @TypeConverter
    fun toItemStatus(value: String): ItemStatus = ItemStatus.valueOf(value)
}
