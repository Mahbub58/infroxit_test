package org.example.infroxit_test.pages

import androidx.compose.runtime.*
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.*
import com.varabyte.kobweb.compose.ui.*
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.forms.Button
import com.varabyte.kobweb.silk.components.forms.Input
import com.varabyte.kobweb.silk.components.text.SpanText
import kotlinx.browser.window
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.example.infroxit_test.model.TodoItem
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.attributes.InputType
import org.w3c.dom.get

@Page
@Composable
fun HomePage() {
    var todos by remember { mutableStateOf(listOf<TodoItem>()) }
    var inputText by remember { mutableStateOf("") }

    // ডাটা লোড করা (Promise স্টাইলে)
    LaunchedEffect(Unit) {
        window.fetch("/api/todos").then { response ->
            if (response.ok) {
                response.text().then { textData ->
                    todos = Json.decodeFromString(textData)
                }
            }
            null
        }
    }

    // অ্যাড ফাংশন
    val handleAdd = {
        if (inputText.isNotBlank()) {
            val todoText = inputText
            inputText = "" // ইনপুট ক্লিয়ার

            window.fetch("/api/add-todo",
                org.w3c.fetch.RequestInit(
                    method = "POST",
                    body = todoText
                )
            ).then { res ->
                if (res.ok) {
                    res.text().then { newTodoJson ->
                        val newTodo = Json.decodeFromString<TodoItem>(newTodoJson)
                        todos = todos + newTodo
                    }
                }
                null
            }
        }
    }

    // ডিলিট ফাংশন
    fun handleDelete(id: String) {
        window.fetch("/api/delete-todo?id=$id",
            org.w3c.fetch.RequestInit(method = "DELETE")
        ).then { res ->
            if (res.ok) {
                todos = todos.filter { it.id != id }
            }
            null
        }
    }

    // UI লেআউট
    Box(
        modifier = Modifier.fillMaxSize().padding(2.cssRem),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.gap(1.cssRem).maxWidth(500.px),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpanText(
                text = "My To-Do List",
                modifier = Modifier.fontSize(2.cssRem).fontWeight(FontWeight.Bold)
            )

            Row(modifier = Modifier.gap(0.5.cssRem).fillMaxWidth()) {
                // Input কম্পোনেন্টটি এখানে ফিক্স করা হয়েছে
                Input(
                    type = InputType.Text,
                    value = inputText,
                    onValueChange = { inputText = it }, // onValueChanged -> onValueChange
                    modifier = Modifier.flexGrow(1).height(40.px)
                        .padding(leftRight = 10.px)
                )
                Button(
                    onClick = { handleAdd() },
                    modifier = Modifier.height(40.px).backgroundColor(Color.blue).color(Color.white)
                ) {
                    SpanText("Add")
                }
            }

            Column(modifier = Modifier.fillMaxWidth().gap(10.px)) {
                todos.forEach { todo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.px)
                            .border(1.px, LineStyle.Solid, Color.lightgray)
                            .borderRadius(5.px)
                            .justifyContent(JustifyContent.SpaceBetween)
                            .alignItems(AlignItems.Center)
                    ) {
                        SpanText(todo.text)

                        Button(
                            onClick = { handleDelete(todo.id) },
                            modifier = Modifier.backgroundColor(Color.red).color(Color.white).fontSize(0.8.cssRem)
                        ) {
                            SpanText("Delete")
                        }
                    }
                }
            }
        }
    }
}
