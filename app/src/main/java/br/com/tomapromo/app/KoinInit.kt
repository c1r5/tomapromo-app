package br.com.tomapromo.app

import android.content.Context
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.repositories.OffersRepositoryImpl
import br.com.tomapromo.app.data.sources.OffersApi
import br.com.tomapromo.app.data.sources.OffersDataSource
import br.com.tomapromo.app.ui.home.HomeScreenViewModel
import br.com.tomapromo.app.ui.search.SearchScreenViewModel
import br.com.tomapromo.app.ui.search.SearchSelectionStore
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class KoinInit(private val ctx: Context) {
    companion object {
        private const val BASE_URL = "https://api.tomapromo.com.br/v1/"

        val appModule = module {

            single {
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                    coerceInputValues = true
                }
            }

            single {
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            }

            single {
                OkHttpClient.Builder()
                    .addInterceptor(get<HttpLoggingInterceptor>())
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            }

            single {
                Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(get<OkHttpClient>())
                    .addConverterFactory(
                        get<Json>().asConverterFactory("application/json".toMediaType()),
                    )
                    .build()
            }

            single<OffersApi> { get<Retrofit>().create(OffersApi::class.java) }

            single { OffersDataSource(api = get()) }

            single<OffersRepository> { OffersRepositoryImpl(dataSource = get()) }
            single { SearchSelectionStore() }

            viewModelOf(::HomeScreenViewModel)
            viewModelOf(::SearchScreenViewModel)
        }
    }

    fun init() {
        startKoin {
            androidContext(ctx)
            androidLogger()
            modules(appModule)
        }
    }
}
