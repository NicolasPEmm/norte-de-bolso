package br.edu.nortedebolso

import org.junit.Assert.*
import org.junit.Test
import java.util.ArrayDeque

class RegrasTest {
    private val cartas = javaClass.getResourceAsStream("/cartas.json")!!.bufferedReader().use { lerCartas(it.readText()) }
    private fun comecar(id: String) = EstadoJogo(cartas.single { it.id == id })

    @Test fun movimentoValidoMantemEstadoAnterior() {
        val antes = comecar("primeiro-traco")
        val depois = mover(antes, Direcao.L)
        assertEquals(Ponto.ler("B4"), depois.atual.lugar.ponto)
        assertEquals(1, antes.historico.size)
        assertEquals(2, depois.historico.size)
    }

    @Test fun portaBloqueadaExplicaOrientacaoSemMover() {
        val antes = mover(comecar("duas-portas"), Direcao.L)
        val depois = mover(antes, Direcao.L)
        assertEquals(antes.historico, depois.historico)
        assertTrue(depois.aviso.contains("para cima"))
    }

    @Test fun giroAbrePortaAntesFechada() {
        val centro = mover(mover(comecar("fecho-de-vento"), Direcao.L), Direcao.L)
        assertEquals(centro.atual, mover(centro, Direcao.L).atual)
        val girado = mover(centro, Direcao.N)
        assertEquals(Direcao.L, girado.atual.norte)
        val retorno = mover(girado, Direcao.O)
        val atravessou = mover(retorno, Direcao.S)
        assertEquals(Ponto.ler("D3"), atravessou.atual.lugar.ponto)
        assertEquals(centro.atual, desfazer(girado).atual)
    }

    @Test fun viradaEDesfazerMantemCasaEOrientacao() {
        val inicio = comecar("outro-lado")
        assertEquals(inicio, virar(inicio))
        val marco = mover(mover(inicio, Direcao.N), Direcao.L)
        val verso = virar(marco)
        assertEquals(Lugar.ler("B:C3"), verso.atual.lugar)
        assertEquals(marco.historico, desfazer(verso).historico)
    }

    @Test fun saidaExigeOrdemDosGiros() {
        var jogo = comecar("duas-marcas")
        repeat(4) { jogo = mover(jogo, Direcao.L) }
        assertEquals(jogo.carta.saida, jogo.atual.lugar)
        assertFalse(jogo.venceu)
        assertTrue(jogo.aviso.contains("sequência"))
    }

    @Test fun catalogoTemOrdemCasasValidasEPortaisCorrespondentes() {
        assertTrue(cartas.size >= 12)
        assertEquals(cartas.size, cartas.distinctBy { it.id }.size)
        assertTrue(cartas.map { it.nivel }.distinct().size >= 3)
        for (c in cartas) {
            assertTrue(c.inicio.ponto in c.faces.getValue(c.inicio.face).casas)
            assertTrue(c.saida.ponto in c.faces.getValue(c.saida.face).casas)
            for ((nome,f) in c.faces) {
                assertTrue(f.casas.containsAll(f.giros.keys + f.viradas))
                for (p in f.viradas) assertTrue(p in c.faces.getValue(if (nome == "A") "B" else "A").viradas)
            }
        }
    }

    @Test fun proximaCartaDependeDaAnteriorInclusiveNaMudancaDeNivel() {
        val inicio = EstadoApp(cartas)
        assertEquals(listOf(cartas.first()), cartas.filter(inicio::liberada))
        val outraDificuldade = cartas.indexOfFirst { it.nivel != cartas.first().nivel }
        val parcial = inicio.copy(concluidas = cartas.take(outraDificuldade).map { it.id }.toSet())
        assertTrue(parcial.liberada(cartas[outraDificuldade]))
        assertFalse(parcial.liberada(cartas[outraDificuldade + 1]))
    }

    @Test fun todasAsCartasTemSolucaoPelasRegrasReais() {
        for (c in cartas) {
            val fila = ArrayDeque<EstadoJogo>()
            val vistos = mutableSetOf<Triple<Lugar,Direcao,List<Direcao>>>()
            fila.add(EstadoJogo(c))
            var venceu = false
            while (fila.isNotEmpty()) {
                val e = fila.removeFirst()
                if (e.venceu) { venceu = true; break }
                if (!vistos.add(Triple(e.atual.lugar, e.atual.norte, e.ultimosGiros))) continue
                for (dir in Direcao.entries) fila.add(mover(e, dir))
                fila.add(virar(e))
            }
            assertTrue("Carta sem solução: ${c.nome}", venceu)
        }
    }
}
