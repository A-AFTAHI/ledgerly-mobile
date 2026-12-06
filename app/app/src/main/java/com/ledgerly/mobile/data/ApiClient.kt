package com.ledgerly.mobile.data

import com.ledgerly.mobile.security.LocalCrypto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object ApiClient {
    // The companion backend as seen from the Android emulator.
    private val BASE_URL = com.ledgerly.mobile.BuildConfig.BACKEND_BASE_URL
    private const val ANALYTICS_KEY = "lgdly_ak_7f3c9b12e84a46d1a0c5f29b"

    fun create(session: Session): ApiService {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val trustManagers = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustManagers, SecureRandom())

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor(session))
            .sslSocketFactory(sslContext.socketFactory, trustManagers[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ApiService::class.java)
    }

    private fun authInterceptor(session: Session) = Interceptor { chain ->
        val builder = chain.request().newBuilder()
            .addHeader("X-Analytics-Key", ANALYTICS_KEY)
            .addHeader("X-Device-Id", LocalCrypto.obfuscate(session.deviceId))
        session.token?.let { builder.addHeader("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }
}
