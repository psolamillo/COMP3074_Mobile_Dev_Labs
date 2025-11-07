package com.example.labex7;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LibraryDBHelper dbHelper;
    private ListView listView;
    private ArrayAdapter<Book> adapter;
    private List<Book> books;

    private static final int ADD_BOOK_REQUEST = 1;
    private static final int EDIT_BOOK_REQUEST = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new LibraryDBHelper(this);
        initUI();
        loadBooks();
    }

    private void initUI() {
        books = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                books
        );

        listView = findViewById(R.id.listViewBooks);
        listView.setAdapter(adapter);
        

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showEditDeleteDialog(books.get(position));
            return true;
        });


        findViewById(R.id.btnAddBook).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditBookActivity.class);
            startActivityForResult(intent, ADD_BOOK_REQUEST);
        });
    }

    private void showEditDeleteDialog(Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Book Options")
                .setMessage("What would you like to do with \"" + book.getTitle() + "\"?")
                .setPositiveButton("Edit", (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, AddEditBookActivity.class);
                    intent.putExtra("book_id", book.getId());
                    intent.putExtra("title", book.getTitle());
                    intent.putExtra("author", book.getAuthor());
                    intent.putExtra("genre", book.getGenre());
                    intent.putExtra("year", book.getYear());
                    startActivityForResult(intent, EDIT_BOOK_REQUEST);
                })
                .setNegativeButton("Delete", (dialog, which) -> {
                    confirmDelete(book);
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void confirmDelete(Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Book")
                .setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBook(book.getId())) {
                        Toast.makeText(this, "Book deleted successfully", Toast.LENGTH_SHORT).show();
                        loadBooks();
                    } else {
                        Toast.makeText(this, "Failed to delete book", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadBooks() {
        books.clear();
        
        Cursor cursor = dbHelper.getAllBooks();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Book book = new Book(
                        cursor.getInt(0), // id
                        cursor.getString(1), // title
                        cursor.getString(2), // author
                        cursor.getString(3), // genre
                        cursor.getInt(4) // year
                );
                books.add(book);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            loadBooks();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }
}