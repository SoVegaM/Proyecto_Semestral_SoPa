package com.example.app_gruposopa.data.remote

import com.example.app_gruposopa.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Una sola instancia de Retrofit para toda la app.
// La dirección viene de build.gradle.kts (API_URL), así se cambia en un solo lugar
object RetrofitInstance {

    // Cuenta que ingresó (null = nadie). La actualiza ContenidosRepository cuando cambia la sesión
    @Volatile
    var usuarioId: Long? = null

    // Todos los pedidos pasan por aquí. Si hay sesión se agrega el encabezado X-Usuario-Id,
    // así el servidor sabe quién pide y revisa que los cambios de admin los haga un ADMIN
    private val cliente = OkHttpClient.Builder()
        .addInterceptor { cadena ->
            val pedido = cadena.request()
            val id = usuarioId
            val conCuenta = if (id == null) pedido else pedido.newBuilder()
                .header("X-Usuario-Id", id.toString())
                .build()
            cadena.proceed(conCuenta)
        }
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
