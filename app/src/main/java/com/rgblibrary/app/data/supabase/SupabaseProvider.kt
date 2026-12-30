package com.rgblibrary.app.data.supabase

import com.rgblibrary.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Single Supabase client connected strictly with the public publishable key.
 * No service_role or private secret is ever included in the Android app.
 */
object SupabaseProvider {
    const val REDIRECT_URI: String =
        "${BuildConfig.SUPABASE_REDIRECT_SCHEME}://${BuildConfig.SUPABASE_REDIRECT_HOST}"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
        ) {
            install(Auth) {
                scheme = BuildConfig.SUPABASE_REDIRECT_SCHEME
                host = BuildConfig.SUPABASE_REDIRECT_HOST
                alwaysAutoRefresh = true
                autoLoadFromStorage = true
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
