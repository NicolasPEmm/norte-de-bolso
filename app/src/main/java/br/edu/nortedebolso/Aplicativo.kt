package br.edu.nortedebolso

import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
internal fun Aplicativo(vm: JogoViewModel, janela: android.view.Window) {
    val app by vm.estado.collectAsStateWithLifecycle()
    val jogo = app.jogo
    var dialogo by rememberSaveable { mutableStateOf("") }
    var ampliado by rememberSaveable(jogo?.carta?.id) { mutableStateOf(false) }
    val telaCheia = ampliado && jogo != null && !jogo.venceu
    BackHandler(jogo != null && dialogo.isEmpty()) {
        if (telaCheia) ampliado = false else vm.atlas()
    }
    Box(Modifier.fillMaxSize().background(Papel).windowInsetsPadding(
        if (telaCheia) WindowInsets.displayCutout else WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter) {
        if (app.ocupado && jogo == null) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        } else if (jogo == null) {
            AtlasScreen(app, vm::abrir) { dialogo = "zerar" }
        } else if (jogo.venceu) {
            ResultadoScreen(app, jogo, vm)
        } else {
            if (telaCheia) {
                PartidaAmpliada(janela, jogo, vm, { ampliado = false }, { dialogo = "rastro" })
            } else {
                PartidaScreen(app, jogo, vm, { ampliado = true }, { dialogo = "rastro" })
            }
        }
    }
    if (dialogo == "zerar") AlertDialog(onDismissRequest = { dialogo = "" },
        title = { Text("Zerar o atlas?") },
        text = { Text("As cartas concluídas serão apagadas e apenas a primeira ficará liberada.") },
        confirmButton = { TextButton(onClick = { dialogo = ""; vm.zerar() }) { Text("Zerar progresso") } },
        dismissButton = { TextButton(onClick = { dialogo = "" }) { Text("Cancelar") } })
    if (dialogo == "rastro" && jogo != null) RastroDialog(jogo) { dialogo = "" }
    if (app.erro.isNotEmpty()) AlertDialog(onDismissRequest = {},
        title = { Text("Progresso local") }, text = { Text(app.erro) },
        confirmButton = { TextButton(onClick = vm::carregar) { Text("Recarregar") } })
}
