package com.example.app_gruposopa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.ui.components.IconoValidacion
import com.example.app_gruposopa.ui.theme.*
import com.example.app_gruposopa.ui.viewmodels.FormularioCursoViewModel
import com.example.app_gruposopa.ui.viewmodels.FormularioEventoViewModel
import com.example.app_gruposopa.ui.viewmodels.FormularioVideoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Formularios de Administración. Se abren a pantalla completa encima de la lista

@Composable
fun FormularioVideoDialogo(
    viewModel: FormularioVideoViewModel,
    categorias: List<String>,
    onCerrar: () -> Unit,
    onGuardado: (String) -> Unit
) {
    val datos by viewModel.formulario.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val errorServidor by viewModel.errorServidor.collectAsState()
    val guardado by viewModel.guardado.collectAsState()

    LaunchedEffect(guardado) {
        guardado?.let {
            onGuardado(it)
            viewModel.guardadoAtendido()
        }
    }

    FormularioPantallaCompleta(
        titulo = if (datos.id == null) "Agregar video" else "Editar video",
        cargando = cargando,
        errorServidor = errorServidor,
        onCerrar = onCerrar,
        onGuardar = viewModel::guardar
    ) {
        CampoFormulario(
            valor = datos.link,
            onCambio = viewModel::onLinkChange,
            etiqueta = "Link de YouTube",
            error = datos.errores["youtubeVideoId"],
            ayuda = "Ej: https://youtu.be/... o youtube.com/shorts/...",
            teclado = KeyboardType.Uri
        )
        // Miniatura del video, para confirmar que es el correcto
        datos.youtubeId?.let { id ->
            AsyncImage(
                model = "https://img.youtube.com/vi/$id/hqdefault.jpg",
                contentDescription = "Miniatura del video",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GrisFondoSuave)
            )
        }
        CampoFormulario(datos.titulo, viewModel::onTituloChange, "Título", datos.errores["titulo"])
        CampoFormulario(datos.producto, viewModel::onProductoChange, "Insumo (producto)", datos.errores["producto"])
        CampoFormulario(
            valor = datos.descripcion,
            onCambio = viewModel::onDescripcionChange,
            etiqueta = "Descripción (opcional)",
            error = datos.errores["descripcion"],
            ayuda = "Si la dejas vacía queda \"Video con\" y el insumo",
            unaLinea = false
        )
        CampoFormulario(
            valor = datos.duracion,
            onCambio = viewModel::onDuracionChange,
            etiqueta = "Duración (m:ss)",
            error = datos.errores["duracion"],
            ayuda = "Ej: 1:16",
            teclado = KeyboardType.Number
        )
        SelectorOpciones(
            titulo = "Categoría",
            opciones = categorias.map { it to it },
            seleccion = datos.categoria,
            error = datos.errores["categoria"],
            onElegir = viewModel::onCategoriaChange
        )
        SelectorOpciones(
            titulo = "Tipo",
            opciones = listOf("RECETA" to "Receta", "TECNICA" to "Técnica"),
            seleccion = datos.tipo,
            error = datos.errores["tipo"],
            onElegir = viewModel::onTipoChange
        )
    }
}

