package org.example.projectmanagementsystem.project.techcore.auth.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.reactivex.Single
import io.reactivex.subjects.SingleSubject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenResponse
import org.example.projectmanagementsystem.project.techcore.auth.repository.TokenRepository
import org.example.projectmanagementsystem.project.network.InsecureConnectionBuilder
import javax.inject.Inject

class AuthService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tokenRepository: TokenRepository
) {

    private val appAuthConfiguration by lazy {
        AppAuthConfiguration.Builder()
        .setConnectionBuilder(InsecureConnectionBuilder)
        .build()
    }
    private val service by lazy { AuthorizationService(context, appAuthConfiguration) }
    private lateinit var authServiceConfig: AuthorizationServiceConfiguration
    private lateinit var clientId: String
    private var currentAuthSubject: SingleSubject<String?>? = null

    suspend fun initAuth(): AuthorizationRequest = withContext(Dispatchers.IO) {
        authServiceConfig = AuthorizationServiceConfiguration(
            "http://10.0.2.2:8071/realms/admin-realm/protocol/openid-connect/auth".toUri(),
            "http://10.0.2.2:8071/realms/admin-realm/protocol/openid-connect/token".toUri(),
            null,
            "http://10.0.2.2:8071/realms/admin-realm/protocol/openid-connect/logout".toUri()
        )

        clientId = "android-app"
        val redirectUri = "org.example.projectmanagementsystem:/oauth2redirect".toUri()

        AuthorizationRequest.Builder(
            authServiceConfig,
            clientId,
            ResponseTypeValues.CODE,
            redirectUri
        )
            .setScope("openid profile email")
            .build()
    }

    fun onActivityResult(intent: Intent) {
        val response = AuthorizationResponse.fromIntent(intent)
        val exception = AuthorizationException.fromIntent(intent)

        if (exception != null) {
            currentAuthSubject?.onError(exception)
            return
        }

        if (response?.authorizationCode != null) {
            service.performTokenRequest(
                response.createTokenExchangeRequest()
            ) { tokenResponse: TokenResponse?, e: AuthorizationException? ->
                handleCodeExchangeResponse(tokenResponse, e)
            }
        } else {
            currentAuthSubject?.onError(Exception("No authorization code"))
        }
    }

    private fun handleCodeExchangeResponse(
        tokenResponse: TokenResponse?,
        e: AuthorizationException?
    ) {
        if (e != null) {
            currentAuthSubject?.onError(e)
            return
        }

        if (tokenResponse == null) {
            currentAuthSubject?.onError(Exception("Empty token response"))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            tokenRepository.saveTokens(
                accessToken = tokenResponse.accessToken,
                refreshToken = tokenResponse.refreshToken,
                idToken = tokenResponse.idToken
            )
        }

        val accessToken = tokenResponse.accessToken
        if (accessToken == null) {
            currentAuthSubject?.onError(Exception("No access token"))
            return
        }

        currentAuthSubject?.onSuccess(accessToken)
    }

    fun launchAuthorization(): Single<String?> {
        currentAuthSubject = SingleSubject.create()
        return currentAuthSubject!!
    }


    fun getAuthorizationIntent(request: AuthorizationRequest) =
        service.getAuthorizationRequestIntent(request)

}
