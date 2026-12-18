package com.example.laslista

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

data class Book(
    val id: Int,
    val title: String,
    val genre: String,
    val isRead: Boolean = false
)

class BookViewModel : ViewModel() {

    val books = mutableStateListOf<Book>()
    private var nextId = 1

    fun addBook(title: String, genre: String) {
        if (title.isNotBlank()) {
            books.add(Book(nextId++, title, genre))
        }
    }

    fun editBook(book: Book, title: String, genre: String) {
        val index = books.indexOfFirst { it.id == book.id }

        if (index != -1 && title.isNotBlank()) {
            books[index] = book.copy(
                title = title,
                genre = genre
            )
        }
    }

    fun deleteBook(book: Book) {
        books.remove(book)
    }

    fun changeStatus(book: Book, isRead: Boolean) {
        val index = books.indexOfFirst { it.id == book.id }

        if (index != -1) {
            books[index] = book.copy(isRead = isRead)
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BookScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(vm: BookViewModel = viewModel()) {

    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Fantasy") }
    var expanded by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<Book?>(null) }

    val genres = listOf(
        "Fantasy", "Romance", "Lit rpg",
        "Horror", "Science Fiction", "Other"
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My readinglist") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Bookname") },
                modifier = Modifier.fillMaxWidth()
            )

            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(genre)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    genres.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                genre = it
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        if (editingBook == null) {
                            vm.addBook(title, genre)
                        } else {
                            vm.editBook(editingBook!!, title, genre)
                            editingBook = null
                        }

                        title = ""
                        genre = "Fantasy"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (editingBook == null)
                        "Add book"
                    else
                        "Save changes"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("${vm.books.count { it.isRead }} av ${vm.books.size} finished books")

            Spacer(modifier = Modifier.height(8.dp))

            if (vm.books.isEmpty()) {
                Text("Your list is empty. Add a book!")
            } else {

                LazyColumn {
                    items(vm.books, key = { it.id }) { book ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {

                            Column(modifier = Modifier.padding(12.dp)) {

                                Text(
                                    book.title,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("Genre: ${book.genre}")

                                Row {
                                    Checkbox(
                                        checked = book.isRead,
                                        onCheckedChange = {
                                            vm.changeStatus(book, it)
                                        }
                                    )
                                    Text("Read")
                                }

                                Row {
                                    TextButton(onClick = {
                                        editingBook = book
                                        title = book.title
                                        genre = book.genre
                                    }) {
                                        Text("Edit")
                                    }

                                    TextButton(onClick = {
                                        vm.deleteBook(book)

                                        if (editingBook?.id == book.id) {
                                            editingBook = null
                                            title = ""
                                            genre = "Fantasy"
                                        }
                                    }) {
                                        Text("Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