@Composable
fun FormularioCursoDialogo(
    viewModel: FormularioCursoViewModel,
    categorias: List<String>,
    videos: List<VideoDTO>,
    onCerrar: () -> Unit,
    onGuardado: (String) -> Unit
) {
    val datos by viewModel.formulario.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val errorServidor by viewModel.errorServidor.collectAsState()
    val guardado by viewModel.guardado.collectAsState()
    val videosPorId = remember(videos) { videos.associateBy { it.id } }

    LaunchedEffect(guardado) {
        guardado?.let {
            onGuardado(it)
            viewModel.guardadoAtendido()
        }
    }

    FormularioPantallaCompleta(
        titulo = if (datos.id == null) "Agregar curso" else "Editar curso",
        cargando = cargando,
        errorServidor = errorServidor,
        onCerrar = onCerrar,
        onGuardar = viewModel::guardar
    ) {
        CampoFormulario(datos.titulo, viewModel::onTituloChange, "Título", datos.errores["titulo"])
        CampoFormulario(
            valor = datos.descripcion,
            onCambio = viewModel::onDescripcionChange,
            etiqueta = "Descripción",
            error = datos.errores["descripcion"],
            unaLinea = false
        )
        SelectorOpciones(
            titulo = "Categoría",
            opciones = categorias.map { it to it },
            seleccion = datos.categoria,
            error = datos.errores["categoria"],
            onElegir = viewModel::onCategoriaChange
        )

        // Videos elegidos, en el orden en que se van a ver
        TituloSeccion("Videos del curso, en orden (${datos.videoIds.size})")
        datos.errores["videoIds"]?.let { TextoError(it) }
        datos.videoIds.forEachIndexed { posicion, videoId ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${posicion + 1}. ${videosPorId[videoId]?.titulo ?: videoId}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NegroLetra,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.moverVideo(videoId, -1) }, enabled = posicion > 0) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Subir")
                }
                IconButton(onClick = { viewModel.moverVideo(videoId, 1) }, enabled = posicion < datos.videoIds.lastIndex) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Bajar")
                }
                IconButton(onClick = { viewModel.alternarVideo(videoId) }) {
                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Sacar del curso", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // El resto de los videos, para agregarlos al final
        TituloSeccion("Agregar videos")
        videos.filter { it.id !in datos.videoIds }.forEach { video ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.alternarVideo(video.id) }
            ) {
                Checkbox(
                    checked = false,
                    onCheckedChange = { viewModel.alternarVideo(video.id) },
                    colors = CheckboxDefaults.colors(checkedColor = VerdeFondo)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(video.titulo, style = MaterialTheme.typography.bodyMedium, color = NegroLetra)
                    Text(video.categoria, style = MaterialTheme.typography.bodySmall, color = NegroLetra.suave(0.7f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioEventoDialogo(
    viewModel: FormularioEventoViewModel,
    onCerrar: () -> Unit,
    onGuardado: (String) -> Unit
) {
    val datos by viewModel.formulario.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val errorServidor by viewModel.errorServidor.collectAsState()
    val guardado by viewModel.guardado.collectAsState()
    var mostrarCalendario by remember { mutableStateOf(false) }

    LaunchedEffect(guardado) {
        guardado?.let {
            onGuardado(it)
            viewModel.guardadoAtendido()
        }
    }

    FormularioPantallaCompleta(
        titulo = if (datos.id == null) "Agregar evento" else "Editar evento",
        cargando = cargando,
        errorServidor = errorServidor,
        onCerrar = onCerrar,
        onGuardar = viewModel::guardar
    ) {
        CampoFormulario(datos.titulo, viewModel::onTituloChange, "Título", datos.errores["titulo"])
        CampoFormulario(
            valor = datos.detalle,
            onCambio = viewModel::onDetalleChange,
            etiqueta = "Detalle",
            error = datos.errores["detalle"],
            ayuda = "Ej: Lunes 15 de diciembre, 10:00 hrs. Sala Master Martini",
            unaLinea = false
        )

        // La fecha no se escribe: al tocar el campo se abre el calendario
        Box {
            CampoFormulario(
                valor = fechaParaMostrar(datos.fecha),
                onCambio = {},
                etiqueta = "Fecha",
                error = datos.errores["fecha"],
                soloLectura = true,
                iconoFinal = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = VerdeLetras) }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClickLabel = "Elegir fecha") { mostrarCalendario = true }
                    // Para el lector de pantalla, que si no lee esta capa vacía
                    .semantics {
                        contentDescription = if (datos.fecha.isEmpty()) "Fecha, sin elegir" else "Fecha: ${fechaParaMostrar(datos.fecha)}"
                    }
            )
        }

        CampoFormulario(
            valor = datos.cupos,
            onCambio = viewModel::onCuposChange,
            etiqueta = "Cupos",
            error = datos.errores["cupos"],
            ayuda = when (datos.inscritos) {
                0 -> null
                1 -> "Hay 1 inscrito"
                else -> "Hay ${datos.inscritos} inscritos"
            },
            teclado = KeyboardType.Number
        )
    }

    if (mostrarCalendario) {
        // Los días pasados salen apagados y no se pueden tocar.
        // Al editar se deja la fecha que ya tenía, igual que en la validación del ViewModel
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val estadoCalendario = rememberDatePickerState(
            initialSelectedDateMillis = fechaAMilis(datos.fecha),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val fecha = milisAFecha(utcTimeMillis)
                    return fecha >= hoy || fecha == datos.fechaOriginal
                }

                override fun isSelectableYear(year: Int): Boolean = year >= hoy.take(4).toInt()
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoCalendario.selectedDateMillis?.let { viewModel.onFechaChange(milisAFecha(it)) }
                    mostrarCalendario = false
                }) { Text("Aceptar", color = VerdeLetras) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar", color = VerdeLetras) }
            }
        ) {
            DatePicker(state = estadoCalendario)
        }
    }
}

