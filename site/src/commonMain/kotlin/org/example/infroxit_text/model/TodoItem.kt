package org.example.infroxit_test.model

import kotlinx.serialization.Serializable

@Serializable
data class TodoItem(
    val id: String,
    val text: String
)
