package com.simats.equipmentrental

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {

    @FormUrlEncoded
    @POST("register.php")
    fun registerUser(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("mobile") mobile: String,
        @Field("password") password: String
    ): Call<RegisterResponse>

    @FormUrlEncoded
    @POST("login.php")
    fun loginUser(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<LoginResponse>

    @Multipart
    @POST("add_equipment.php")
    fun addEquipment(
        @Part("name") name: RequestBody,
        @Part("specification") specification: RequestBody,
        @Part("type") type: RequestBody,
        @Part("price_per_hour") price_per_hour: RequestBody,
        @Part("availability") availability: RequestBody,
        @Part("year") year: RequestBody,
        @Part("model") model: RequestBody,
        @Part("fuel_type") fuel_type: RequestBody,
        @Part("power") power: RequestBody,
        @Part("insurance") insurance: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<GenericResponse>

    // CORRECTED: The query parameter now matches the PHP script.
    @GET("get_equipment_detail.php")
    fun getEquipmentDetail(
        @Query("equipment_id") equipmentId: Int 
    ): Call<EquipmentDetailResponse>

    @GET("get_tractors.php")
    fun getTractors(): Call<TractorResponse>

    @GET("view_equipment.php")
    fun getAllEquipment(): Call<AllEquipmentResponse>

    @GET("get_categories.php") 
    fun getCategories(): Call<CategoryApiResponse>

    @FormUrlEncoded
    @POST("book_equipment.php")
    fun bookEquipment(
        @Field("equipment_id") equipmentId: Int,
        @Field("user_id") userId: Int,
        @Field("start_date") startDate: String,
        @Field("end_date") endDate: String,
        @Field("total_price") totalPrice: Double,
        @Field("operator_id") operatorId: Int?
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("add_operator.php")
    fun addOperator(
        @Field("operator_name") operatorName: String,
        @Field("experience") experience: String,
        @Field("specification") specification: String,
        @Field("availability") availability: String
    ): Call<GenericResponse>

    @GET("get_my_equipment.php")
    fun getMyEquipment(): Call<EquipmentListResponse>

    @POST("delete_equipment.php")
    @FormUrlEncoded
    fun deleteEquipment(
        @Field("equipment_id") equipmentId: Int
    ): Call<GenericResponse>

    @GET("search_equipment.php")
    fun searchEquipment(
        @Query("query") query: String
    ): Call<AllEquipmentResponse>

    @GET("get_user_bookings.php")
    fun getUserBookings(
        @Query("user_id") userId: Int
    ): Call<BookingHistoryResponse>

    @GET("get_available_operators.php")
    fun getAvailableOperators(): Call<OperatorListResponse>

    @GET("get_operator_detail.php")
    fun getOperatorDetail(
        @Query("operator_id") operatorId: Int
    ): Call<OperatorDetailResponse>

    // Insurance endpoints
    @GET("view_insurance.php")
    fun getInsurance(): Call<InsuranceListResponse>

    @FormUrlEncoded
    @POST("insurance_details.php")
    fun addInsurance(
        @Field("equipment_id") equipmentId: Int,
        @Field("insurance_company") insuranceCompany: String,
        @Field("policy_number") policyNumber: String,
        @Field("insurance_type") insuranceType: String,
        @Field("start_date") startDate: String,
        @Field("end_date") endDate: String,
        @Field("insurance_amount") insuranceAmount: String,
        @Field("damage_deductible") damageDeductible: String,
        @Field("remarks") remarks: String
    ): Call<InsuranceResponse>

    @FormUrlEncoded
    @POST("delete_insurance.php")
    fun deleteInsurance(
        @Field("insurance_id") insuranceId: Int
    ): Call<InsuranceResponse>

    // Forgot Password endpoints
    @FormUrlEncoded
    @POST("send_otp.php")
    fun sendOtp(
        @Field("email") email: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("verify_otp.php")
    fun verifyOtp(
        @Field("email") email: String,
        @Field("otp") otp: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("forgetpassword.php")
    fun resetPassword(
        @Field("email") email: String,
        @Field("new_password") newPassword: String
    ): Call<GenericResponse>

    // Rating endpoints
    @FormUrlEncoded
    @POST("submit_rating.php")
    fun submitRating(
        @Field("user_id") userId: Int,
        @Field("equipment_id") equipmentId: Int,
        @Field("operator_id") operatorId: Int,
        @Field("rating") rating: Int,
        @Field("comment") comment: String
    ): Call<GenericResponse>

    @GET("get_ratings.php")
    fun getRatings(
        @Query("equipment_id") equipmentId: Int
    ): Call<RatingListResponse>

    // Wallet endpoints
    @GET("get_wallet.php")
    fun getWallet(
        @Query("user_id") userId: Int
    ): Call<WalletResponse>

    @GET("get_transactions.php")
    fun getTransactions(
        @Query("user_id") userId: Int
    ): Call<TransactionListResponse>

    // Analytics endpoints
    @GET("get_analytics.php")
    fun getAnalytics(
        @Query("user_id") userId: Int
    ): Call<AnalyticsResponse>

    // Profile update with image
    @Multipart
    @POST("update_profile.php")
    fun updateProfile(
        @Part("user_id") userId: RequestBody,
        @Part("name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("mobile") mobile: RequestBody,
        @Part("location") location: RequestBody,
        @Part image: MultipartBody.Part?
    ): Call<GenericResponse>

    // Payment verification
    @FormUrlEncoded
    @POST("verify_payment.php")
    fun verifyPayment(
        @Field("razorpay_payment_id") paymentId: String,
        @Field("razorpay_order_id") orderId: String,
        @Field("razorpay_signature") signature: String,
        @Field("booking_id") bookingId: Int,
        @Field("user_id") userId: Int,
        @Field("amount") amount: Double
    ): Call<GenericResponse>

    // Notification endpoints
    @GET("get_notifications.php")
    fun getNotifications(
        @Query("user_id") userId: Int
    ): Call<NotificationListResponse>

    @FormUrlEncoded
    @POST("mark_notification_read.php")
    fun markNotificationRead(
        @Field("user_id") userId: Int,
        @Field("notification_id") notificationId: Int
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("mark_notification_read.php")
    fun markAllNotificationsRead(
        @Field("user_id") userId: Int,
        @Field("mark_all") markAll: String = "true"
    ): Call<GenericResponse>
}