// El calendario trabaja en milisegundos en hora UTC. Si se usara la hora de Chile
// la fecha quedaría un día antes
private fun formatoUtc() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun milisAFecha(milis: Long): String = formatoUtc().format(Date(milis))

private fun fechaAMilis(fecha: String): Long? = try {
    formatoUtc().parse(fecha)?.time
} catch (_: Exception) {
    null
}

// "2026-12-15" se muestra como "15-12-2026"
fun fechaParaMostrar(fecha: String): String = fecha.split("-").reversed().joinToString("-")

// Partes que comparten los tres formularios

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioPantallaCompleta(
    titulo: String,
    cargando: Boolean,
    errorServidor: String?,
    onCerrar: () -> Unit,
    onGuardar: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = GrisFondoSuave,
            topBar = {
                TopAppBar(
                    title = {
                        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Blanco)
                    },
                    navigationIcon = {
                        IconButton(onClick = onCerrar) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar sin guardar", tint = Blanco)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeFondo)
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    contenido()

                    // Aviso del servidor (dato rechazado, sin conexión...)
                    AnimatedVisibility(visible = errorServidor != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(
                                    text = errorServidor.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onGuardar,
                        enabled = !cargando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeFondo,
                            disabledContainerColor = VerdeFondo.copy(alpha = 0.7f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(color = Blanco, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(if (cargando) "Guardando..." else "Guardar", color = Blanco, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Campo de texto con el ícono de validación, igual que en Ingreso
@Composable
private fun CampoFormulario(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    ayuda: String? = null,
    unaLinea: Boolean = true,
    soloLectura: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    iconoFinal: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        trailingIcon = {
            // Con dos íconos (ej: error y calendario) se separan entre ellos y del borde
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = if (iconoFinal != null) Modifier.padding(end = 12.dp) else Modifier
            ) {
                IconoValidacion(error, valor)
                iconoFinal?.invoke()
            }
        },
        isError = error != null,
        // Si hay error se muestra el error, si no la ayuda
        supportingText = (error ?: ayuda)?.let { texto -> { Text(texto) } },
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else 2,
        readOnly = soloLectura,
        // En el link no se corrige nada, si no el teclado cambia letras
        keyboardOptions = KeyboardOptions(keyboardType = teclado, autoCorrectEnabled = teclado != KeyboardType.Uri),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VerdeFondo, focusedLabelColor = VerdeLetras),
        modifier = Modifier.fillMaxWidth()
    )
}

// Elegir una opción con chips, como en Perfil de negocio. opciones = valor que se guarda to texto que se ve
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorOpciones(
    titulo: String,
    opciones: List<Pair<String, String>>,
    seleccion: String,
    error: String?,
    onElegir: (String) -> Unit
) {
    Column {
        TituloSeccion(titulo)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { (valor, texto) ->
                FilterChip(
                    selected = seleccion == valor,
                    onClick = { onElegir(valor) },
                    label = { Text(texto) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeFondo,
                        selectedLabelColor = Blanco
                    )
                )
            }
        }
        error?.let { TextoError(it) }
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = DoradoTexto,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun TextoError(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}
