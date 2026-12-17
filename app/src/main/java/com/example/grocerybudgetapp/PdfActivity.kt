package com.example.grocerybudgetapp

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.grocerybudgetapp.auth.AuthManager
import com.example.grocerybudgetapp.storage.StorageService
import java.io.File
import java.io.FileOutputStream

class PdfActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        webView = findViewById(R.id.webView)

        val email = AuthManager.getCurrentUserEmail(this)

        if (email.isBlank()) {
            AuthManager.logout(this)
            finish()
            return
        }

        val storage = StorageService(this, email)
        val groceryList = storage.getGroceryList()
        val budget = storage.getActiveBudget()
        val spent = groceryList.sumOf { it.price }

        val remaining = budget - spent

        val rows = groceryList.joinToString("") { item ->
            val safeName = android.text.TextUtils.htmlEncode(item.name)
            """
            <tr>
                <td>$safeName</td>
                <td>PKR ${"%,d".format(item.price.toInt())}</td>
                <td>${"%,.0f".format(item.quantity)}</td>
            </tr>
            """
        }

        val htmlContent = """
            <html>
            <head>
                <style>
                    body { font-family: sans-serif; padding: 20px; }
                    h2 { text-align: center; color: #2E7D32; }
                    .summary { margin-bottom: 20px; }
                    table { width: 100%; border-collapse: collapse; }
                    th { background: #2E7D32; color: white; padding: 10px; }
                    td { padding: 10px; text-align: center; }
                    tr:nth-child(even) { background: #f2f2f2; }
                </style>
            </head>
            <body>

            <h2>Grocery Budget Report</h2>

            <div class="summary">
                <p><b>Total Budget:</b> PKR ${"%,d".format(budget.toInt())}</p>
                <p><b>Total Spent:</b> PKR ${"%,d".format(spent.toInt())}</p>
                <p><b>Remaining:</b> PKR ${"%,d".format(remaining.toInt())}</p>
            </div>

            <table border="1">
                <tr>
                    <th>Item</th>
                    <th>Price</th>
                    <th>Quantity</th>
                </tr>
                $rows
            </table>

            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabCreatePdf)
            .setOnClickListener {
                askFileNameAndSavePdf()
            }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_pdf, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == R.id.action_share_pdf) {
            sharePdfReport()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun sharePdfReport() {
        val document = android.graphics.pdf.PdfDocument()
        val width = webView.width.coerceAtLeast(1)
        val height = (webView.contentHeight * resources.displayMetrics.density).toInt().coerceAtLeast(1)
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = document.startPage(pageInfo)
        webView.draw(page.canvas)
        document.finishPage(page)

        val outFile = File(cacheDir, "Grocery_Report.pdf")
        try {
            FileOutputStream(outFile).use { document.writeTo(it) }
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                outFile
            )
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.share_report)))
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to share PDF", Toast.LENGTH_SHORT).show()
        } finally {
            document.close()
        }
    }
    private fun askFileNameAndSavePdf() {

        val input = android.widget.EditText(this)
        input.hint = "Enter file name (e.g. Monthly Report)"

        android.app.AlertDialog.Builder(this)
            .setTitle("Save PDF")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->

                val fileName = input.text.toString().trim()

                val finalName = if (fileName.isBlank()) {
                    "Grocery_Report_${System.currentTimeMillis()}"
                } else {
                    fileName.replace(" ", "_")
                }

                savePdfToDocuments(finalName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun savePdfToDocuments(fileName: String) {

        val document = android.graphics.pdf.PdfDocument()

        val width = webView.width
        val height = (webView.contentHeight * webView.scale).toInt()

        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo
            .Builder(width, height, 1)
            .create()

        val page = document.startPage(pageInfo)
        webView.draw(page.canvas)
        document.finishPage(page)

        val resolver = contentResolver

        val contentValues = android.content.ContentValues().apply {
            put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.pdf")
            put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, "Documents/GroceryApp")
        }

        val uri = resolver.insert(
            android.provider.MediaStore.Files.getContentUri("external"),
            contentValues
        )

        if (uri != null) {

            resolver.openOutputStream(uri).use { outputStream ->
                document.writeTo(outputStream!!)
            }

            android.widget.Toast.makeText(
                this,
                "Saved as $fileName.pdf",
                android.widget.Toast.LENGTH_LONG
            ).show()

        } else {
            android.widget.Toast.makeText(this, "Save Failed", android.widget.Toast.LENGTH_LONG).show()
        }

        document.close()

    }
}