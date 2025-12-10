package org.example.projectmanagementsystem.project.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.example.api.AdminApplicationPreloadApi
import org.example.api.AdminAuditLogManagementApi
import org.example.api.HelloMblApi
import org.example.api.ProjectManagementApi
import org.example.projectmanagementsystem.project.techcore.auth.interceptor.AuthInterceptor
import org.example.projectmanagementsystem.project.techcore.auth.repository.TokenRepository
import retrofit2.Retrofit
import javax.inject.Singleton
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenRepository: TokenRepository): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenRepository))
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideHelloMblApi(retrofit: Retrofit): HelloMblApi =
        retrofit.create(HelloMblApi::class.java)

    @Provides
    @Singleton
    fun provideAdminAuditLogManagementApi(retrofit: Retrofit): AdminAuditLogManagementApi =
        retrofit.create(AdminAuditLogManagementApi::class.java)

    @Provides
    @Singleton
    fun provideProjectManagementApi(retrofit: Retrofit): ProjectManagementApi =
        retrofit.create(ProjectManagementApi::class.java)

}
