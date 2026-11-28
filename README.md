# Empleados Firebase

App Android (Java) con CRUD de empleados conectada a Firebase Realtime Database.

## Configuración

1. Crear proyecto en Firebase Console y registrar la app con el paquete `com.ejemplo.empleadosfirebase`.
2. Descargar `google-services.json` y colocarlo en `app/`.
3. Crear Realtime Database con nodo raíz `empleados`.
4. Abrir en Android Studio y ejecutar.

## Funcionalidades
- Crear empleado (push + setValue)
- Listar en tiempo real (addValueEventListener + RecyclerView)
- Editar (setValue/updateChildren)
- Eliminar con confirmación (removeValue)
- Búsqueda por nombre/departamento
- Validación de campos y mensajes de error

## Nota
No subir `google-services.json` real al repositorio.