package br.edu.nortedebolso

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

enum class Direcao(val dx: Int, val dy: Int, val seta: String) {
    N(0, -1, "↑"), L(1, 0, "→"), S(0, 1, "↓"), O(-1, 0, "←");

    fun girada(quartos: Int) = entries[Math.floorMod(ordinal + quartos, 4)]
}

data class Ponto(val x: Int, val y: Int) {
    val nome get() = "${'A' + x}${y + 1}"
    fun vizinho(d: Direcao) = Ponto(x + d.dx, y + d.dy)

    companion object {
        fun ler(id: String): Ponto {
            require(id.matches(Regex("[A-E][1-5]"))) { "Casa inválida: $id" }
            return Ponto(id[0] - 'A', id[1] - '1')
        }
    }
}

data class Lugar(val face: String, val ponto: Ponto) {
    companion object {
        fun ler(s: String) = Lugar(s.substringBefore(':'), Ponto.ler(s.substringAfter(':')))
    }
}

data class Trecho(val a: Ponto, val b: Ponto) {
    fun une(p: Ponto, q: Ponto) = (a == p && b == q) || (a == q && b == p)
}

data class Face(
    val trilhas: List<Trecho>, val portas: Map<Trecho, Direcao>,
    val giros: Map<Ponto, Int>, val viradas: Set<Ponto>
) {
    val casas = trilhas.flatMap { listOf(it.a, it.b) }.toSet()
}

data class Carta(
    val id: String, val nivel: String, val nome: String, val inicio: Lugar,
    val saida: Lugar, val faces: Map<String, Face>, val sequencia: List<Direcao>
)

private fun JSONArray.textos() = (0 until length()).map(::getString)

private fun lerFace(json: JSONObject): Face {
    val trilhas = json.getJSONArray("trilhas").textos().flatMap { caminho ->
        caminho.trim().split(Regex("\\s+")).map(Ponto::ler).zipWithNext { a, b ->
            require(abs(a.x - b.x) + abs(a.y - b.y) == 1) { "Trilha descontínua" }
            Trecho(a, b)
        }
    }
    val portasJson = json.optJSONArray("portas") ?: JSONArray()
    val portas = (0 until portasJson.length()).associate { indice ->
        val p = portasJson.getJSONObject(indice)
        val a = Ponto.ler(p.getString("de"))
        val b = Ponto.ler(p.getString("ate"))
        trilhas.single { it.une(a, b) } to Direcao.valueOf(p.getString("seta"))
    }
    val girosJson = json.optJSONObject("giros") ?: JSONObject()
    val giros = girosJson.keys().asSequence().associate {
        Ponto.ler(it) to girosJson.getInt(it).also { v -> require(v == 1 || v == -1) }
    }
    val viradas = json.optJSONArray("virar")?.textos().orEmpty().map(Ponto::ler).toSet()
    return Face(trilhas, portas, giros, viradas)
}

fun lerCartas(texto: String): List<Carta> {
    val lista = JSONArray(texto)
    return (0 until lista.length()).map { i ->
        val j = lista.getJSONObject(i)
        val faces = j.getJSONObject("faces")
        Carta(j.getString("id"), j.getString("nivel"), j.getString("nome"),
            Lugar.ler(j.getString("inicio")), Lugar.ler(j.getString("saida")),
            faces.keys().asSequence().associateWith { lerFace(faces.getJSONObject(it)) },
            j.optJSONArray("sequencia")?.textos().orEmpty().map(Direcao::valueOf))
    }
}
