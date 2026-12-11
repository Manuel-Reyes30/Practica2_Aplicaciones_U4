package com.example.tarea_aplicaciones

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tarea_aplicaciones.Model.Persona
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private val listPerson = mutableListOf<Persona>()
    private var arrayAdapterPersona: ArrayAdapter<Persona>? = null
    private var personaSeleccionada: Persona? = null

    private lateinit var nomP: EditText
    private lateinit var appP: EditText
    private lateinit var correoP: EditText
    private lateinit var passwordP: EditText
    private lateinit var listVPersonas: ListView

    private lateinit var firebaseDatabase: FirebaseDatabase
    private lateinit var databaseReference: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nomP = findViewById(R.id.txt_nombrePersona)
        appP = findViewById(R.id.txt_appPersona)
        correoP = findViewById(R.id.txt_correoPersona)
        passwordP = findViewById(R.id.txt_passwordPersona)
        listVPersonas = findViewById(R.id.lv_datosPersonas)

        inicializarFirebase()
        listarDatos()

        listVPersonas.setOnItemClickListener { _, _, position, _ ->
            val seleccionada = listPerson[position]
            personaSeleccionada = seleccionada
            nomP.setText(seleccionada.nombre)
            appP.setText(seleccionada.apellido)
            correoP.setText(seleccionada.correo)
            passwordP.setText(seleccionada.password)
        }
    }

    private fun listarDatos() {
        databaseReference.child("Persona").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                listPerson.clear()
                for (objSnapshot in dataSnapshot.children) {
                    val p = objSnapshot.getValue(Persona::class.java)
                    if (p != null) {
                        listPerson.add(p)
                    }
                }
                arrayAdapterPersona = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    listPerson
                )
                listVPersonas.adapter = arrayAdapterPersona
            }

            override fun onCancelled(databaseError: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    "Error al cargar datos: ${databaseError.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun inicializarFirebase() {
        FirebaseApp.initializeApp(this)
        firebaseDatabase = FirebaseDatabase.getInstance()
        databaseReference = firebaseDatabase.reference
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val nombre = nomP.text.toString().trim()
        val app = appP.text.toString().trim()
        val correo = correoP.text.toString().trim()
        val password = passwordP.text.toString().trim()

        when (item.itemId) {
            R.id.icon_add -> {
                if (nombre.isEmpty() || app.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                    validacion(nombre, app, correo, password)
                } else {
                    val p = Persona().apply {
                        uid = UUID.randomUUID().toString()
                        setNombre(nombre)
                        setApellido(app)
                        setCorreo(correo)
                        setPassword(password)
                    }
                    databaseReference.child("Persona").child(p.uid).setValue(p)
                    Toast.makeText(this, "Agregado", Toast.LENGTH_LONG).show()
                    limpiarCajas()
                    personaSeleccionada = null
                }
            }
            R.id.icon_save -> {
                val actual = personaSeleccionada
                if (actual == null) {
                    Toast.makeText(this, "Selecciona una persona de la lista", Toast.LENGTH_SHORT).show()
                } else if (nombre.isEmpty() || app.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                    validacion(nombre, app, correo, password)
                } else {
                    actual.setNombre(nombre)
                    actual.setApellido(app)
                    actual.setCorreo(correo)
                    actual.setPassword(password)
                    databaseReference.child("Persona").child(actual.uid).setValue(actual)
                    Toast.makeText(this, "Actualizado", Toast.LENGTH_LONG).show()
                    limpiarCajas()
                    personaSeleccionada = null
                }
            }
            R.id.icon_delete -> {
                val actual = personaSeleccionada
                if (actual == null) {
                    Toast.makeText(this, "Selecciona una persona de la lista", Toast.LENGTH_SHORT).show()
                } else {
                    databaseReference.child("Persona").child(actual.uid).removeValue()
                    Toast.makeText(this, "Eliminado", Toast.LENGTH_LONG).show()
                    limpiarCajas()
                    personaSeleccionada = null
                }
            }
        }
        return true
    }

    private fun limpiarCajas() {
        nomP.setText("")
        appP.setText("")
        correoP.setText("")
        passwordP.setText("")
    }

    private fun validacion(nombre: String, app: String, correo: String, password: String) {
        when {
            nombre.isEmpty() -> nomP.error = "Required"
            app.isEmpty() -> appP.error = "Required"
            correo.isEmpty() -> correoP.error = "Required"
            password.isEmpty() -> passwordP.error = "Required"
        }
    }
}