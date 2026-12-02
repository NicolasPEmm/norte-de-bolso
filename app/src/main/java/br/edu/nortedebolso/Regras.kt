package br.edu.nortedebolso

data class Passo(val lugar: Lugar, val norte: Direcao, val girou: Boolean = false)
data class EstadoJogo(
    val carta: Carta,
    val historico: List<Passo> = listOf(Passo(carta.inicio, Direcao.N)),
    val aviso: String = ""
) {
    val atual get() = historico.last()
    val ultimosGiros get() = historico.filter { it.girou }.map { it.norte }.takeLast(carta.sequencia.size)
    val venceu get() = atual.lugar == carta.saida && ultimosGiros == carta.sequencia
}

private fun registrar(e: EstadoJogo, lugar: Lugar, giro: Int, mensagem: String): EstadoJogo {
    val passo = Passo(lugar, e.atual.norte.girada(giro), giro != 0)
    val novo = e.copy(historico = e.historico + passo, aviso = mensagem)
    return if (lugar == e.carta.saida && !novo.venceu) {
        novo.copy(aviso = "Falta a sequência da saída. Confira os últimos giros.")
    } else novo
}

// O comando vem da tela. A trilha e a seta da porta usam as coordenadas da carta.
fun mover(estado: EstadoJogo, direcao: Direcao): EstadoJogo {
    if (estado.venceu) return estado
    val (lugar, norte) = estado.atual
    val face = estado.carta.faces.getValue(lugar.face)
    val novoPonto = lugar.ponto.vizinho(direcao.girada(-norte.ordinal))
    val trecho = face.trilhas.find { it.une(lugar.ponto, novoPonto) }
        ?: return estado.copy(aviso = "A trilha termina aqui.")
    val seta = face.portas[trecho]?.girada(norte.ordinal)
    if (seta != null && seta != Direcao.N) {
        return estado.copy(aviso = "Porta fechada. A seta está ${seta.seta} e só abre apontando para cima ↑.")
    }
    val giro = face.giros[novoPonto] ?: 0
    val aviso = when {
        giro == 1 -> "A carta girou para a direita."
        giro == -1 -> "A carta girou para a esquerda."
        novoPonto in face.viradas -> "Você pode virar a carta aqui."
        else -> ""
    }
    return registrar(estado, Lugar(lugar.face, novoPonto), giro, aviso)
}

fun virar(estado: EstadoJogo): EstadoJogo {
    val lugar = estado.atual.lugar
    if (estado.venceu || lugar.ponto !in estado.carta.faces.getValue(lugar.face).viradas) return estado
    val outra = if (lugar.face == "A") "B" else "A"
    return registrar(estado, Lugar(outra, lugar.ponto), 0, "Você está na face $outra.")
}

fun desfazer(estado: EstadoJogo): EstadoJogo =
    if (estado.historico.size == 1) estado
    else estado.copy(historico = estado.historico.dropLast(1), aviso = "Último passo desfeito.")
