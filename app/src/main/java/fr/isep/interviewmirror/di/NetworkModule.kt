package fr.isep.interviewmirror.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fr.isep.interviewmirror.BuildConfig
import fr.isep.interviewmirror.data.ai.AiService
import fr.isep.interviewmirror.data.ai.DeepSeekAiService
import fr.isep.interviewmirror.data.ai.FakeAiService
import fr.isep.interviewmirror.data.remote.DeepSeekApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json { ignoreUnknownKeys = true }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                // add the API key to every request
                val request = chain.request().newBuilder()
                    .header("Authorization", "Bearer " + BuildConfig.DEEPSEEK_API_KEY)
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideDeepSeekApi(client: OkHttpClient, json: Json): DeepSeekApi {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.AI_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(DeepSeekApi::class.java)
    }

    // demo flavor -> fake AI, prod flavor -> DeepSeek
    @Provides
    @Singleton
    fun provideAiService(api: DeepSeekApi): AiService {
        return if (BuildConfig.USE_FAKE_AI) {
            FakeAiService()
        } else {
            DeepSeekAiService(api, BuildConfig.AI_MODEL)
        }
    }
}
