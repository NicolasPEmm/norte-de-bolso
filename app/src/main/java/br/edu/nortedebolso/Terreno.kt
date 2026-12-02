package br.edu.nortedebolso

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.random.Random

enum class Terreno(val nome: String, val fundo: Color, val sombra: Color, val borda: Color, val piso: Color) {
    COSTA("Costa", Color(0xFF85CBCD), Color(0xFF5FAFB7), Color(0xFFDAA765), Color(0xFFFFE7AD)),
    BOSQUE("Bosque", Color(0xFF96B88B), Color(0xFF608C70), Color(0xFFC09368), Color(0xFFFFE2AF)),
    SERRA("Serra", Color(0xFFADBAD0), Color(0xFF788DAA), Color(0xFFB19989), Color(0xFFF3DDBE))
}

fun Carta.terreno() = when (nivel) {
    "Travessias" -> Terreno.BOSQUE
    "Rosa dos ventos" -> Terreno.SERRA
    else -> Terreno.COSTA
}

val Nanquim = Color(0xFF283D37)

// Silhuetas autorais. A mesma face conserva a paisagem ao girar e ao desfazer.
private fun DrawScope.ilhota() {
    val ilha = Path().apply {
        moveTo(-.53f,.14f); cubicTo(-.60f,.01f,-.26f,-.10f,-.13f,-.13f)
        cubicTo(.13f,-.24f,.44f,-.08f,.50f,.04f)
        cubicTo(.59f,.21f,.26f,.29f,-.02f,.26f)
        cubicTo(-.25f,.26f,-.47f,.24f,-.53f,.14f); close()
    }
    drawPath(ilha, Color(0xFFB9D79B))
    drawPath(ilha, Nanquim, style = Stroke(.026f))
    val tronco = Path().apply { moveTo(-.03f,.12f); quadraticTo(.07f,-.12f,.03f,-.36f) }
    drawPath(tronco, Nanquim, style = Stroke(.061f, cap = StrokeCap.Round))
    val folhas = Path().apply {
        moveTo(.03f,-.35f); quadraticTo(-.21f,-.64f,-.33f,-.39f); quadraticTo(-.19f,-.45f,.01f,-.32f)
        quadraticTo(-.29f,-.42f,-.32f,-.18f); quadraticTo(-.15f,-.30f,.02f,-.29f)
        quadraticTo(.19f,-.42f,.39f,-.22f); quadraticTo(.39f,-.49f,.11f,-.40f)
        quadraticTo(.26f,-.53f,.34f,-.49f); quadraticTo(.20f,-.67f,.03f,-.35f); close()
    }
    drawPath(folhas, Color(0xFF538568)); drawPath(folhas, Nanquim, style = Stroke(.024f))
}

private fun DrawScope.pinheiro() {
    val arvore = Path().apply {
        moveTo(0f,-.61f); lineTo(.19f,-.27f); lineTo(.11f,-.27f); lineTo(.29f,.01f)
        lineTo(.18f,-.01f); lineTo(.37f,.27f); quadraticTo(.02f,.38f,-.34f,.24f)
        lineTo(-.17f,-.03f); lineTo(-.27f,-.01f); lineTo(-.10f,-.28f); lineTo(-.17f,-.26f); close()
    }
    drawLine(Nanquim, Offset(.01f,.24f), Offset(.01f,.44f), .08f)
    drawPath(arvore, Color(0xFF59886B)); drawPath(arvore, Nanquim, style = Stroke(.036f))
    drawLine(Color(0xFF96BA89),Offset(-.09f,.12f),Offset(-.01f,.01f),.035f)
}

private fun DrawScope.pico() {
    val rocha = Path().apply {
        moveTo(-.45f,.25f); lineTo(-.07f,-.46f); quadraticTo(-.03f,-.53f,.02f,-.44f)
        lineTo(.42f,.25f); quadraticTo(.06f,.33f,-.45f,.25f); close()
    }
    drawPath(rocha,Color(0xFFCCD6DA))
    val sombra = Path().apply {
        moveTo(-.05f,-.44f); lineTo(.42f,.25f); lineTo(.04f,.25f)
        lineTo(.09f,.09f); lineTo(-.01f,-.08f); close()
    }
    drawPath(sombra,Color(0xFF869DAE)); drawPath(rocha,Nanquim,style = Stroke(.03f))
}

// O terreno fica atrás da trilha e não acrescenta passagens ao grafo.
fun DrawScope.paisagem(tipo: Terreno, semente: Int, trilhas: List<Trecho>) {
    for (linha in -4..8) for (coluna in -4..8) {
        val sorte = Random(semente + linha * 92821 + coluna * 7577)
        val x = coluna + sorte.nextFloat() * .64f
        val y = linha + sorte.nextFloat() * .65f
        if (sorte.nextFloat() < .29f) {
            // Reserva espaço em torno do corredor para a árvore ou montanha inteira.
            val pertoDaTrilha = trilhas.any { t ->
                val dx = x - x.coerceIn(minOf(t.a.x,t.b.x).toFloat(), maxOf(t.a.x,t.b.x).toFloat())
                val dy = y - y.coerceIn(minOf(t.a.y,t.b.y).toFloat(), maxOf(t.a.y,t.b.y).toFloat())
                dx*dx + dy*dy < .68f*.68f
            }
            if (pertoDaTrilha) continue
            val escala = .43f + sorte.nextFloat() * .32f
            withTransform({ translate(x,y); scale(escala,escala,Offset.Zero) }) {
                when(tipo) {
                    Terreno.COSTA -> ilhota()
                    Terreno.BOSQUE -> pinheiro()
                    Terreno.SERRA -> pico()
                }
            }
        } else {
            val traco = Path().apply {
                moveTo(x-.13f,y); quadraticTo(x-.07f,y+.06f,x,y); quadraticTo(x+.05f,y+.04f,x+.13f,y-.01f)
            }
            drawPath(traco,tipo.sombra,style=Stroke(.023f,cap=StrokeCap.Round))
        }
    }
}
