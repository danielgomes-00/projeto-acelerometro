package com.example.projetoacelerometro

import android.graphics.drawable.Drawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var gerenciadorSensor: SensorManager
    private lateinit var figura: View
    private lateinit var txtDados: TextView
    private lateinit var btnIniciar: Button
    private lateinit var spinnerFormas: Spinner
    private lateinit var spinnerCores: Spinner
    private lateinit var btnResetar: Button

    private var sensorAtivo = false

    private val formasMap = mapOf(
        "Quadrado" to R.drawable.shape_quadrado,
        "Círculo" to R.drawable.shape_circulo,
        "Triângulo" to R.drawable.shape_triangulo
    )

    private val coresMap = mapOf(
        "Vermelho" to "#F44336",
        "Verde" to "#4CAF50",
        "Azul" to "#2196F3",
        "Amarelo" to "#FFEB3B",
        "Roxo" to "#9C27B0"
    )

    private var formaSelecionada = "Quadrado"
    private var corSelecionada = "#F44336"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        figura = findViewById(R.id.figura)
        txtDados = findViewById(R.id.tv_dadosSensor)
        btnIniciar = findViewById(R.id.btnIniciar)
        spinnerFormas = findViewById(R.id.spinner_formas)
        spinnerCores = findViewById(R.id.spinner_cores)
        btnResetar = findViewById(R.id.btnResetar)

        gerenciadorSensor = getSystemService(SENSOR_SERVICE) as SensorManager

        val adapterFormas = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            formasMap.keys.toList()
        )
        adapterFormas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFormas.adapter = adapterFormas
        spinnerFormas.setSelection(formasMap.keys.indexOf(formaSelecionada))

        val adapterCores = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            coresMap.keys.toList()
        )
        adapterCores.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCores.adapter = adapterCores
        spinnerCores.setSelection(coresMap.keys.indexOfFirst { it == "Vermelho" })

        spinnerFormas.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                formaSelecionada = parent.getItemAtPosition(position) as String
                atualizarFigura()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerCores.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val corNome = parent.getItemAtPosition(position) as String
                corSelecionada = coresMap[corNome] ?: "#F44336"
                atualizarFigura()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnIniciar.setOnClickListener {
            if (!sensorAtivo) {
                iniciarSensor()
                sensorAtivo = true
                btnIniciar.text = "Desativar Sensor"
            } else {
                gerenciadorSensor.unregisterListener(this)
                sensorAtivo = false
                btnIniciar.text = "Iniciar Sensor"
            }
        }

        // Listener do botão Resetar para voltar estado inicial
        btnResetar.setOnClickListener {
            if (sensorAtivo) {
                gerenciadorSensor.unregisterListener(this)
                sensorAtivo = false
                btnIniciar.text = "Iniciar Sensor"
            }

            formaSelecionada = "Quadrado"
            corSelecionada = "#F44336"

            spinnerFormas.setSelection(formasMap.keys.indexOf(formaSelecionada))
            spinnerCores.setSelection(coresMap.keys.indexOfFirst { it == "Vermelho" })

            atualizarFigura()

            txtDados.text = "Acelerômetro"

            figura.apply {
                rotationX = 0f
                rotationY = 0f
                rotation = 0f
                translationX = 0f
                translationY = 0f
            }
        }

        atualizarFigura() // inicializa com forma e cor padrão
    }

    private fun atualizarFigura() {
        val drawableId = formasMap[formaSelecionada] ?: R.drawable.shape_quadrado
        val drawable: Drawable? = ContextCompat.getDrawable(this, drawableId)?.mutate()
        drawable?.setTint(android.graphics.Color.parseColor(corSelecionada))
        figura.background = drawable
    }

    private fun iniciarSensor() {
        gerenciadorSensor.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also { acelerometro ->
            gerenciadorSensor.registerListener(
                this,
                acelerometro,
                SensorManager.SENSOR_DELAY_FASTEST
            )
        }
    }

    override fun onSensorChanged(evento: SensorEvent?) {
        if (evento?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val eixoX = evento.values[0]
            val eixoY = evento.values[1]
            val eixoZ = evento.values[2]

            figura.apply {
                rotationX = eixoY * 3f
                rotationY = eixoX * 3f
                rotation = -eixoX
                translationX = eixoX * -10
                translationY = eixoY * 10
            }

            txtDados.text = "Eixo X: $eixoX\nEixo Y: $eixoY\nEixo Z: $eixoZ"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Não utilizado
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("sensorAtivo", sensorAtivo)
        outState.putString("formaSelecionada", formaSelecionada)
        outState.putString("corSelecionada", corSelecionada)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        sensorAtivo = savedInstanceState.getBoolean("sensorAtivo", false)
        formaSelecionada = savedInstanceState.getString("formaSelecionada", "Quadrado") ?: "Quadrado"
        corSelecionada = savedInstanceState.getString("corSelecionada", "#F44336") ?: "#F44336"

        spinnerFormas.setSelection(formasMap.keys.indexOf(formaSelecionada))
        spinnerCores.setSelection(coresMap.keys.indexOfFirst {
            it == coresMap.filterValues { v -> v == corSelecionada }.keys.firstOrNull() ?: "Vermelho"
        })

        atualizarFigura()

        if (sensorAtivo) {
            iniciarSensor()
            btnIniciar.text = "Desativar Sensor"
        } else {
            btnIniciar.text = "Iniciar Sensor"
        }
    }

    override fun onDestroy() {
        gerenciadorSensor.unregisterListener(this)
        super.onDestroy()
    }
}
