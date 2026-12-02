package br.edu.nortedebolso

import android.view.Window
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
internal fun PartidaAmpliada(
    janela: Window, jogo: EstadoJogo, vm: JogoViewModel, reduzir: () -> Unit, rastro: () -> Unit
) {
    DisposableEffect(janela) {
        val barras = WindowInsetsCompat.Type.systemBars()
        val controle = WindowCompat.getInsetsController(janela, janela.decorView)
        val anterior = controle.systemBarsBehavior
        controle.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controle.hide(barras)
        onDispose {
            controle.show(barras)
            controle.systemBarsBehavior = anterior
        }
    }
    val estado = "Face ${jogo.atual.lugar.face} · Norte ${jogo.atual.norte.seta}"
    BoxWithConstraints(Modifier.fillMaxSize().background(Papel)) {
        if (maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize()) {
                Mapa(jogo, Modifier.weight(1f).fillMaxHeight(), ampliado = true)
                Column(Modifier.width(168.dp).fillMaxHeight().verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(onClick = reduzir) { Text("Reduzir tela") }
                    Text(estado, color = Tinta, fontWeight = FontWeight.Bold)
                    AvisoAmpliado(jogo)
                    Seta(Direcao.N, vm::andar)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Seta(Direcao.O, vm::andar)
                        Seta(Direcao.L, vm::andar)
                    }
                    Seta(Direcao.S, vm::andar)
                    AcoesAmpliadas(jogo, vm, rastro, lateral = true)
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(estado, color = Tinta, fontWeight = FontWeight.Bold)
                    TextButton(onClick = reduzir) { Text("Reduzir tela") }
                }
                Mapa(jogo, Modifier.weight(1f).fillMaxWidth(), ampliado = true)
                AvisoAmpliado(jogo)
                Row(Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                    for (d in listOf(Direcao.O, Direcao.N, Direcao.S, Direcao.L)) Seta(d, vm::andar)
                }
                AcoesAmpliadas(jogo, vm, rastro, lateral = false)
            }
        }
    }
}

@Composable
private fun AvisoAmpliado(jogo: EstadoJogo) {
    if (jogo.carta.sequencia.isNotEmpty()) {
        val alvo = jogo.carta.sequencia.joinToString(" ") { it.seta }
        val atual = jogo.ultimosGiros.joinToString(" ") { it.seta }.ifEmpty { "—" }
        Text("Giros para sair: $alvo · Seus giros: $atual", color = Tinta,
            textAlign = TextAlign.Center, fontSize = 14.sp)
    }
    if (jogo.aviso.isNotBlank()) Text(jogo.aviso, Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        textAlign = TextAlign.Center, color = Tinta, fontSize = 14.sp, lineHeight = 17.sp)
}

@Composable
private fun AcoesAmpliadas(jogo: EstadoJogo, vm: JogoViewModel, rastro: () -> Unit, lateral: Boolean) {
    val lugar = jogo.atual.lugar
    val virar: @Composable () -> Unit = {
        if (jogo.carta.faces.size > 1) TextButton(onClick = vm::trocarFace,
            enabled = lugar.ponto in jogo.carta.faces.getValue(lugar.face).viradas) { Text("Virar carta") }
    }
    if (lateral) virar()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        TextButton(onClick = vm::voltarPasso, enabled = jogo.historico.size > 1) { Text("Desfazer") }
        if (!lateral) virar()
        TextButton(onClick = rastro) { Text("Rastro") }
    }
}
