package br.edu.nortedebolso

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.runtime.remember
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

val Papel = Color(0xFFF8F5EB)
val Tinta = Color(0xFF163D36)
val Verde = Color(0xFF22564B)
val Suave = Color(0xFF516A5F)
val Linha = Color(0xFFD2D8C6)
val Areia = Color(0xFFF5D7A5)
val Coral = Color(0xFFFFA276)
val Claro = Color(0xFFF4F1D8)

@Composable
fun Mapa(
    jogo: EstadoJogo,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.43f),
    miniatura: Boolean = false,
    ampliado: Boolean = false
) {
    val (lugar, norte) = jogo.atual
    val face = jogo.carta.faces.getValue(lugar.face)
    val descricao = buildString {
        append("Face ${lugar.face}, casa ${lugar.ponto.nome}, norte ${norte.name}. ")
        for (d in Direcao.entries) {
            val q = lugar.ponto.vizinho(d.girada(-norte.ordinal))
            val t = face.trilhas.find { it.une(lugar.ponto, q) } ?: continue
            append("Caminho ${d.seta} para ${q.nome}. ")
            face.portas[t]?.let { append("Porta ${it.girada(norte.ordinal).seta}. ") }
        }
        if (lugar.ponto in face.viradas) append("Virada disponível.")
    }
    val terreno = jogo.carta.terreno()
    val curvas = remember(face) { face.trilhas.associateWith(::curva) }
    val semantica = if (miniatura) Modifier else Modifier.semantics { contentDescription = descricao }
    Canvas(modifier.clipToBounds().background(terreno.fundo).then(semantica)) {
        val xMin = face.casas.minOf { it.x }
        val xMax = face.casas.maxOf { it.x }
        val yMin = face.casas.minOf { it.y }
        val yMax = face.casas.maxOf { it.y }
        val margem = if (ampliado) 1.14f else 1.65f
        val largura = xMax - xMin + margem
        val altura = yMax - yMin + margem
        val deLado = norte.ordinal % 2 == 1
        val u = minOf(size.width / (if (deLado) altura else largura), size.height / (if (deLado) largura else altura))
        withTransform({
            translate(center.x, center.y)
            scale(u,u,Offset.Zero)
            rotate(norte.ordinal * 90f, Offset.Zero)
            translate(-(xMin + xMax) / 2f, -(yMin + yMax) / 2f)
        }) {
            paisagem(terreno, jogo.carta.id.hashCode() + lugar.face.hashCode(), face.trilhas)
            val camadas = listOf(
                .86f to terreno.sombra, .75f to Nanquim, .69f to terreno.borda, .54f to terreno.piso
            )
            for ((larguraTrilha, cor) in camadas) {
                for (caminho in curvas.values) {
                    drawPath(caminho, cor, style = Stroke(larguraTrilha, cap = StrokeCap.Round))
                }
            }
            jogo.historico.zipWithNext().forEach { (a,b) ->
                if (a.lugar.face == lugar.face && b.lugar.face == lugar.face) {
                    val t = face.trilhas.firstOrNull { it.une(a.lugar.ponto,b.lugar.ponto) }
                    if (t != null) drawPath(curvas.getValue(t), Color(0xFFAB5839),
                        style = Stroke(.064f, cap = StrokeCap.Round))
                }
            }
            face.casas.forEach { drawCircle(Color(0xFFA98E63), .044f, it.pos()) }
            // Os símbolos ficam legíveis na tela mesmo quando a carta está de lado.
            fun simbolo(p: Offset, conteudo: DrawScope.() -> Unit) {
                withTransform({ translate(p.x,p.y); rotate(-90f * norte.ordinal,Offset.Zero) }, conteudo)
            }
            face.portas.forEach { (t, seta) ->
                simbolo((t.a.pos()+t.b.pos())*.5f) {
                    val dir = seta.girada(norte.ordinal)
                    val bg = if (dir == Direcao.N) Color(0xFFF6F6DA) else Color(0xFFFFB787)
                    val box = Offset(-.19f,-.235f)
                    drawRoundRect(bg,box,Size(.38f,.47f),CornerRadius(.06f))
                    drawRoundRect(Nanquim,box,Size(.38f,.47f),CornerRadius(.06f),style=Stroke(.045f))
                    withTransform({ rotate(dir.ordinal * 90f,Offset.Zero) }) {
                        drawLine(Nanquim,Offset(0f,.13f),Offset(0f,-.12f),.05f,StrokeCap.Round)
                        drawLine(Nanquim,Offset(-.09f,-.026f),Offset(0f,-.12f),.05f,StrokeCap.Round)
                        drawLine(Nanquim,Offset(0f,-.12f),Offset(.09f,-.026f),.05f,StrokeCap.Round)
                    }
                }
            }
            face.giros.forEach { (p, giro) ->
                simbolo(p.pos()) {
                    drawCircle(Papel,.24f,Offset.Zero); drawCircle(Nanquim,.24f,Offset.Zero,style=Stroke(.04f))
                    glifo(if (giro == 1) "↻" else "↺", .40f)
                }
            }
            face.viradas.forEach { p ->
                simbolo(p.pos()) {
                    val placa = Path().apply { moveTo(0f,-.28f); lineTo(.28f,0f); lineTo(0f,.28f); lineTo(-.28f,0f); close() }
                    drawPath(placa, Papel); drawPath(placa,Nanquim,style=Stroke(.04f)); glifo("⇄",.34f)
                }
            }
            if (jogo.carta.saida.face == lugar.face) simbolo(jogo.carta.saida.ponto.pos()) {
                drawCircle(Nanquim,.092f,Offset.Zero)
                drawLine(Nanquim,Offset.Zero,Offset(0f,-.47f),.046f,StrokeCap.Round)
                val bandeira = Path().apply {
                    moveTo(0f,-.47f); quadraticTo(.13f,-.55f,.29f,-.46f)
                    lineTo(.23f,-.36f); lineTo(.29f,-.28f); quadraticTo(.12f,-.36f,0f,-.28f); close()
                }
                drawPath(bandeira,Color(0xFFDE704E)); drawPath(bandeira,Nanquim,style=Stroke(.03f))
            }
            val marca = lugar.ponto in face.viradas || lugar.ponto in face.giros || lugar == jogo.carta.saida
            simbolo(lugar.ponto.pos()) {
                val peao = if (marca) Offset(-.20f,.19f) else Offset.Zero
                drawCircle(Nanquim,.19f,peao); drawCircle(Papel,.15f,peao)
                drawCircle(Color(0xFFCA563A),.113f,peao)
            }
        }
    }
}

private fun Ponto.pos() = Offset(x.toFloat(), y.toFloat())

private fun curva(t: Trecho): Path {
    val a = t.a.pos()
    val b = t.b.pos()
    val delta = b-a
    val desvio = if ((t.a.x+t.a.y)%2 == 0) .095f else -.095f
    val normal = Offset(-delta.y,delta.x) * desvio
    val c1 = a + delta * .28f + normal
    val c2 = a + delta * .72f - normal
    return Path().apply { moveTo(a.x,a.y); cubicTo(c1.x,c1.y,c2.x,c2.y,b.x,b.y) }
}

private fun DrawScope.glifo(s: String, altura: Float) {
    // O Paint rasteriza em unidades de fonte; a transformação reduz o resultado até o tamanho da casa.
    withTransform({ scale(altura/100f,altura/100f,Offset.Zero) }) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Nanquim.toArgb()
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textSize = 100f
            textAlign = Paint.Align.CENTER
        }
        drawContext.canvas.nativeCanvas.drawText(s,0f,-(p.ascent()+p.descent())/2f,p)
    }
}
