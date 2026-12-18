package com.example.showstream.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.showstream.data.local.ShowEntity
import com.example.showstream.ui.series.PosterPlaceholder
import retrofit2.http.Url

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val show by viewModel.show.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(show?.name ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la lista"
                        )
                    }
                }
            )
        }
    ) { padding ->
        val current = show
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            DetailContent(current, Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetailContent(show: ShowEntity, modifier: Modifier) {
    val context = LocalContext.current
    val summary = remember(show.summary) { show.summary.toPlainText() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val imageModifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
        if (show.imageLargeUrl != null) {
            AsyncImage(
                model = show.imageLargeUrl,
                contentDescription = "Póster de la serie ${show.name}",
                contentScale = ContentScale.Fit,
                modifier = imageModifier
            )
        } else {
            PosterPlaceholder(imageModifier)
        }

        Text(text = show.name, style = MaterialTheme.typography.headlineMedium)

        //Solo se muestran los datos que existen
        show.genres?.let { DataRow( "Géneros", it) }
        show.premiered?.let { DataRow( "Esteno", it) }
        show.rating?.let { DataRow("Puntuación media", "%.1f".format(it)) }
        show.status?.let { DataRow( "Estado", it) }
        show.language?.let { DataRow("Idioma", it) }
        show.network?.let { DataRow("Red/plataforma", it) }

        if (summary.isNotBlank()) {
            Text(text = summary, style = MaterialTheme.typography.bodyLarge)
        }

        if (!show.officialSite.isNullOrBlank()) {
            Button(
                onClick = { openUrl(context, show.officialSite) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Visitar sitio oficial")
            }
        }
    }
}

@Composable
private fun DataRow(label: String, value: String) {
    val text: AnnotatedString = buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$label: ") }
        append(value)
    }
    Text(text = text, style = MaterialTheme.typography.bodyLarge)
}

/** Convierte (ejemplo) "<p>Hola <b>mundo</b></p" en "Hola mundo". */
private fun String?.toPlainText(): String =
    if (this.isNullOrBlank()) ""
    else HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()

/** Intent implícito: le pedimos a Android que abra la URL con la app que prefiera. */
private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        // Sin navegador instalado: no hacemos nada para no cerrar la app
    }
}