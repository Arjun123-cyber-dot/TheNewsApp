package com.example.thenewsapp.repository

import com.example.thenewsapp.api.RetrofitInstance
import com.example.thenewsapp.db.ArticleDatabase
import com.example.thenewsapp.models.Article

class NewsRepository(
    val db: ArticleDatabase
) {
    suspend fun getHeadlines(countryCode: String, category: String, page: String?) =
        RetrofitInstance.api.getHeadlines(countryCode, category, page)

    suspend fun searchNews(searchQuery: String, page: String?) =
        RetrofitInstance.api.searchForNews(searchQuery, page)

    suspend fun upsert(article: Article) = db.getArticleDao().upsert(article)

    fun getFavouriteNews() = db.getArticleDao().getAllArticles()

    suspend fun deleteArticle(article: Article) = db.getArticleDao().deleteArticle(article)
}
