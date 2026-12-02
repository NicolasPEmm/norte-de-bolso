package br.edu.nortedebolso

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
internal fun AtlasScreen(app: EstadoApp, abrir: (Carta) -> Unit, zerar: () -> Unit) {
    val grupos = app.cartas.groupBy { it.nivel }
    val proxima = app.cartas.firstOrNull { it.id !in app.concluidas } ?: app.cartas.last()
    var nivel by rememberSaveable(proxima.nivel) { mutableStateOf(proxima.nivel) }
    val cartas = grupos.getValue(nivel)
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(Tinta).padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Rotulo("Labirintos", Areia)
                Spacer(Modifier.weight(1f))
                Rosa(Modifier.size(38.dp))
            }
            Titulo("Norte de Bolso", 42, Claro)
            Spacer(Modifier.height(8.dp))
            Text("Guie o ponto até a bandeira.", color = Claro, fontSize = 16.sp)
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Rotulo("Cartas concluídas", Areia)
                Spacer(Modifier.weight(1f))
                Text("${app.concluidas.size} / ${app.cartas.size}", color = Claro, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                app.cartas.forEach { Box(Modifier.weight(1f).height(4.dp)
                    .background(if (it.id in app.concluidas) Coral else Color(0xFF52746A))) }
            }
        }
        Column(Modifier.padding(20.dp)) {
            Rotulo("Dificuldade")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                grupos.keys.forEachIndexed { i, nome ->
                    val ativo = nome == nivel
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                        .background(if (ativo) Tinta else Papel)
                        .border(1.dp, if (ativo) Tinta else Linha, RoundedCornerShape(8.dp))
                        .clickable { nivel = nome }.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                        Text("Nível ${i+1}", color = if (ativo) Claro else Tinta, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Titulo(nivel, 28)
            Text("Termine uma carta para liberar a próxima.", color = Suave, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            cartas.forEach { carta ->
                val livre = app.liberada(carta)
                val pronta = carta.id in app.concluidas
                Row(Modifier.fillMaxWidth().clickable(enabled = livre) { abrir(carta) }
                    .padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Mapa(remember(carta) { EstadoJogo(carta) }, Modifier.size(64.dp, 48.dp)
                        .clip(RoundedCornerShape(6.dp)).border(1.dp, Tinta, RoundedCornerShape(6.dp)), miniatura = true)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(carta.nome, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Tinta)
                        Text(if (pronta) "Concluída" else if (livre) "Disponível" else "Bloqueada", fontSize = 13.sp, color = Suave)
                    }
                    if (livre) Text(if (pronta) "✓" else "→", color = Verde, fontSize = 21.sp)
                }
                HorizontalDivider(color = Linha)
            }
            TextButton(onClick = zerar, enabled = app.concluidas.isNotEmpty()) { Text("Zerar progresso") }
        }
    }
}
