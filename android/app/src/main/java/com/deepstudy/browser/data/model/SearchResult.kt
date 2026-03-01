package com.deepstudy.browser.data.model

data class SearchResult(
    val title: String,
    val url: String,
    val description: String? = null,
    val favicon: String? = null
)
