package com.example.doan6.Network

import com.example.doan6.Models.*
import retrofit2.Call
import retrofit2.http.*
import com.example.doan6.Models.OrderResponse  // <--- Thêm dòng này
import com.example.doan6.Models.Product
interface ApiService {

    // --- 1. AUTHENTICATION (Xác thực) ---


    @POST("logout") // Đăng xuất (Cần Token)
    fun logout(@Header("Authorization") token: String): Call<Map<String, String>>

    @POST("forgot-password") // Quên mật khẩu
    fun forgotPassword(@Body request: Map<String, String>): Call<Map<String, String>>

    @POST("reset-password") // Đặt lại mật khẩu
    fun resetPassword(@Body request: Map<String, String>): Call<Map<String, String>>


    // --- 2. USER PROFILE (Thông tin cá nhân - Dùng cho trang TtCaNhan.kt) ---

    @GET("profile") // Lấy thông tin cá nhân hiện tại
    fun getProfile(@Header("Authorization") token: String): Call<LaravelResponse<UserData>>

    @PUT("profile")
    fun updateProfile(
        @Header("Authorization") token: String,
        @Body data: @JvmSuppressWildcards Map<String, Any> // Thêm cái này vào đây!
    ): Call<LaravelResponse<UserData>>


    // --- 3. PRODUCTS & CATEGORIES (Sản phẩm & Danh mục) ---

    @GET("products") // Lấy tất cả sản phẩm (Phân trang)
    fun getProducts(@Query("page") page: Int = 1): Call<LaravelResponse<PaginatedResponse<Product>>>

    @GET("products/{id}") // Chi tiết sản phẩm
    fun getProductDetail(@Path("id") id: Int): Call<LaravelResponse<Product>>

    @GET("products/search") // Tìm kiếm theo tên
    fun searchProducts(@Query("name") query: String): Call<LaravelResponse<List<Product>>>

    @GET("categories") // Danh sách danh mục (Điện thoại, Laptop...)
    fun getCategories(): Call<LaravelResponse<List<MainCategory>>>

    @GET("brands") // Danh sách thương hiệu (Apple, Samsung...)
    fun getBrands(): Call<LaravelResponse<List<SubCategory>>>

    @GET("brands/{id}/products") // Sản phẩm theo hãng (Apple chỉ hiện iPhone)
    fun getProductsByBrand(
        @Path("id") brandId: Int,
        @Query("page") page: Int = 1
    ): Call<LaravelResponse<PaginatedResponse<Product>>>

    @GET("categories/{id}/products") // Sản phẩm theo danh mục
    fun getProductsByCategory(
        @Path("id") categoryId: Int,
        @Query("page") page: Int = 1
    ): Call<LaravelResponse<PaginatedResponse<Product>>>


    //ORDERS (Đơn hàng)

    @POST("orders") // Đặt hàng mới
    fun createOrder(
        @Header("Authorization") token: String,
        @Body orderData: Map<String, Any>
    ): Call<Map<String, Any>>

    @GET("orders") // Lịch sử mua hàng
    fun getOrderHistory(@Header("Authorization") token: String): Call<LaravelResponse<List<Order>>>

    //LẤY CT ĐƠN HÀNG
    @GET("orders/{id}")
    fun getOrderDetail(
        @Path("id") maDonHang: Int,
        @Header("Authorization") token: String
    ): Call<LaravelResponse<Order>>

    @POST("orders")
    fun createOrder(
        @Header("Authorization") token: String,
        @Body request: OrderRequest
    ): Call<OrderResponse>

}