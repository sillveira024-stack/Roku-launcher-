package com.sillveira.rokuapplelauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen() }
    }
}

private object RokuEcp {
    suspend fun request(host: String, path: String, post: Boolean = true): String =
        withContext(Dispatchers.IO) {
            val address = host.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
            val conn = URL("http://" + address + ":8060/" + path).openConnection() as HttpURLConnection
            try {
                conn.requestMethod = if (post) "POST" else "GET"
                conn.connectTimeout = 4500
                conn.readTimeout = 4500
                if (post) {
                    conn.doOutput = true
                    conn.outputStream.use { }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) error("Roku respondeu HTTP " + code + ". " + body)
                body.ifBlank { "Comando enviado. HTTP " + code }
            } finally { conn.disconnect() }
        }
}

@Composable
private fun LauncherScreen() {
    var ip by remember { mutableStateOf("") }
    var appId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Digite o IP da Roku para começar.") }
    var busy by remember { mutableStateOf(false) }
    var activeJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val background = Brush.verticalGradient(listOf(Color(0xFF172642), Color(0xFF070B14)))

    fun send(label: String, path: String, post: Boolean = true) {
        if (ip.isBlank()) { status = "Digite o endereço IP da Roku."; return }
        activeJob?.cancel()
        activeJob = scope.launch {
            busy = true
            status = label + "..."
            try { status = RokuEcp.request(ip, path, post) }
            catch (e: CancellationException) { status = "Operação cancelada no celular." }
            catch (e: Exception) { status = e.message ?: "Falha de conexão." }
            finally { busy = false }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFB9D7FF), secondary = Color(0xFF91A9D1),
        background = Color(0xFF080D18), surface = Color(0xFF172238)
    )) {
        Box(Modifier.fillMaxSize().background(background)) {
            Column(Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(16.dp))
                Surface(color = Color(0x22FFFFFF), shape = CircleShape, modifier = Modifier.size(62.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tv, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Roku Apple Launcher", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = Color.White)
                Text("Controle Roku • estilo Liquid Glass", color = Color(0xFFB7C4D9))
                Spacer(Modifier.height(20.dp))

                Card(colors = CardDefaults.cardColors(containerColor = Color(0xCC172238)),
                    shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("Conectar à Roku", color = Color.White, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(ip, { ip = it }, label = { Text("IP da Roku (ex.: 192.168.1.50)") },
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
                        OutlinedTextField(appId, { appId = it }, label = { Text("ID do aplicativo Roku") },
                            singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { send("Verificando dispositivo", "query/device-info", false) },
                            enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Testar conexão") }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xCC172238)),
                    shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Controle remoto", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        RemoteKey("Cima", Icons.Default.KeyboardArrowUp) { send("Enviando", "keypress/Up") }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RemoteKey("Esquerda", Icons.Default.KeyboardArrowLeft) { send("Enviando", "keypress/Left") }
                            Button(onClick = { send("Selecionando", "keypress/Select") },
                                shape = CircleShape, modifier = Modifier.size(68.dp), contentPadding = PaddingValues(0.dp)) { Text("OK") }
                            RemoteKey("Direita", Icons.Default.KeyboardArrowRight) { send("Enviando", "keypress/Right") }
                        }
                        RemoteKey("Baixo", Icons.Default.KeyboardArrowDown) { send("Enviando", "keypress/Down") }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { send("Voltando", "keypress/Back") }) { Icon(Icons.Default.ArrowBack, null); Text(" Voltar") }
                            OutlinedButton(onClick = { send("Início", "keypress/Home") }) { Icon(Icons.Default.Home, null); Text(" Início") }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    if (appId.isBlank()) status = "Digite o ID do aplicativo."
                    else send("Abrindo aplicativo", "launch/" + appId.trim())
                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PowerSettingsNew, null); Text("  Abrir aplicativo")
                }
                OutlinedButton(onClick = {
                    activeJob?.cancel()
                    activeJob = null
                    busy = false
                    status = "Operação cancelada no celular."
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Stop, null); Text("  Cancelar operação")
                }

                Spacer(Modifier.height(10.dp))
                Surface(color = Color(0x332FFFFFF), shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (busy) "Executando" else "Status", color = Color(0xFFB9D7FF), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(status, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Celular e Roku devem estar na mesma rede Wi-Fi. A compatibilidade ECP depende do aparelho e da versão do Roku OS.",
                    color = Color(0xFF9EACC2), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun RemoteKey(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(52.dp)) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(26.dp))
    }
}
