package com.example.newcrud;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newcrud.data.DbHandler;
import com.example.newcrud.model.contact;

import java.util.ArrayList;
import java.util.List;

/**
 * Think of this like a page controller + client-side JS:
 * - grabs DOM elements (findViewById)
 * - listens to clicks (onClick)
 * - calls the "repository" (DbHandler) to do CRUD
 * - updates the UI (ListView) after each action
 */
public class MainActivity extends AppCompatActivity {

    // "DOM" references
    EditText etName, etPhone;
    Button btnAdd, btnUpdate, btnDelete;
    ListView lvContacts;

    // Data layer + adapter for rendering
    DbHandler db;
    ArrayAdapter<String> adapter;
    ArrayList<String> items = new ArrayList<>(); // strings rendered in ListView
    List<contact> cached = new ArrayList<>();    // full contact objects for selection

    Integer selectedId = null; // like keeping _id of selected row (for update/delete)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // load the "HTML template"

        // Grab UI elements (like document.querySelector)
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        lvContacts = findViewById(R.id.lvContacts);

        // Init data/repo + "list renderer"
        db = new DbHandler(this);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lvContacts.setAdapter(adapter);

        // Initial load
        refreshList();

        // Click a list row → select it (like clicking an item in a table)
        lvContacts.setOnItemClickListener((parent, view, position, id) -> {
            contact c = cached.get(position);
            selectedId = c.getId();                   // remember which row is selected
            etName.setText(c.getName());              // fill form with existing values
            etPhone.setText(c.getPhoneNumber());
            Toast.makeText(this, "Selected ID " + selectedId, Toast.LENGTH_SHORT).show();
        });

        // Add button: validate → insert → clear → refresh
        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
                Toast.makeText(this, "Enter name & phone", Toast.LENGTH_SHORT).show();
                return;
            }
            db.addContact(new contact(name, phone));   // INSERT
            clearSelection();                          // clear form
            refreshList();                             // reload list
        });

        // Update button: require selection → validate → update → clear → refresh
        btnUpdate.setOnClickListener(v -> {
            if (selectedId == null) {
                Toast.makeText(this, "Tap a contact to edit", Toast.LENGTH_SHORT).show();
                return;
            }
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
                Toast.makeText(this, "Enter name & phone", Toast.LENGTH_SHORT).show();
                return;
            }
            db.updateContact(new contact(selectedId, name, phone)); // UPDATE WHERE id=selectedId
            clearSelection();
            refreshList();
        });

        // Delete button: require selection → delete → clear → refresh
        btnDelete.setOnClickListener(v -> {
            if (selectedId == null) {
                Toast.makeText(this, "Tap a contact to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            db.deleteContact(selectedId); // DELETE WHERE id=selectedId
            clearSelection();
            refreshList();
        });
    }

    // Query DB → render items in ListView (like re-rendering a table after a fetch)
    private void refreshList() {
        cached = db.getAllContacts(); // full objects (ids + data)
        items.clear();
        for (contact c : cached) {
            items.add("ID: " + c.getId() + "\nName: " + c.getName() + "\nPhone: " + c.getPhoneNumber());
        }
        adapter.notifyDataSetChanged();
    }

    // Clear selection + reset form (like clearing input fields)
    private void clearSelection() {
        selectedId = null;
        etName.setText("");
        etPhone.setText("");
    }
}