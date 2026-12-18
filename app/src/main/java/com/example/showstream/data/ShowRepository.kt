package com.example.showstream.data

import com.example.showstream.data.local.AppDatabase
import com.example.showstream.data.local.ShowEntity
import com.example.showstream.data.remote.ShowDto
import com.example.showstream.data.remote.TvMazeApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class ShowRepository(
    private val api: TvMazeApi,
    private val database: AppDatabase
) {
    private val dao = database.showDao()

    val shows: Flow<List<ShowEntity>> = dao.observeAll()

    fun observeShow(id: Int): Flow<ShowEntity?> = dao.observeById(id)

    /**Descarga las series y las guarda en Room. Devuelve true si todo fue bien. */
    suspend fun refresh(): Boolean =
        try {
            val entities = api.getShows().map { it.toEntity() }
            dao.insertAll(entities)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }

    /** Borra todos los datos locales (se usa al cerrar sesión). */
    suspend fun clearLocalData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
    }
}

private fun ShowDto.toEntity() = ShowEntity(
    id = id,
    name = name ?: "Sin nombre",
    imageUrl = (image?.medium ?: image?.original)?.toHttps(),
    imageLargeUrl = (image?.original ?: image?.medium)?.toHttps(),
    genres = genres?.takeIf { it.isNotEmpty() }?.joinToString(", "),
    status = status,
    language = language,
    premiered = premiered,
    rating = rating?.average,
    network = network?.name ?: webChannel?.name,
    officialSite = officialSite,
    summary = summary
)

private fun String.toHttps() = replaceFirst("http://", "https://")