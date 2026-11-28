package com.example.app_gruposopa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.Curso
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.navigation.AppScreen
import com.example.app_gruposopa.ui.components.BarraNavegacionInferior
import com.example.app_gruposopa.ui.components.PantallaCargando
import com.example.app_gruposopa.ui.components.PantallaError
import com.example.app_gruposopa.ui.theme.*
import com.example.app_gruposopa.ui.utils.esPantallaAncha
import com.example.app_gruposopa.ui.viewmodels.CursosViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

// Vista 6 - Cursos (Escuela Única)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursosScreen(
    viewModel: CursosViewModel = viewModel(),
    cursoParaAbrir: String? = null,
    onCursoAbierto: () -> Unit = {},
    onModuloClick: (String) -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val videosVistosState = viewModel.videosVistos.collectAsState()
    val cursos by viewModel.cursos.collectAsState()
    val estado by viewModel.estado.collectAsState()
    val ancha = esPantallaAncha()
    val cursosExpandidos by viewModel.cursosExpandidos.collectAsState()
    val scrollState = rememberScrollState()
    // Dónde está cada tarjeta, para poder bajar hasta un curso
    val posiciones = remember { mutableStateMapOf<String, Int>() }

    // Cada vez que se entra se piden los datos al servidor. Si no responde, se muestra el error
    LaunchedEffect(Unit) {
        viewModel.reintentar()
    }

    // Si se llegó desde "Ver curso", se abre ese curso y se baja hasta él
    LaunchedEffect(cursoParaAbrir) {
        val id = cursoParaAbrir ?: return@LaunchedEffect
        viewModel.expandir(id)
        val y = snapshotFlow { posiciones[id] }.filterNotNull().first()
        scrollState.animateScrollTo(y)
        onCursoAbierto()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Escuela Única",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Blanco
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VerdeFondo
                )
            )
        },
        bottomBar = {
            BarraNavegacionInferior(
                rutaActual = AppScreen.Cursos.route,
                onNavegar = onNavigateTab
            )
        }
    ) { innerPadding ->
        // Todavía no llegan los cursos del servidor: la ruedita o el error
        if (cursos.isEmpty() && estado !is EstadoCarga.Listo) {
            val estadoActual = estado
            if (estadoActual is EstadoCarga.Error) {
                PantallaError(estadoActual.mensaje, viewModel::reintentar, Modifier.padding(innerPadding))
            } else {
                PantallaCargando("Cargando cursos...", Modifier.padding(innerPadding))
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(GrisFondoSuave)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Blanco),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Formación Profesional",
                        color = VerdeLetras,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Formación profesional con la excelencia de lo Hecho en Italia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NegroLetra.suave(0.8f)
                    )
                }
            }

            Text(
                text = "Cursos disponibles (${cursos.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = VerdeLetras,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            )

            // Lista de cursos
            // En pantalla ancha, dos cursos por fila
            cursos.chunked(if (ancha) 2 else 1).forEach { fila ->
                // Misma altura en la fila, salvo que haya un curso abierto: si no, el otro se estira
                val igualarAltura = ancha && fila.none { cursosExpandidos.contains(it.id) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (igualarAltura) Modifier.height(IntrinsicSize.Min) else Modifier)
                        // Se guarda dónde queda la fila, para poder bajar hasta un curso
                        .onGloballyPositioned { coord ->
                            fila.forEach { posiciones[it.id] = coord.positionInParent().y.toInt() }
                        },
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    fila.forEach { curso ->
                        TarjetaCurso(
                            curso = curso,
                            modulos = viewModel.obtenerModulos(curso),
                            videosVistosState = videosVistosState,
                            expandido = cursosExpandidos.contains(curso.id),
                            onToggle = { viewModel.toggleExpandido(curso.id) },
                            onModuloClick = onModuloClick,
                            igualarAltura = igualarAltura,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (fila.size == 1 && ancha) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// Tarjeta de un curso con su progreso al tocarla muestra los módulos
@Composable
private fun TarjetaCurso(
    curso: Curso,
    modulos: List<ContenidoMasterMartini>,
    videosVistosState: State<Set<String>>,
    expandido: Boolean,
    onToggle: () -> Unit,
    onModuloClick: (String) -> Unit,
    igualarAltura: Boolean = false,
    modifier: Modifier = Modifier
) {
    val altoCompleto = if (igualarAltura) Modifier.fillMaxHeight() else Modifier
    val totales = curso.videoIds.size
    // derivedStateOf: solo se recalcula si cambian los vistos
    val completados by remember(curso.id) {
        derivedStateOf { curso.videoIds.count { videosVistosState.value.contains(it) } }
    }
    val progreso = if (totales > 0) completados.toFloat() / totales else 0f
    // Barra animada
    val progresoAnimado by animateFloatAsState(
        targetValue = progreso,
        animationSpec = tween(600),
        label = "progreso"
    )
    val estado = when {
        completados == 0 -> "Sin iniciar"
        completados >= totales -> "Completado"
        else -> "En curso"
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(altoCompleto)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(altoCompleto)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Título, estado y flecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = curso.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NegroLetra,
                    modifier = Modifier.weight(1f)
                )

                // Estado del curso
                val (colorFondo, colorTexto) = when (estado) {
                    "Completado" -> Pair(VerdeFondo.copy(alpha = 0.12f), VerdeLetras)
                    "En curso" -> Pair(Dorado.copy(alpha = 0.18f), DoradoTexto)
                    else -> Pair(GrisFondoSuave, NegroLetra.suave(0.6f))
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = colorFondo
                ) {
                    Text(
                        text = estado,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorTexto,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expandido) "Colapsar módulos" else "Ver módulos",
                    tint = NegroLetra.suave(0.5f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = curso.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = NegroLetra.suave(0.75f),
                // Ocupa lo que sobra, así la barra de progreso queda abajo en las dos tarjetas
                modifier = if (igualarAltura) Modifier.weight(1f) else Modifier
            )

            // Módulos y completados
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (totales == 1) "1 módulo" else "$totales módulos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NegroLetra.suave(0.65f)
                )
                Text(
                    text = if (totales == 1) "$completados de 1 completado" else "$completados de $totales completados",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = NegroLetra.suave(0.7f)
                )
            }

            LinearProgressIndicator(
                progress = { progresoAnimado },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = DoradoSobreClaro,
                trackColor = GrisFondoSuave
            )

            // Módulos expandidos
            AnimatedVisibility(
                visible = expandido,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = GrisFondoSuave)

                    Text(
                        text = "Módulos del curso (toca para ver):",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VerdeLetras
                    )

                    modulos.forEachIndexed { index, modulo ->
                        val visto = videosVistosState.value.contains(modulo.id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onModuloClick(modulo.id) },
                            color = if (visto) VerdeFondo.copy(alpha = 0.05f) else GrisFondoSuave
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (visto) Icons.Default.CheckCircle else Icons.Outlined.PlayCircleOutline,
                                        contentDescription = if (visto) "Módulo visto" else "Módulo pendiente",
                                        tint = if (visto) VerdeLetras else DoradoSobreClaro,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${index + 1}. ${modulo.titulo}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (visto) FontWeight.SemiBold else FontWeight.Normal,
                                            color = NegroLetra
                                        )
                                        Text(
                                            text = "Insumo: ${modulo.producto}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NegroLetra.suave(0.6f)
                                        )
                                    }
                                }
                                Text(
                                    text = modulo.duracion,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NegroLetra.suave(0.6f),
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Vista 6 - Cursos Compacta", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
fun CursosScreenPreview() {
    App_GrupoSoPaTheme {
        CursosScreen()
    }
}
