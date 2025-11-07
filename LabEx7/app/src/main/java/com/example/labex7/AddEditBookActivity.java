package com.example.labex7;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddEditBookActivity extends AppCompatActivity {

    private LibraryDBHelper dbHelper;
    private EditText titleEditText, authorEditText, genreEditText, yearEditText;
    private Button btnSaveButton;
    private boolean isEditMode = false;
    private int bookId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_book);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new LibraryDBHelper(this);
        initUI();
        checkForEditMode();
    }

    private void initUI() {
        titleEditText = findViewById(R.id.editTextTitle);
        authorEditText = findViewById(R.id.editTextAuthor);
        genreEditText = findViewById(R.id.editTextGenre);
        yearEditText = findViewById(R.id.editTextYear);
        btnSaveButton = findViewById(R.id.btnSaveBook);

        btnSaveButton.setOnClickListener(v -> saveBook());
        
        // Add cancel button functionality
        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            finish(); // Simply close the activity without saving
        });
    }

    private void checkForEditMode() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            isEditMode = true;
            bookId = extras.getInt("book_id", -1);
            
            titleEditText.setText(extras.getString("title", ""));
            authorEditText.setText(extras.getString("author", ""));
            genreEditText.setText(extras.getString("genre", ""));
            yearEditText.setText(String.valueOf(extras.getInt("year", 2024)));
            
            btnSaveButton.setText("Update Book");
        }
    }

    private void saveBook() {
        String title = titleEditText.getText().toString().trim();
        String author = authorEditText.getText().toString().trim();
        String genre = genreEditText.getText().toString().trim();
        String yearString = yearEditText.getText().toString().trim();

        // Validate inputs
        if (title.isEmpty()) {
            titleEditText.setError("Title is required");
            titleEditText.requestFocus();
            return;
        }

        if (author.isEmpty()) {
            authorEditText.setError("Author is required");
            authorEditText.requestFocus();
            return;
        }

        if (genre.isEmpty()) {
            genreEditText.setError("Genre is required");
            genreEditText.requestFocus();
            return;
        }

        if (yearString.isEmpty()) {
            yearEditText.setError("Year is required");
            yearEditText.requestFocus();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearString);
            if (year < 1000 || year > 2100) {
                yearEditText.setError("Please enter a valid year");
                yearEditText.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            yearEditText.setError("Please enter a valid year");
            yearEditText.requestFocus();
            return;
        }

        boolean success;
        if (isEditMode) {
            success = dbHelper.updateBook(bookId, title, author, genre, year);
            if (success) {
                Toast.makeText(this, "Book updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to update book", Toast.LENGTH_SHORT).show();
            }
        } else {
            long result = dbHelper.addBook(title, author, genre, year);
            success = result != -1;
            if (success) {
                Toast.makeText(this, "Book added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add book", Toast.LENGTH_SHORT).show();
            }
        }

        if (success) {
            setResult(RESULT_OK);
            finish();
        }
    }
}
