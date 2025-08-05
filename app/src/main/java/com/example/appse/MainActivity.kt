package com.example.appse

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {
  private lateinit var txtNumeriGiocati: EditText

  private lateinit  var imageView : ImageView

    private lateinit var progressBar: ProgressBar
    private lateinit var label1: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NumeriAdapter

    private lateinit var webView: WebView

    private var aveteVinto =false

    private var numeri: MutableList<NumeroGiocato> = mutableListOf()
    private var dates: MutableList<String> = mutableListOf()
    private var currentIndex = 0

    private val GIF_DURATION = 3000L // 5 secondi


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView= findViewById(R.id.webview)

        txtNumeriGiocati = findViewById(R.id.txtNumeriGiocati)
        label1 = findViewById(R.id.label1)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById<ProgressBar>(R.id.progressBar)
        recyclerView.layoutManager = LinearLayoutManager(this)


        // Initialize the adapter with an empty list initially
        adapter = NumeriAdapter(numeri)
        recyclerView.adapter = adapter

        // Load sample data if file doesn't exist
        if (!fileExists()) {
            showSampleDialog()
        } else {
            loadFromFile()
        }

        findViewById<Button>(R.id.btnVerifica).setOnClickListener { verifica() }
        findViewById<Button>(R.id.btnNext).setOnClickListener { next() }

    }

    fun resettaColoriNumeri(numeri: MutableList<NumeroGiocato>) {
        // Itera su ogni elemento della lista
        for (numeroGiocato in numeri) {
            // Crea una nuova lista di colori, tutti trasparenti
            val coloriTrasparenti = MutableList(10) { android.R.color.transparent }

            // Aggiorna l'oggetto NumeroGiocato con i nuovi colori
            // e resetta il valore di vincita a una stringa vuota
            numeroGiocato.copy(
                colori = coloriTrasparenti,
                valoreVincita = ""
            )
        }
    }

    private fun fileExists(): Boolean {
        // In a real application, you'd check for a file in internal/external storage.
        // For this example, we always return false to trigger the sample data dialog.
        return false
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun showSampleDialog() {
        val sample = """
            18 29 42 56 60 81 J74 S_
            7 36 64 67 70 78 J40 S_
            21 46 51 69 75 88 J1 S_
            10 20 24 43 80 84 J49 S_
            23 30 40 68 79 86 J2 S_
            9 12 37 49 57 62 J1 S_
            11 27 59 63 77 85 J76 S_
            15 17 33 47 53 54 J87 S_
        """.trimIndent() // Changed sample format for clarity
        AlertDialog.Builder(this)
            .setTitle("Sample File Format")
            .setMessage("$sample\nDo you want to load sample data?")
            .setCancelable(false)
            .setNeutralButton("OK") { _, _ -> loadSampleData() }
        .show()
    }

    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadSampleData() {
        // Sample data for NumeroGiocato objects
        numeri = mutableListOf(
            // Non passare più i valori di default per valoreVincita e colori
            // Il costruttore userà i valori di default della data class
            NumeroGiocato("18","29","42","56","60","81","","74"), // Senza i due "" finali
            NumeroGiocato("7","36","64","67","70","78","","40"),
            NumeroGiocato("21","46","51","69","75","88","","1"),
            NumeroGiocato("10","20","24","43","80","84","","49"),
            NumeroGiocato("23","30","40","68","79","86","","2"),
            NumeroGiocato("9","12","37","49","57","62","","1"),
            NumeroGiocato("11","27","59","63","77","85","","76"),
            NumeroGiocato("15","17","33","47","53","54","","87")
        )


        adapter.updateData(numeri) // Update the adapter with the loaded data
        if (numeri.isNotEmpty()) {
            // Set initial display for EditText and Label
            txtNumeriGiocati.setText(numeri[currentIndex].toExtractedNumbersString() + " 0")

            val currentDate = LocalDate.now()
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val formattedDate = currentDate.format(formatter)

            label1.text = "Numeri Estratti : $formattedDate"

            // Optional: run verification immediately to show initial colors
            // verifica()
        }
    }

    private fun loadFromFile() {
        // Implement file reading logic here if you want to load from a persistent file.
        // For example, reading from a CSV or a custom file format stored in app's internal storage.
        // After loading, update 'numeri' and 'dates' and then call adapter.updateData(numeri)
        // and update the initial display.
        Toast.makeText(this, "Loading from file (not implemented yet)", Toast.LENGTH_SHORT).show()
    }
    fun extractFirstRowFromTable(doc: Document, tableXPath: String): String {
        // Seleziona la tabella desiderata
        val tableNode: Element? = doc.selectXpath(tableXPath).firstOrNull()

        if (tableNode == null) {
            println("Nessuna tabella trovata con l'XPath: $tableXPath")
            return ""
        }

        println("Tabella trovata. XPath: $tableXPath")
        val cells = tableNode.selectXpath("//table[@class='t2']/tbody/tr[1]") // Seleziona la prima riga del tbody
        val numbersStringBuilder = StringBuilder()
        if (cells.isNotEmpty()) {
            val firstRowCells = cells.firstOrNull()?.children() // Ottiene i figli (celle) della prima riga
            if (firstRowCells != null) {
                for (cell in firstRowCells) {

                    if (cell.tagName() == "td") { // Assicurati che sia una cella (<td>)
                        val classAttribute = cell.attr("class")
                        val value = cell.text().trim()

                        numbersStringBuilder.append("$value ") // Aggiungi il numero e uno spazio
                    }
                }
            } else {
                println("Nessuna cella (td) trovata nella prima riga della tabella.")
            }


            return numbersStringBuilder.toString();
        } else {
            println("Nessuna riga (tr) trovata con l'XPath: //table[@class='t2']/tbody/tr[1] o la riga non contiene celle.")
            return ""
        }
    }

    suspend fun getPageTitleFromUrl(url: String): String {
        val client = OkHttpClient()
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .build()

                client.newCall(request).execute().use { response ->

                    if (!response.isSuccessful) {
                        throw IOException("Errore HTTP: ${response.code}")
                    }

                    // Legge il contenuto HTML della risposta come stringa.
                    val htmlContent = response.body?.string()
                        ?: throw IOException("Contenuto della risposta vuoto")

                    // Analizza l'HTML con JSoup.
                    val doc = Jsoup.parse(htmlContent)

                    val firstRowContent = extractFirstRowFromTable(doc, "//table")

                    return@withContext firstRowContent
                }
            } catch (e: Exception) {
                println("Si è verificato un errore: ${e.message}")
                return@withContext "Errore: ${e.message}"
            }
        }
    }

    private  fun verifica() {

        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE  // Mostra la clessidra
            txtNumeriGiocati.setText("")
            val urlToFetch = "https://www.superenalotto.com/archivio"
            val pageTitle = getPageTitleFromUrl(urlToFetch)
            println("Il titolo della pagina è: $pageTitle")
            txtNumeriGiocati.setText(pageTitle)
            progressBar.visibility = View.GONE  // Nasconde la clessidra
        }
    }

    private fun next() {

        aveteVinto=false;
        resettaColoriNumeri(numeri)

        val estrattiInput = txtNumeriGiocati.text.toString()
            .split("[,\\s]+".toRegex()) // Dividi per virgola o spazio
            .map { it.trim().replace("J", "").replace("S", "") } // Rimuovi prefissi J/S
            .filter { it.isNotBlank() } // Rimuovi stringhe vuote }
        val numeriEstrattiSet = estrattiInput.toSet() // Usa un Set per ricerche efficienti

        if(estrattiInput.size < 8)
            return

        val numeriColorati = numeri.map { numeroGiocato ->
            var matches = 0
            // Reinicializza i colori per ogni NumeroGiocato prima del controllo
            val colorsForThisRow = MutableList(10) { android.R.color.transparent }

            // Funzione di aiuto per controllare e colorare un numero
            // Restituisce true se trovato, false altrimenti
            fun checkAndColor(value: String, index: Int, colorResId: Int): Boolean {
                if (value.isNotBlank() && numeriEstrattiSet.contains(value) ) {
                        if (value == estrattiInput[6] || value == estrattiInput[7]) {
                            return false
                        }
                    colorsForThisRow[index] = colorResId
                    return true
                }
                return false
            }

            fun checkAndColorStar(value: String, index: Int, colorResId: Int): Boolean {
                if (value.isNotBlank() && estrattiInput[index] == value) {
                    colorsForThisRow[index] = colorResId
                    return true
                }
                return false
            }

            fun checkAndColorJolly(value: String, index: Int, colorResId: Int): Boolean {
                if(value.isEmpty())
                    return false
                if (value.isNotBlank() && numeriEstrattiSet.contains(value) && matches == 5) {
                    matches++
                    colorsForThisRow[index] = colorResId
                    return true
                }
                return false
            }


            // Controlla i numeri principali (da num1 a num6)
            if (checkAndColor(numeroGiocato.num1, 0, android.R.color.holo_blue_light)) matches++
            if (checkAndColor(numeroGiocato.num2, 1, android.R.color.holo_blue_light)) matches++
            if (checkAndColor(numeroGiocato.num3, 2, android.R.color.holo_blue_light)) matches++
            if (checkAndColor(numeroGiocato.num4, 3, android.R.color.holo_blue_light)) matches++
            if (checkAndColor(numeroGiocato.num5, 4, android.R.color.holo_blue_light)) matches++
            if (checkAndColor(numeroGiocato.num6, 5, android.R.color.holo_blue_light)) matches++

            checkAndColorJolly(numeroGiocato.jolly, 6, android.R.color.holo_green_dark)
            checkAndColorStar(numeroGiocato.star, 7, android.R.color.holo_orange_light)


            // Calcola il 'Tipo Vincita' in base ai 'matches'
            val calculatedValoreVincita = when (matches) { // Rinominata per evitare conflitti
                6 -> "6" // 6 numeri principali o 5 + Jolly
                5 -> "5"
                4 -> "4"
                3 -> "3"
                2 -> "2"
                else -> "" // Nessuna vincita significativa
            }


            // Se c'è una vincita (2 o più match), colora la cella "Tipo Vincita" di verde
            if (calculatedValoreVincita.isNotBlank()) {
                colorsForThisRow[8] = android.R.color.holo_green_light
                aveteVinto= true
            }

            // Restituisci una copia di NumeroGiocato con i colori e il valore di vincita aggiornati
            numeroGiocato.copy(colori = colorsForThisRow, valoreVincita = calculatedValoreVincita)
        }.toMutableList()

        // Aggiorna l'adapter con la nuova lista di numeri colorati
        adapter.updateData(numeriColorati)

        // visualizza animazione gif
        if(aveteVinto == true){
            webView.settings.javaScriptEnabled = true

            // Crea una stringa HTML per mostrare la GIF a schermo intero
            val htmlData = "<html><body style='margin: 0; padding: 0; background-color: white;'>" +
                    "<img src='file:///android_asset/trophy.gif' style='width: 100%; height: 100%; object-fit: contain;'/>" +
                    "</body></html>"

            // Mostra la WebView e carica la stringa HTML
            webView.visibility = View.VISIBLE
            webView.loadDataWithBaseURL("file:///android_asset/", htmlData, "text/html", "UTF-8", null)

            // Imposta un timer per nasconderla
            Handler(Looper.getMainLooper()).postDelayed({
                webView.visibility = View.GONE
                // Qui puoi inserire il codice per passare a un'altra Activity
            }, GIF_DURATION)
        }
        else
        {
            // Crea una stringa HTML per mostrare un messaggio di testo
            val htmlData = "<html><body style='margin: 0; padding: 0; background-color: white; " +
                    "display: flex; justify-content: center; align-items: center; " +
                    "height: 100vh; text-align: center; font-size: 24px; font-weight: bold;'>" +
                    "Non hai vinto questa volta - Attendere ..." +
                    "</body></html>"

// Mostra la WebView e carica la stringa HTML
            webView.visibility = View.VISIBLE
            webView.loadDataWithBaseURL("file:///android_asset/", htmlData, "text/html", "UTF-8", null)

            // Imposta un timer per nasconderla
            Handler(Looper.getMainLooper()).postDelayed({
                webView.visibility = View.GONE
                // Qui puoi inserire il codice per passare a un'altra Activity
            }, GIF_DURATION)
        }

    }
}
