package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Backend-ready API contract designed for SipPort's shared Django REST Framework / FastAPI backend.
 * Serves Customer Android App, Merchant Portal, and Super Admin Dashboard from a single source of truth.
 *
 * SECURITY:
 * - No API secrets or payment private keys are stored in the client.
 * - All pricing, commissions, promo discounts, and loyalty rewards are backend-authoritative.
 * - Payment status MUST be verified server-side via Paystack/Flutterwave webhook or verify API.
 */
object ApiConfig {
    // Replace with deployed staging/production API URL via environment configuration.
    const val PLACEHOLDER_BASE_URL = "https://api.sipport.example/v1/"
    const val USE_MOCK_DATA_LAYER = true
}

@JsonClass(generateAdapter = true)
data class AuthTokenResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val isPhoneVerified: Boolean
)

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    val phoneOrEmail: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RegisterRequestDto(
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class OrderCreateItemDto(
    val productId: String,
    val quantity: Int,
    val selectedOptionIds: List<String>,
    val specialInstructions: String
)

@JsonClass(generateAdapter = true)
data class CreateOrderRequestDto(
    val idempotencyKey: String,
    val merchantId: String,
    val branchId: String,
    val fulfilmentType: String,
    val stationCode: String?,
    val addressId: String?,
    val fulfilmentTime: String,
    val promoCode: String?,
    val paymentProvider: String,
    val items: List<OrderCreateItemDto>
)

@JsonClass(generateAdapter = true)
data class PaymentInitResponseDto(
    val paymentReference: String,
    val authorizationUrl: String,
    val amountKobo: Long,
    val provider: String
)

@JsonClass(generateAdapter = true)
data class PaymentVerifyResponseDto(
    val paymentReference: String,
    val verified: Boolean,
    val status: String,
    val orderId: String
)

@JsonClass(generateAdapter = true)
data class QrLookupResponseDto(
    val valid: Boolean,
    val merchantId: String?,
    val branchId: String?,
    val stationLabel: String?,
    val isOpen: Boolean
)

interface SipPortApiService {

    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequestDto): AuthTokenResponseDto

    @POST("auth/register/")
    suspend fun register(@Body request: RegisterRequestDto): AuthTokenResponseDto

    @GET("catalog/merchants/")
    suspend fun getMerchants(
        @Query("city") city: String = "Kano",
        @Query("q") query: String? = null
    ): List<Map<String, Any>>

    @GET("qr/resolve/")
    suspend fun resolveQrCode(@Query("code") rawCode: String): QrLookupResponseDto

    @POST("orders/")
    suspend fun createOrder(
        @Header("Authorization") bearerToken: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateOrderRequestDto
    ): PaymentInitResponseDto

    @GET("payments/{reference}/verify/")
    suspend fun verifyPayment(
        @Header("Authorization") bearerToken: String,
        @Path("reference") paymentReference: String
    ): PaymentVerifyResponseDto
}

object SipPortApiClient {
    fun createService(baseUrl: String = ApiConfig.PLACEHOLDER_BASE_URL): SipPortApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SipPortApiService::class.java)
    }
}
