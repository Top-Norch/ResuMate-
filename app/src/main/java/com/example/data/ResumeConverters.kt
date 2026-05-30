package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class ResumeConverters {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    
    private val adapter = moshi.adapter(ResumeProfile::class.java)

    @TypeConverter
    fun fromProfile(profile: ResumeProfile): String {
        return adapter.toJson(profile)
    }

    @TypeConverter
    fun toProfile(json: String): ResumeProfile {
        return adapter.fromJson(json) ?: ResumeProfile()
    }
}
