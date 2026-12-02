package br.edu.nortedebolso

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
internal fun RastroDialog(jogo: EstadoJogo, fechar: () -> Unit) {
    AlertDialog(onDismissRequest = fechar, title = { Titulo("Rastro do percurso", 25) },
        text = {
            androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max = 350.dp)) {
                items(jogo.historico.size) { i ->
                    val p = jogo.historico[i]
                    val antes = jogo.historico.getOrNull(i-1)
                    val acao = when {
                        antes == null -> "Partida"
                        antes.lugar.face != p.lugar.face -> "Virada"
                        p.girou -> "Giro"
                        else -> "Passo"
                    }
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Text("%02d  %s  ·  %s".format(i, acao, p.lugar.ponto.nome), fontWeight = FontWeight.Bold)
                        Text("Face ${p.lugar.face}   ·   Norte ${p.norte.seta}", color = Suave)
                    }
                    HorizontalDivider(color = Linha)
                }
            }
        }, confirmButton = { TextButton(onClick = fechar) { Text("Fechar") } })
}
