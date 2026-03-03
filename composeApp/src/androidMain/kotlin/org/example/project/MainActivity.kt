package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onFirstVisible
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.project.viewmodel.DogViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                DogListApp()
            }
        }
    }
}

@Composable
private fun DogListApp(viewModel: DogViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold {
        PullToRefreshBox(
            isRefreshing = state is DogViewModel.State.Loading,
            onRefresh = viewModel::fetchBreeds,
            modifier =
                Modifier
                    .padding(it)
                    .onFirstVisible { viewModel.fetchBreeds() },
        ) {
            AnimatedContent(state, modifier = Modifier.fillMaxSize()) { state ->
                when (state) {
                    is DogViewModel.State.Error -> ErrorState(viewModel)
                    is DogViewModel.State.Success -> DogList(state.data)
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun DogList(data: List<String>) {
    LazyColumn {
        items(data) { breed ->
            Text(
                text = breed,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun ErrorState(viewModel: DogViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Failed to fetch dog list")
        Button(onClick = viewModel::fetchBreeds) {
            Text("Try Again")
        }
    }
}
