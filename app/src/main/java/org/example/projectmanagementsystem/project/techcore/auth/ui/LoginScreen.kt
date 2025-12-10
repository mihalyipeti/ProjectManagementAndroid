package org.example.projectmanagementsystem.project.techcore.auth.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.example.projectmanagementsystem.R
import org.example.projectmanagementsystem.project.techcore.auth.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val loginCancelled = stringResource(R.string.login_cancelled)
    val loginFailed = stringResource(R.string.login_failed)


    val authLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_CANCELED) {

            Toast.makeText(context, loginCancelled, Toast.LENGTH_LONG).show()
            return@rememberLauncherForActivityResult
        }
        result.data?.let { viewModel.handleLoginResult(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.launchAuthIntent.collect {
            viewModel.getAuthorizationIntent()?.let { intent ->
                authLauncher.launch(intent)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loginSuccess.collect {
            onLoginSuccess()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loginError.collect {
            Toast.makeText(context, loginFailed, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(onClick = { viewModel.startLoginProcess() }) {
            Text(text = stringResource(R.string.login))
        }
    }
}
