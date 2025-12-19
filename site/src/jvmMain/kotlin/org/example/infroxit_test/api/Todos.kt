package org.example.infroxit_test.api

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.varabyte.kobweb.api.Api
import com.varabyte.kobweb.api.ApiContext
import com.varabyte.kobweb.api.http.setBodyText
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.infroxit_test.model.TodoItem
import java.util.UUID

// ১. ডাটাবেস কানেকশন (লোকালহোস্ট)
val client = MongoClient.create("mongodb://localhost:27017") 
val database = client.getDatabase("infroxit_todo_db")
val collection = database.getCollection<TodoItem>("todos")

// ২. সব টু-ডু লিস্ট দেখার API
@Api(routeOverride = "todos")
suspend fun getTodos(ctx: ApiContext) {
    try {
        val todos = collection.find().toList()
        ctx.res.setBodyText(Json.encodeToString(todos))
    } catch (e: Exception) {
        ctx.res.status = 500
        ctx.res.setBodyText("Error: ${e.message}")
    }
}

// ৩. নতুন টু-ডু যোগ করার API
@Api(routeOverride = "add-todo")
suspend fun addTodo(ctx: ApiContext) {
    try {
        // বডি থেকে টেক্সট নেওয়া
        val text = ctx.req.body?.decodeToString() ?: return
        
        // নতুন টু-ডু অবজেক্ট তৈরি
        val newTodo = TodoItem(
            id = UUID.randomUUID().toString(), 
            text = text
        )
        
        // ডাটাবেসে সেভ করা
        collection.insertOne(newTodo)
        
        // রেস্পন্স হিসেবে নতুন টু-ডু ফেরত দেওয়া
        ctx.res.setBodyText(Json.encodeToString(newTodo))
    } catch (e: Exception) {
        ctx.res.status = 500
        ctx.res.setBodyText("Error adding todo")
    }
}

// ৪. টু-ডু ডিলিট করার API
@Api(routeOverride = "delete-todo")
suspend fun deleteTodo(ctx: ApiContext) {
    try {
        val id = ctx.req.params["id"] ?: return
        collection.deleteOne(Filters.eq("id", id))
        ctx.res.setBodyText("Deleted successfully")
    } catch (e: Exception) {
        ctx.res.status = 500
        ctx.res.setBodyText("Error deleting todo")
    }
}
