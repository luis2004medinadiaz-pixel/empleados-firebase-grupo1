package com.ejemplo.empleadosfirebase;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddEditEmpleadoActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etPuesto, etDepartamento, etCorreo, etTelefono, etSalario, etFechaIngreso;
    private Button btnGuardar, btnEliminar;
    private ProgressBar progressBar;

    private DatabaseReference dbRef;
    private Empleado empleadoActual;
    private boolean esEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etPuesto = findViewById(R.id.etPuesto);
        etDepartamento = findViewById(R.id.etDepartamento);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        etSalario = findViewById(R.id.etSalario);
        etFechaIngreso = findViewById(R.id.etFechaIngreso);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        progressBar = findViewById(R.id.progressBar);

        dbRef = FirebaseDatabase.getInstance().getReference("empleados");

        if (getIntent().hasExtra("empleado")) {
            empleadoActual = (Empleado) getIntent().getSerializableExtra("empleado");
            esEdicion = true;
            cargarDatos();
            btnEliminar.setVisibility(View.VISIBLE);
        } else {
            btnEliminar.setVisibility(View.GONE);
        }

        btnGuardar.setOnClickListener(v -> guardar());
        btnEliminar.setOnClickListener(v -> confirmarEliminar());
    }

    private void cargarDatos() {
        if (empleadoActual == null) return;
        etNombre.setText(empleadoActual.getNombre());
        etApellido.setText(empleadoActual.getApellido());
        etPuesto.setText(empleadoActual.getPuesto());
        etDepartamento.setText(empleadoActual.getDepartamento());
        etCorreo.setText(empleadoActual.getCorreo());
        etTelefono.setText(empleadoActual.getTelefono());
        etSalario.setText(String.valueOf(empleadoActual.getSalario()));
        etFechaIngreso.setText(empleadoActual.getFechaIngreso());
    }

    private boolean validar() {
        if (TextUtils.isEmpty(etNombre.getText()) ||
                TextUtils.isEmpty(etApellido.getText()) ||
                TextUtils.isEmpty(etPuesto.getText()) ||
                TextUtils.isEmpty(etDepartamento.getText()) ||
                TextUtils.isEmpty(etCorreo.getText()) ||
                TextUtils.isEmpty(etTelefono.getText()) ||
                TextUtils.isEmpty(etSalario.getText()) ||
                TextUtils.isEmpty(etFechaIngreso.getText())) {
            Toast.makeText(this, getString(R.string.msg_campos_obligatorios), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void guardar() {
        if (!validar()) return;

        progressBar.setVisibility(View.VISIBLE);
        btnGuardar.setEnabled(false);

        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String puesto = etPuesto.getText().toString().trim();
        String departamento = etDepartamento.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        double salario;
        try {
            salario = Double.parseDouble(etSalario.getText().toString().trim());
        } catch (NumberFormatException e) {
            progressBar.setVisibility(View.GONE);
            btnGuardar.setEnabled(true);
            Toast.makeText(this, getString(R.string.msg_error), Toast.LENGTH_SHORT).show();
            return;
        }
        String fechaIngreso = etFechaIngreso.getText().toString().trim();

        if (esEdicion && empleadoActual != null && empleadoActual.getId() != null) {
            empleadoActual.setNombre(nombre);
            empleadoActual.setApellido(apellido);
            empleadoActual.setPuesto(puesto);
            empleadoActual.setDepartamento(departamento);
            empleadoActual.setCorreo(correo);
            empleadoActual.setTelefono(telefono);
            empleadoActual.setSalario(salario);
            empleadoActual.setFechaIngreso(fechaIngreso);

            dbRef.child(empleadoActual.getId()).setValue(empleadoActual)
                    .addOnSuccessListener(aVoid -> {
                        progressBar.setVisibility(View.GONE);
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.msg_actualizado), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.msg_error), Toast.LENGTH_SHORT).show();
                    });
        } else {
            String key = dbRef.push().getKey();
            Empleado nuevo = new Empleado(key, nombre, apellido, puesto, departamento, correo, telefono, salario, fechaIngreso);
            dbRef.child(key).setValue(nuevo)
                    .addOnSuccessListener(aVoid -> {
                        progressBar.setVisibility(View.GONE);
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.msg_guardado), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.msg_error), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.msg_confirmar_eliminar))
                .setPositiveButton(getString(R.string.si), (dialog, which) -> eliminar())
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    private void eliminar() {
        if (empleadoActual == null || empleadoActual.getId() == null) return;
        progressBar.setVisibility(View.VISIBLE);
        dbRef.child(empleadoActual.getId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, getString(R.string.msg_eliminado), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, getString(R.string.msg_error), Toast.LENGTH_SHORT).show();
                });
    }
}