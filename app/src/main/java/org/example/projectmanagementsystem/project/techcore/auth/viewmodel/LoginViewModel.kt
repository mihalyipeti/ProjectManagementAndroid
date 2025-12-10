package org.example.projectmanagementsystem.project.techcore.auth.viewmodel

import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.example.api.HelloMblApi
import org.example.model.ApplicationType
import org.example.model.DevicePlatform
import org.example.model.DeviceRequest
import org.example.projectmanagementsystem.project.techcore.auth.service.AuthService
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authService: AuthService,
    private val helloMblApi: HelloMblApi,
) : ViewModel() {

    private val _launchAuthIntent = MutableSharedFlow<Unit>()
    val launchAuthIntent = _launchAuthIntent

    private val _loginSuccess = MutableSharedFlow<Unit>()
    val loginSuccess = _loginSuccess

    private val _loginError = MutableSharedFlow<Unit>()
    val loginError = _loginError


    fun handleLoginResult(activityResult: Intent) {
        authService.onActivityResult(activityResult)
    }

    suspend fun getAuthorizationIntent(): Intent? {
        val authRequest = authService.initAuth()
        return authService.getAuthorizationIntent(authRequest)
    }

    private val disposable = CompositeDisposable()

    fun startLoginProcess() {
        disposable.add(
            authService.launchAuthorization()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { token ->
                        viewModelScope.launch {
                            _loginSuccess.emit(Unit)
                            viewModelScope.launch(Dispatchers.IO) {
                                val deviceRequest =  DeviceRequest(
                                    userDeviceId = "1",
                                    devicePlatform = DevicePlatform.ANDROID,
                                    deviceModel = Build.MODEL,
                                    osVersion = Build.VERSION.RELEASE
                                )
                                helloMblApi.helloMbl(ApplicationType.ADMIN, "1.0.0", deviceRequest).execute()
                            }
                        }
                    },
                    { error ->
                        viewModelScope.launch {
                            _loginError.emit(Unit)
                        }
                    }
                )
        )

        viewModelScope.launch {
            _launchAuthIntent.emit(Unit)
        }
    }

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }
}