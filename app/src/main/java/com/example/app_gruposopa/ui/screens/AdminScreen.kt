package com.example.app_gruposopa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.app_gruposopa.data.remote.dto.CursoDTO
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.ui.components.PantallaCargando
import com.example.app_gruposopa.ui.components.PantallaError
import com.example.app_gruposopa.ui.theme.*
import com.example.app_gruposopa.ui.viewmodels.AdminViewModel
import com.example.app_gruposopa.ui.viewmodels.FormularioCursoViewModel
import com.example.app_gruposopa.ui.viewmodels.FormularioEventoViewModel
import com.example.app_gruposopa.ui.viewmodels.FormularioVideoViewModel
import com.example.app_gruposopa.ui.viewmodels.PestanaAdmin

// Lo que pregunta el diálogo antes de borrar o cambiar algo
private data class Confirmacion(
    val titulo: String,
    val texto: String,
    val boton: String,
    val accion: () -> Unit
)

// Administración (solo cuentas ADMIN): videos, cursos, eventos y usuarios.
// Todo se lee y se guarda en el servidor
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onVolverClick: () -> Unit,
    viewModel: AdminViewModel = viewModel(),
    formularioVideo: FormularioVideoViewModel = viewModel(),
    formularioCurso: FormularioCursoViewModel = viewModel(),
    formularioEvento: FormularioEventoViewModel = viewModel()
) {
    val pestana by viewModel.pestana.collectAsState()
    val estado by viewModel.estado.collectAsState()
    val videos by viewModel.videos.collectAsState()
    val cursos by viewModel.cursos.collectAsState()
    val eventos by viewModel.eventos.collectAsState()
    val usuarios by viewModel.usuarios.collectAsState()
    val miUsuarioId by viewModel.miUsuarioId.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val inscritos by viewModel.inscritos.collectAsState()
    // Las categorías vienen del servidor, son las mismas de los filtros de Inicio
    val categorias by ContenidosRepository.instance.categorias.collectAsState()

    // Qué formulario está abierto y qué hay que confirmar (null = nada)
    var formularioAbierto by remember { mutableStateOf<PestanaAdmin?>(null) }
    var confirmacion by remember { mutableStateOf<Confirmacion?>(null) }
    val avisos = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            avisos.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    // Abre el formulario vacío (agregar) o con los datos de lo que se va a editar
    fun abrirVideo(video: VideoDTO?) { formularioVideo.abrir(video); formularioAbierto = PestanaAdmin.VIDEOS }
    fun abrirCurso(curso: CursoDTO?) { formularioCurso.abrir(curso); formularioAbierto = PestanaAdmin.CURSOS }
    fun abrirEvento(evento: EventoDTO?) { formularioEvento.abrir(evento); formularioAbierto = PestanaAdmin.EVENTOS }

    val alGuardar: (String) -> Unit = { texto ->
        formularioAbierto = null
        viewModel.cambioGuardado(texto)
    }

    Scaffold(
        containerColor = GrisFondoSuave,
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text("Administración", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Blanco)
                    },
                    navigationIcon = {
                        IconButton(onClick = onVolverClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Blanco)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeFondo)
                )
                TabRow(selectedTabIndex = pestana.ordinal, containerColor = Blanco, contentColor = VerdeLetras) {
                    PestanaAdmin.entries.forEach { opcion ->
                        Tab(
                            selected = pestana == opcion,
                            onClick = { viewModel.cambiarPestana(opcion) },
                            text = { Text(opcion.titulo, fontWeight = FontWeight.Bold, maxLines = 1) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // Usuarios no tiene Agregar: las cuentas se crean al registrarse
            if (pestana != PestanaAdmin.USUARIOS && estado is EstadoCarga.Listo) {
                ExtendedFloatingActionButton(
                    onClick = {
                        when (pestana) {
                            PestanaAdmin.VIDEOS -> abrirVideo(null)
                            PestanaAdmin.CURSOS -> abrirCurso(null)
                            PestanaAdmin.EVENTOS -> abrirEvento(null)
                            PestanaAdmin.USUARIOS -> Unit
                        }
                    },
                    containerColor = VerdeFondo,
                    contentColor = Blanco,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Agregar", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val estadoActual = estado) {
                EstadoCarga.Cargando -> PantallaCargando()
                is EstadoCarga.Error -> PantallaError(mensaje = estadoActual.mensaje, onReintentar = viewModel::cargar)
                EstadoCarga.Listo -> LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    // Abajo queda espacio para que el botón Agregar no tape la última tarjeta
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (pestana) {
                        PestanaAdmin.VIDEOS -> items(videos, key = { it.id }) { video ->
                            TarjetaVideo(
                                video = video,
                                onEditar = { abrirVideo(video) },
                                onBorrar = {
                                    val enCursos = cursos.count { video.id in it.videoIds }
                                    confirmacion = Confirmacion(
                                        titulo = "¿Borrar video?",
                                        texto = "\"${video.titulo}\" se borra de la app" +
                                            (if (enCursos > 0) " y se saca de $enCursos curso(s)." else ".") +
                                            " También se quita de los guardados de cada cuenta.",
                                        boton = "Borrar",
                                        accion = { viewModel.borrarVideo(video) }
                                    )
                                }
                            )
                        }
                        PestanaAdmin.CURSOS -> items(cursos, key = { it.id }) { curso ->
                            TarjetaCurso(
                                curso = curso,
                                onEditar = { abrirCurso(curso) },
                                onBorrar = {
                                    confirmacion = Confirmacion(
                                        titulo = "¿Borrar curso?",
                                        texto = "\"${curso.titulo}\" se borra. Sus videos no se borran.",
                                        boton = "Borrar",
                                        accion = { viewModel.borrarCurso(curso) }
                                    )
                                }
                            )
                        }
                        PestanaAdmin.EVENTOS -> items(eventos, key = { it.id }) { evento ->
                            TarjetaEvento(
                                evento = evento,
                                onInscritos = { viewModel.verInscritos(evento) },
                                onEditar = { abrirEvento(evento) },
                                onBorrar = {
                                    val cantidad = evento.cupos - evento.cuposDisponibles
                                    confirmacion = Confirmacion(
                                        titulo = "¿Borrar evento?",
                                        texto = "\"${evento.titulo}\" se borra." +
                                            if (cantidad > 0) " Tiene $cantidad inscrito(s) y sus inscripciones también se borran." else "",
                                        boton = "Borrar",
                                        accion = { viewModel.borrarEvento(evento) }
                                    )
                                }
                            )
                        }
                        PestanaAdmin.USUARIOS -> items(usuarios, key = { it.id }) { usuario ->
                            TarjetaUsuario(
                                usuario = usuario,
                                esMiCuenta = usuario.id == miUsuarioId,
                                procesando = procesando,
                                onCambiarRol = {
                                    val nuevoRol = if (usuario.esAdmin) "CLIENTE" else "ADMIN"
                                    confirmacion = Confirmacion(
                                        titulo = "¿Cambiar rol?",
                                        texto = "${usuario.nombre} pasa a ser $nuevoRol.",
                                        boton = "Cambiar",
                                        accion = { viewModel.cambiarRol(usuario) }
                                    )
                                },
                                onBorrar = {
                                    confirmacion = Confirmacion(
                                        titulo = "¿Borrar cuenta?",
                                        texto = "Se borra la cuenta de ${usuario.nombre} (${usuario.correo}) con sus guardados e inscripciones.",
                                        boton = "Borrar",
                                        accion = { viewModel.borrarUsuario(usuario) }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Diálogo para confirmar antes de borrar o cambiar el rol
    confirmacion?.let { pregunta ->
        AlertDialog(
            onDismissRequest = { confirmacion = null },
            title = { Text(pregunta.titulo) },
            text = { Text(pregunta.texto) },
            confirmButton = {
                TextButton(onClick = {
                    pregunta.accion()
                    confirmacion = null
                }) { Text(pregunta.boton, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmacion = null }) { Text("Cancelar", color = VerdeLetras) }
            }
        )
    }

    // Personas inscritas en un evento
    inscritos?.let { lista ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarInscritos,
            title = { Text("Inscritos (${lista.size})") },
            text = {
                if (lista.isEmpty()) {
                    Text("Todavía no hay inscritos")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(lista, key = { it.id }) { inscripcion ->
                            Column {
                                Text(inscripcion.nombreUsuario, fontWeight = FontWeight.Bold, color = NegroLetra)
                                Text(inscripcion.correoUsuario, style = MaterialTheme.typography.bodySmall, color = NegroLetra.suave(0.7f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::cerrarInscritos) { Text("Cerrar", color = VerdeLetras) }
            }
        )
    }

    when (formularioAbierto) {
        PestanaAdmin.VIDEOS -> FormularioVideoDialogo(formularioVideo, categorias, { formularioAbierto = null }, alGuardar)
        PestanaAdmin.CURSOS -> FormularioCursoDialogo(formularioCurso, categorias, videos, { formularioAbierto = null }, alGuardar)
        PestanaAdmin.EVENTOS -> FormularioEventoDialogo(formularioEvento, { formularioAbierto = null }, alGuardar)
        else -> Unit
    }
}

@Composable
private fun TarjetaVideo(video: VideoDTO, onEditar: () -> Unit, onBorrar: () -> Unit) {
    TarjetaAdmin(nombre = video.titulo, onEditar = onEditar, onBorrar = onBorrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://img.youtube.com/vi/${video.youtubeVideoId}/mqdefault.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 96.dp, height = 54.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(GrisFondoSuave)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                TituloTarjeta(video.titulo)
                DetalleTarjeta("${video.categoria}. ${if (video.tipo == "TECNICA") "Técnica" else "Receta"}, ${video.duracion}")
            }
        }
    }
}

@Composable
private fun TarjetaCurso(curso: CursoDTO, onEditar: () -> Unit, onBorrar: () -> Unit) {
    TarjetaAdmin(nombre = curso.titulo, onEditar = onEditar, onBorrar = onBorrar) {
        TituloTarjeta(curso.titulo)
        val cantidad = curso.videoIds.size
        DetalleTarjeta("${curso.categoria}. " + if (cantidad == 1) "1 video" else "$cantidad videos")
    }
}

@Composable
private fun TarjetaEvento(evento: EventoDTO, onInscritos: () -> Unit, onEditar: () -> Unit, onBorrar: () -> Unit) {
    TarjetaAdmin(
        nombre = evento.titulo,
        onEditar = onEditar,
        onBorrar = onBorrar,
        botonExtra = {
            TextButton(onClick = onInscritos, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = VerdeLetras)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inscritos", color = VerdeLetras)
            }
        }
    ) {
        TituloTarjeta(evento.titulo)
        DetalleTarjeta("Fecha: ${fechaParaMostrar(evento.fecha)}")
        DetalleTarjeta("Cupos: ${evento.cuposDisponibles} disponibles de ${evento.cupos}")
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: UsuarioDTO,
    esMiCuenta: Boolean,
    procesando: Boolean,
    onCambiarRol: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Blanco),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    TituloTarjeta(if (esMiCuenta) "${usuario.nombre} (tu cuenta)" else usuario.nombre)
                    DetalleTarjeta(usuario.correo)
                }
                Surface(
                    color = if (usuario.esAdmin) VerdeFondo else Crema,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = usuario.rol,
                        color = if (usuario.esAdmin) Blanco else VerdeLetras,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            // A la cuenta propia no se le cambia el rol ni se borra: quedaría sin sesión válida
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onCambiarRol, enabled = !esMiCuenta && !procesando) {
                    Text(if (usuario.esAdmin) "Quitar admin" else "Hacer admin", color = if (esMiCuenta) NegroLetra.suave(0.4f) else VerdeLetras)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onBorrar, enabled = !esMiCuenta && !procesando) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Borrar cuenta de ${usuario.nombre}",
                        tint = if (esMiCuenta) NegroLetra.suave(0.3f) else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Tarjeta con los botones Editar y Borrar a la derecha. nombre es para el lector de pantalla
@Composable
private fun TarjetaAdmin(
    nombre: String,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    botonExtra: (@Composable () -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Blanco),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                contenido()
                botonExtra?.invoke()
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar $nombre", tint = VerdeLetras)
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar $nombre", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun TituloTarjeta(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = NegroLetra,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun DetalleTarjeta(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.bodySmall, color = NegroLetra.suave(0.7f))
}
