package com.ejemplo.empleadosfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EmpleadoAdapter adapter;
    private EditText etBuscar;
    private FloatingActionButton fabAgregar;
    private ProgressBar progressBar;

    private DatabaseReference dbRef;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        etBuscar = findViewById(R.id.etBuscar);
        fabAgregar = findViewById(R.id.fabAgregar);
        progressBar = findViewById(R.id.progressBar);

        adapter = new EmpleadoAdapter(empleado -> {
            Intent i = new Intent(MainActivity.this, AddEditEmpleadoActivity.class);
            i.putExtra("empleado", empleado);
            startActivity(i);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("empleados");

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        fabAgregar.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddEditEmpleadoActivity.class);
            startActivity(i);
        });

        cargarEmpleados();
    }

    private void cargarEmpleados() {
        progressBar.setVisibility(View.VISIBLE);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                List<Empleado> lista = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Empleado e = ds.getValue(Empleado.class);
                    if (e != null) {
                        if (e.getId() == null) e.setId(ds.getKey());
                        lista.add(e);
                    }
                }
                adapter.setLista(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, getString(R.string.msg_error) + ": " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
        dbRef.addValueEventListener(listener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) dbRef.removeEventListener(listener);
    }
}