package com.example.lezzetotobusu;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lezzetotobusu.adapter.IngredientAdapter;
import com.example.lezzetotobusu.database.AppDatabase;
import com.example.lezzetotobusu.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class AddRecipeActivity extends AppCompatActivity {

    private EditText editTitle, editSteps, editSingleIngredient;
    private Spinner spinnerCategory;
    private Button btnSave, btnSelectImage, buttonAddIngredient;
    private ImageView imageRecipe;
    private RecyclerView recyclerIngredients;

    private final List<String> ingredientList = new ArrayList<>();
    private IngredientAdapter ingredientAdapter;
    private Uri selectedImageUri;
    private Recipe editingRecipe = null;

    private AppDatabase database;
    private ActivityResultLauncher<String>  requestPermissionLauncher;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        bindViews();
        database = AppDatabase.getInstance(this);
        setupCategorySpinner();
        setupRecycler();
        setupActivityResultLaunchers();

        btnSelectImage.setOnClickListener(v -> {
            if (hasStoragePermission()) openImagePicker();
            else requestPermission();
        });

        buttonAddIngredient.setOnClickListener(v -> addIngredient());

        checkForEditingRecipe();

        btnSave.setOnClickListener(v -> saveRecipe());
    }

    private void bindViews() {
        editTitle            = findViewById(R.id.editTitle);
        editSteps            = findViewById(R.id.editSteps);
        spinnerCategory      = findViewById(R.id.spinnerCategory);
        btnSave              = findViewById(R.id.btnSave);
        btnSelectImage       = findViewById(R.id.btnSelectImage);
        imageRecipe          = findViewById(R.id.imageRecipe);
        editSingleIngredient = findViewById(R.id.editSingleIngredient);
        buttonAddIngredient  = findViewById(R.id.buttonAddIngredient);
        recyclerIngredients  = findViewById(R.id.recyclerIngredients);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categories_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupRecycler() {
        ingredientAdapter = new IngredientAdapter(ingredientList, position -> {
            ingredientList.remove(position);
            ingredientAdapter.notifyItemRemoved(position);
        });
        recyclerIngredients.setLayoutManager(new LinearLayoutManager(this));
        recyclerIngredients.setAdapter(ingredientAdapter);
    }

    private void setupActivityResultLaunchers() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) openImagePicker();
                    else Toast.makeText(this, "İzin verilmedi, resim seçemezsiniz", Toast.LENGTH_SHORT).show();
                });

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        imageRecipe.setImageURI(selectedImageUri);
                    }
                });
    }

    private boolean hasStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        else
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
        else
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void addIngredient() {
        String ing = editSingleIngredient.getText().toString().trim();
        if (ing.isEmpty()) {
            Toast.makeText(this, "Malzeme boş olamaz", Toast.LENGTH_SHORT).show();
            return;
        }
        ingredientList.add(ing);
        ingredientAdapter.notifyItemInserted(ingredientList.size() - 1);
        editSingleIngredient.setText("");
    }

    private void checkForEditingRecipe() {
        int recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) return;

        new Thread(() -> {
            editingRecipe = database.recipeDao().getRecipeById(recipeId);
            runOnUiThread(() -> {
                if (editingRecipe != null) fillForm(editingRecipe);
                else { Toast.makeText(this, "Tarif bulunamadı", Toast.LENGTH_SHORT).show(); finish(); }
            });
        }).start();
    }

    private void fillForm(Recipe rec) {
        editTitle.setText(rec.getTitle());
        editSteps.setText(rec.getSteps());

        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerCategory.getAdapter();
        int pos = adapter.getPosition(rec.getCategory());
        if (pos >= 0) spinnerCategory.setSelection(pos);

        if (!TextUtils.isEmpty(rec.getImageUri())) {
            selectedImageUri = Uri.parse(rec.getImageUri());
            imageRecipe.setImageURI(selectedImageUri);
        } else imageRecipe.setImageResource(R.drawable.rounded_image);

        ingredientList.clear();
        for (String item : rec.getIngredients().split("\n"))
            if (!item.trim().isEmpty()) ingredientList.add(item.trim());
        ingredientAdapter.notifyDataSetChanged();
    }

    private void saveRecipe() {
        String title    = editTitle.getText().toString().trim();
        String steps    = editSteps.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title) || ingredientList.isEmpty() || TextUtils.isEmpty(steps)) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show();
            return;
        }

        String imgUri  = selectedImageUri != null ? selectedImageUri.toString() : "";
        String ingredients = TextUtils.join("\n", ingredientList);

        if (editingRecipe == null) {
            Recipe rec = new Recipe(title, ingredients, steps, imgUri, category);
            new Thread(() -> {
                database.recipeDao().insertRecipe(rec);
                runOnUiThread(() -> { Toast.makeText(this, "Tarif kaydedildi", Toast.LENGTH_SHORT).show(); finish(); });
            }).start();
        } else {
            editingRecipe.setTitle(title);
            editingRecipe.setIngredients(ingredients);
            editingRecipe.setSteps(steps);
            editingRecipe.setCategory(category);
            if (selectedImageUri != null) editingRecipe.setImageUri(imgUri);

            new Thread(() -> {
                database.recipeDao().updateRecipe(editingRecipe);
                runOnUiThread(() -> { Toast.makeText(this, "Tarif güncellendi", Toast.LENGTH_SHORT).show(); finish(); });
            }).start();
        }
    }
}
