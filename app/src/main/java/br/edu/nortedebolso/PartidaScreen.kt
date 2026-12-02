package br.edu.nortedebolso

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
internal fun PartidaScreen(app: EstadoApp, jogo: EstadoJogo, vm: JogoViewModel, ampliar: () -> Unit, rastro: () -> Unit) {
    val carta = jogo.carta
    val (lugar, norte) = jogo.atual
    Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = vm::atlas) { Text("‹  Atlas") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = ampliar) { Text("Tela cheia") }
            TextButton(onClick = rastro) { Text("Ver rastro") }
        }
        Rotulo("${carta.nivel} · Carta %02d".format(app.cartas.indexOf(carta)+1))
        Titulo(carta.nome)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Tinta)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Rotulo("Face ${lugar.face}", Areia)
                Spacer(Modifier.width(12.dp))
                Rotulo(carta.terreno().nome, Claro)
                Spacer(Modifier.weight(1f))
                Rotulo("Norte ${norte.seta}", Claro)
            }
            HorizontalDivider(color = Verde)
            Mapa(jogo)
        }
        Spacer(Modifier.height(9.dp))
        Text("● Você     ⚑ Saída" + (if (carta.faces.size > 1) "     ⇄ Virada" else "") +
            (if (carta.faces.values.any { it.giros.isNotEmpty() }) "     ↻ Giro" else ""),
            color = Suave, fontSize = 13.sp)
        if (carta.sequencia.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("Giros para sair: " + carta.sequencia.joinToString(" ") { it.seta } +
                "   Seus giros: " + jogo.ultimosGiros.joinToString(" ") { it.seta }.ifEmpty { "—" },
                color = Tinta, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(12.dp))
        val ajuda = jogo.aviso.ifEmpty {
            if (lugar.ponto in carta.faces.getValue(lugar.face).viradas) "Você pode virar a carta aqui."
            else if (jogo.historico.size == 1) "Use as setas para seguir a trilha." else "Casa ${lugar.ponto.nome}"
        }
        Text(ajuda, Modifier.fillMaxWidth().background(Color(0xFFE8EDDE), RoundedCornerShape(9.dp)).padding(12.dp),
            color = Tinta, fontSize = 15.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Rotulo("Passos  %02d".format(jogo.historico.lastIndex))
                TextButton(onClick = vm::voltarPasso, enabled = jogo.historico.size > 1 && !app.ocupado) { Text("↶  Desfazer") }
                if (carta.faces.size > 1) OutlinedButton(onClick = vm::trocarFace,
                    enabled = lugar.ponto in carta.faces.getValue(lugar.face).viradas && !app.ocupado) { Text("Virar carta") }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Seta(Direcao.N, vm::andar)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Seta(Direcao.O, vm::andar)
                    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(6.dp).background(Suave, CircleShape))
                    }
                    Seta(Direcao.L, vm::andar)
                }
                Seta(Direcao.S, vm::andar)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
internal fun Seta(d: Direcao, andar: (Direcao) -> Unit) {
    val descricao = when (d) { Direcao.N -> "Cima"; Direcao.L -> "Direita"; Direcao.S -> "Baixo"; Direcao.O -> "Esquerda" }
    Box(Modifier.size(width = 54.dp, height = 48.dp).clip(RoundedCornerShape(12.dp))
        .background(Tinta).clickable(role = androidx.compose.ui.semantics.Role.Button) { andar(d) }
        .semantics { contentDescription = descricao }, contentAlignment = Alignment.Center) {
        Text(d.seta, color = Claro, fontSize = 24.sp)
    }
}
