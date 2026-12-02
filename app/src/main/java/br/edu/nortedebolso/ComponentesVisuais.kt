package br.edu.nortedebolso

import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
internal fun Rotulo(s: String, cor: Color = Suave) {
    Text(s.uppercase(), color = cor, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
        letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
}

@Composable
internal fun Titulo(s: String, tamanho: Int = 32, cor: Color = Tinta) {
    Text(s, color = cor, fontFamily = FontFamily.Serif, fontSize = tamanho.sp,
        lineHeight = (tamanho + 4).sp, fontWeight = FontWeight.Medium)
}

@Composable
internal fun Rosa(modifier: Modifier) {
    val tinta = Areia
    Canvas(modifier) {
        val r = size.minDimension * .43f
        drawCircle(tinta, r, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        val ponta = androidx.compose.ui.geometry.Offset(r * .54f, -r * .82f)
        val asa = androidx.compose.ui.geometry.Offset(r * .23f, r * .15f)
        fun metade(a: androidx.compose.ui.geometry.Offset, cor: Color) {
            drawPath(androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x+a.x, center.y+a.y)
                lineTo(center.x+asa.x, center.y+asa.y)
                lineTo(center.x-asa.x, center.y-asa.y); close()
            }, cor)
        }
        metade(ponta, Coral); metade(-ponta, Claro)
    }
}
