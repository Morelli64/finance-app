package com.financeapp.data.local.converter

import androidx.room.TypeConverter
import com.financeapp.common.model.Money
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json

class TypeConverters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun moneyToCents(money: Money?): Long? = money?.cents

    @TypeConverter
    fun centsToMoney(cents: Long?): Money? = cents?.let { Money.fromCents(it) }

    @TypeConverter
    fun localDateToString(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun stringToLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun localDateTimeToString(dateTime: LocalDateTime?): String? = dateTime?.toString()

    @TypeConverter
    fun stringToLocalDateTime(value: String?): LocalDateTime? = value?.let { LocalDateTime.parse(it) }

    @TypeConverter
    fun timeZoneToString(timeZone: TimeZone?): String? = timeZone?.id

    @TypeConverter
    fun stringToTimeZone(value: String?): TimeZone? = value?.let { TimeZone.of(it) }

    @TypeConverter
    fun listToString(list: List<String>?): String? = list?.joinToString(",")

    @TypeConverter
    fun stringToList(value: String?): List<String> = value?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    @TypeConverter
    fun setToString(set: Set<String>?): String? = set?.joinToString(",")

    @TypeConverter
    fun stringToSet(value: String?): Set<String> = value?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
}