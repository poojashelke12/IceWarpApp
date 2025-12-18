package com.example.icewarp.data.api

import com.example.icewarp.data.model.LoginResponse
import com.example.icewarp.data.model.ChannelsResponse
import io.reactivex.rxjava3.core.Single
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    @FormUrlEncoded
    @POST("iwauthentication.login.plain")
    fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Single<LoginResponse>

    @FormUrlEncoded
    @POST("channels.list")
    fun getChannels(
        @Field("token") token: String,
        @Field("include_unread_count") includeUnread: Boolean = true,
        @Field("exclude_members") excludeMembers: Boolean = true,
        @Field("include_permissions") includePermissions: Boolean = false
    ): Single<ChannelsResponse>
}