package com.example.thenewsapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable

@Entity(tableName = "articles")
data class Article(
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null,
    @SerializedName("creator")
    val author: List<String>?,
    val content: String?,
    val description: String?,
    @SerializedName("pubDate")
    val publishedAt: String?,
    @SerializedName("source_id")
    val source: String?,
    val title: String?,
    @SerializedName("link")
    val url: String?,
    @SerializedName("image_url")
    val urlToImage: String?
) : Serializable
