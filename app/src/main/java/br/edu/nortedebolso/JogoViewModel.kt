package br.edu.nortedebolso

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Context.banco by preferencesDataStore("progresso")
private val chave = stringSetPreferencesKey("concluidas")

data class EstadoApp(
    val cartas: List<Carta>, val concluidas: Set<String> = emptySet(),
    val jogo: EstadoJogo? = null, val ocupado: Boolean = true, val erro: String = ""
) {
    fun liberada(carta: Carta): Boolean {
        val i = cartas.indexOf(carta)
        return i == 0 || (i > 0 && cartas[i - 1].id in concluidas)
    }
}

class JogoViewModel(app: Application) : AndroidViewModel(app) {
    private val banco = app.banco
    private val dados = MutableStateFlow(EstadoApp(
        app.assets.open("cartas.json").bufferedReader().use { lerCartas(it.readText()) }
    ))
    val estado = dados.asStateFlow()

    init { carregar() }

    fun carregar() {
        viewModelScope.launch {
            try {
                val prontas = banco.data.first()[chave].orEmpty()
                dados.update { it.copy(concluidas = prontas, ocupado = false, erro = "") }
            } catch (e: java.io.IOException) {
                dados.update { it.copy(erro = "Falha ao ler o progresso.", ocupado = false) }
            }
        }
    }

    fun abrir(carta: Carta) = dados.update {
        if (!it.ocupado && it.liberada(carta)) it.copy(jogo = EstadoJogo(carta), erro = "") else it
    }
    fun atlas() = dados.update { if (it.ocupado) it else it.copy(jogo = null, erro = "") }
    fun andar(d: Direcao) = jogar { mover(it, d) }
    fun trocarFace() = jogar(::virar)
    fun voltarPasso() = jogar(::desfazer)

    private fun jogar(regra: (EstadoJogo) -> EstadoJogo) {
        val app = dados.value
        val antigo = app.jogo ?: return
        if (app.ocupado) return
        val novo = regra(antigo)
        if (!novo.venceu || novo.carta.id in app.concluidas) {
            dados.update { it.copy(jogo = novo, erro = "") }
            return
        }
        // Só anuncia a vitória depois de confirmar a gravação.
        gravar({ it + novo.carta.id }) { it.copy(jogo = novo) }
    }

    fun zerar() {
        if (!dados.value.ocupado) gravar({ emptySet() }) { it.copy(jogo = null) }
    }

    private fun gravar(mudar: (Set<String>) -> Set<String>, concluir: (EstadoApp) -> EstadoApp) {
        dados.update { it.copy(ocupado = true) }
        viewModelScope.launch {
            try {
                val salvas = banco.edit { it[chave] = mudar(it[chave].orEmpty()) }[chave].orEmpty()
                dados.update { concluir(it).copy(concluidas = salvas, ocupado = false, erro = "") }
            } catch (e: java.io.IOException) {
                dados.update { it.copy(ocupado = false, erro = "Falha ao salvar. Tente a ação novamente.") }
            }
        }
    }
}
