package com.manus.urduconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import android.os.Environment
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manus.urduconverter.ui.theme.URDUCONVERTERTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            URDUCONVERTERTheme {
                UrduConverterApp()
            }
        }
    }
}

@Composable
fun UrduConverterApp() {
    var unicodeInput by remember { mutableStateOf("") }
    var inpageOutput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    
    // State for permission request
    var hasStoragePermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) }
    
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasStoragePermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Storage permission is required to save files.", Toast.LENGTH_LONG).show()
        }
    }

    fun saveFile(text: String) {
        if (!hasStoragePermission) {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        
        if (text.isBlank()) {
            Toast.makeText(context, "Output is empty.", Toast.LENGTH_SHORT).show()
            return
        }

        // Simple file saving logic for demonstration. In a real app, you'd use Storage Access Framework (SAF)
        // for modern Android versions, but this simple approach works for older versions and the sandbox environment.
        val fileName = "UrduConverter_Output_${System.currentTimeMillis()}.txt"
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)

        try {
            FileOutputStream(file).use {
                it.write(text.toByteArray())
            }
            Toast.makeText(context, "File saved to Downloads/$fileName", Toast.LENGTH_LONG).show()
        } catch (e: IOException) {
            Toast.makeText(context, "Failed to save file: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    val neonGreen = Color(0xFFC8FF00)
    val neonCyan = Color(0xFF00FFC8)
    val neonPurple = Color(0xFFA855F7)
    val neonGradient = Brush.linearGradient(listOf(neonGreen, neonCyan, neonPurple))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "URDU CONVERTER",
                style = TextStyle(
                    brush = neonGradient,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Unicode to InPage Converter",
                color = neonGreen.copy(alpha = 0.7f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Unicode Input Card
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = neonGreen
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Unicode Input", color = neonGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    BasicTextField(
                        value = unicodeInput,
                        onValueChange = { unicodeInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .border(1.dp, neonGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = SolidColor(neonGreen)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Convert Button
            Button(
                onClick = { inpageOutput = convertUnicodeToInPage(unicodeInput) },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = neonGreen.copy(alpha = 0.1f),
                    contentColor = neonGreen
                ),
                border = BorderStroke(2.dp, Brush.linearGradient(listOf(neonGreen, neonPurple)))
            ) {
                Text("CONVERT", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // InPage Output Card
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = neonCyan
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("InPage Output", color = neonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    BasicTextField(
                        value = inpageOutput,
                        onValueChange = { /* Read-only output */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .border(1.dp, neonCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = SolidColor(neonCyan),
                        readOnly = true
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Copy Button
                        Button(
                            onClick = { clipboardManager.setText(AnnotatedString(inpageOutput)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = neonCyan.copy(alpha = 0.05f),
                                contentColor = neonCyan
                            ),
                            border = BorderStroke(1.dp, neonCyan.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                            Spacer(Modifier.width(8.dp))
                            Text("Copy")
                        }
                        
                        // Download Button
                        Button(
                            onClick = { saveFile(inpageOutput) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = neonCyan.copy(alpha = 0.05f),
                                contentColor = neonCyan
                            ),
                            border = BorderStroke(1.dp, neonCyan.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = "Download")
                            Spacer(Modifier.width(8.dp))
                            Text("Download")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeonCard(modifier: Modifier = Modifier, borderColor: Color, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.4f))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.5f))),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        content()
    }
}

fun convertUnicodeToInPage(input: String): String {
    // The map is defined here, using the exact character codes from the HTML file.
    // Note: Kotlin/Java uses \\u for Unicode escapes, which is what the HTML used.
    val unicodeToInPageMap = mapOf(
        "\u06cc\u0626" to "\u0004\u00a4\u0004\u00bf",
        "\u0627\u0004\b" to "\u0004\u0081\u0004\b",
        "\u0623" to "\u0004\u0081\u0004\u00bf",
        "\u0624" to "\u0004\u00a2\u0004\u00bf",
        "\u0622" to "\u0004\u0081\u0004\u00b3",
        "\u06ba" to "\u0004\u00a1",
        "\u064d" to "\u0004\u00a8",
        "\u06f1" to "\u0004\u00d1",
        "\u06f2" to "\u0004\u00d2",
        "\u06f3" to "\u0004\u00d3",
        "\u06f4" to "\u0004\u00d4",
        "\u06f5" to "\u0004\u00d5",
        "\u06f6" to "\u0004\u00d6",
        "\u06f7" to "\u0004\u00d7",
        "\u06f8" to "\u0004\u00d8",
        "\u06f9" to "\u0004\u00d9",
        "\u06f0" to "\u0004\u00d0",
        "\u0642" to "\u0004\u203a",
        "\u0648" to "\u0004\u00a2",
        "\u0639" to "\u0004\u02dc",
        "\u0631" to "\u0004\u017d",
        "\u062a" to "\u0004\u201e",
        "\u06d2" to "\u0004\u00a5",
        "\u0621" to "\u0004\u00a3",
        "\u06cc" to "\u0004\u00a4",
        "\u06c1" to "\u0004\u00a6",
        "\u067e" to "\u0004\u0192",
        "\u060e" to "\u0004\u00f2",
        "\u0627" to "\u0004\u0081",
        "\u0633" to "\u0004\u2019",
        "\u062f" to "\u0004\u2039",
        "\u0641" to "\u0004\u0161",
        "\u06af" to "\u0004\u009d",
        "\u06be" to "\u0004\u00a7",
        "\u062c" to "\u0004\u2021",
        "\u06a9" to "\u0004\u0153",
        "\u0644" to "\u0004\u017e",
        "\u061b" to "\u0004\u00ea",
        "\u0632" to "\u0004\u0090",
        "\u0634" to "\u0004\u201c",
        "\u0686" to "\u0004\u02c6",
        "\u0637" to "\u0004\u2013",
        "\u0628" to "\u0004\u201a",
        "\u0646" to "\u0004\u00a0",
        "\u0645" to "\u0004\u0178",
        "\u060c" to "\u0004\u00ed",
        "\u06d4" to "\u0004\u00f3",
        "\u064b" to "\u0004\u00c7",
        "\u064a" to "\u0004\u00b8",
        "\u0610" to "\u0004\u00f8",
        "\u0626" to "\u0004\u00a3",
        "\u064c" to "\u0004\u00b5",
        "\u0651" to "\u0004\u00ad",
        "\u0652" to "\u0004\u00b1",
        "\ufdfa" to "\u0004\u00f6",
        "\u0611" to "\u0004\u00ae",
        "\u0691" to "\u0004\u008f",
        "\u0679" to "\u0004\u2026",
        "\u0601" to "\u0004\u00f7",
        "\u0657" to "\u0004\u00be",
        "\u0670" to "\u0004\u00bd",
        "\u06c3" to "\u0004\u00b9",
        "\u064f" to "\u0004\u00ac",
        "\u2018" to "\u0004\u00fd",
        "\u2019" to "\u0004\u00fe",
        "\u0614" to "\u0004\u00cf",
        "\u0653" to "\u0004\u00b3",
        "\u0635" to "\u0004\u201d",
        "\u0688" to "\u0004\u0152",
        "\u0656" to "\u0004\u00b0",
        "\u063a" to "\u0004\u2122",
        "\u062d" to "\u0004\u2030",
        "\u0636" to "\u0004\u2022",
        "\u062e" to "\u0004\u0160",
        "\u0612" to "\u0004\u00e7",
        "\u0630" to "\u0004\u008d",
        "\u0698" to "\u0004\u2018",
        "\u062b" to "\u0004\u2020",
        "\u0638" to "\u0004\u2014",
        "\u0613" to "\u0004\u00e6",
        "\u0650" to "\u0004\u00aa",
        "\u064e" to "\u0004\u00ab",
        "\u061f" to "\u0004\u00ee",
        "[" to "\u0004\u00fa",
        "]" to "\u0004\u00fb",
        "." to "\u0004\u00fc",
        "!" to "\u0004\u00da",
        "," to "\u0004\u00f9",
        "/" to "\u0004\u00f1",
        ")" to "\u0004\u00e1",
        "(" to "\u0004\u00e2",
        ":" to "\u0004\u00e9",
        " " to "\u0004 "
    )

    val result = StringBuilder()
    var i = 0
    while (i < input.length) {
        var matched = false
        // Try to match the longest possible sequence first (up to 4 characters as seen in the map)
        for (len in 4 downTo 1) {
            if (i + len <= input.length) {
                val substr = input.substring(i, i + len)
                if (unicodeToInPageMap.containsKey(substr)) {
                    result.append(unicodeToInPageMap[substr])
                    i += len
                    matched = true
                    break
                }
            }
        }
        // If no match, append the single character and move to the next
        if (!matched) {
            result.append(input[i])
            i++
        }
    }
    return result.toString()
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    URDUCONVERTERTheme {
        UrduConverterApp()
    }
}
