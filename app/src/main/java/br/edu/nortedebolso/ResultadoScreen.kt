package br.edu.nortedebolso

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*

@Composable
internal fun ResultadoScreen(app: EstadoApp, jogo: EstadoJogo, vm: JogoViewModel) {
    var ver by rememberSaveable { mutableStateOf(false) }
    val i = app.cartas.indexOf(jogo.carta)
    val proxima = app.cartas.getOrNull(i + 1)
    Column(Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Spacer(Modifier.height(36.dp))
        Column(Modifier.fillMaxWidth().background(Tinta, RoundedCornerShape(16.dp)).padding(24.dp)) {
            Rosa(Modifier.size(60.dp))
            Spacer(Modifier.height(25.dp))
            Rotulo("Carta %02d concluída".format(i+1), Areia)
            Titulo(if (proxima == null) "Atlas completo" else "Saída encontrada", 34, Claro)
            Spacer(Modifier.height(8.dp))
            Text("${jogo.carta.nome} · ${jogo.historico.lastIndex} passos", color = Claro)
        }
        Spacer(Modifier.height(20.dp))
        if (proxima != null) {
            Rotulo("Próxima carta · ${proxima.nivel}")
            Titulo(proxima.nome, 26)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.abrir(proxima) }, modifier = Modifier.fillMaxWidth()) { Text("Jogar próxima carta") }
        }
        OutlinedButton(onClick = vm::atlas, modifier = Modifier.fillMaxWidth()) { Text("Voltar ao atlas") }
        TextButton(onClick = { ver = true }) { Text("Ver rastro desta carta") }
    }
    if (ver) RastroDialog(jogo) { ver = false }
}
