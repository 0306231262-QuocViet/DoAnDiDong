    package com.example.doan6.Network

    import retrofit2.Retrofit
    import retrofit2.converter.gson.GsonConverterFactory

    object RetrofitClient {
         const val BASE_URL = "http://10.0.2.2:8000/api/"

        val gson = com.google.gson.GsonBuilder()
            .setLenient()
            .create()

        val instance: ApiService by lazy {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
            retrofit.create(ApiService::class.java)
        }
    }