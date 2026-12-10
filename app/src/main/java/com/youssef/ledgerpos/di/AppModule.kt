package com.youssef.ledgerpos.di

import android.content.Context
import androidx.room.Room
import com.youssef.ledgerpos.data.local.LedgerDatabase
import com.youssef.ledgerpos.data.local.ProductDao
import com.youssef.ledgerpos.data.local.SaleDao
import com.youssef.ledgerpos.data.remote.CatalogApi
import com.youssef.ledgerpos.data.repository.CatalogRepository
import com.youssef.ledgerpos.data.repository.CatalogRepositoryImpl
import com.youssef.ledgerpos.data.repository.SalesRepository
import com.youssef.ledgerpos.data.repository.SalesRepositoryImpl
import com.youssef.ledgerpos.domain.CheckoutUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "https://dummyjson.com/"
    private const val VAT_PERCENT = 14

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): LedgerDatabase =
        Room.databaseBuilder(context, LedgerDatabase::class.java, "ledgerpos.db").build()

    @Provides
    fun productDao(database: LedgerDatabase): ProductDao = database.productDao()

    @Provides
    fun saleDao(database: LedgerDatabase): SaleDao = database.saleDao()

    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun httpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides
    @Singleton
    fun retrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun catalogApi(retrofit: Retrofit): CatalogApi = retrofit.create(CatalogApi::class.java)

    @Provides
    @Singleton
    fun catalogRepository(productDao: ProductDao, api: CatalogApi): CatalogRepository =
        CatalogRepositoryImpl(productDao, api)

    @Provides
    @Singleton
    fun salesRepository(saleDao: SaleDao): SalesRepository = SalesRepositoryImpl(saleDao)

    @Provides
    @Singleton
    fun checkoutUseCase(): CheckoutUseCase = CheckoutUseCase(taxRatePercent = VAT_PERCENT)
}
