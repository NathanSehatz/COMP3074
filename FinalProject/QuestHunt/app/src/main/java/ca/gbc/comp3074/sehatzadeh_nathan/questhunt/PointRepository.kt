package ca.gbc.comp3074.sehatzadeh_nathan.questhunt

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PointRepository(context: Context) {

    private val database = QuestDatabase.getDatabase(context)
    private val dao = database.pointOfInterestDao()
    private val preferences = context.getSharedPreferences("QuestHuntProgress", Context.MODE_PRIVATE)

    companion object {
        private val importMutex = Mutex()
    }

    private suspend fun importDefaultPoints() {
        withContext(Dispatchers.IO + NonCancellable) {
            importMutex.withLock {
                if (preferences.getBoolean("default_points_imported", false)) return@withLock

                val defaults = listOf(
                    PointOfInterest(
                        name = "City Park",
                        address = "High Park, Toronto, Ontario, Canada",
                        task = "Find a large tree and identify its species.",
                        tags = listOf("easy", "nature", "info"),
                        rating = preferences.getFloat("rating_1", 0f)
                    ),
                    PointOfInterest(
                        name = "Museum",
                        address = "Royal Ontario Museum, Toronto, Ontario, Canada",
                        task = "Find an exhibit and record one interesting fact.",
                        tags = listOf("easy", "history", "info"),
                        rating = preferences.getFloat("rating_2", 0f)
                    ),
                    PointOfInterest(
                        name = "Library",
                        address = "Toronto Reference Library, Toronto, Ontario, Canada",
                        task = "Find a book about local history.",
                        tags = listOf("easy", "history", "info"),
                        rating = preferences.getFloat("rating_3", 0f)
                    )
                )

                val ids = database.withTransaction {
                    val pending = preferences.getString("default_point_ids", "").orEmpty()
                        .split(",").mapNotNull { it.toIntOrNull() }

                    val alreadyInserted = pending.size == defaults.size &&
                            pending.all { dao.getPointById(it) != null }

                    if (alreadyInserted) {
                        pending
                    } else {
                        val inserted = defaults.map { dao.insert(it).toInt() }
                        check(preferences.edit()
                            .putString("default_point_ids", inserted.joinToString(","))
                            .commit())
                        inserted
                    }
                }

                val editor = preferences.edit()
                ids.forEachIndexed { index, id ->
                    editor.putBoolean("location_${id + 1000}",
                        preferences.getBoolean("location_${index + 1}", false))
                }
                check(editor.putBoolean("default_points_imported", true)
                    .remove("default_point_ids").commit())
            }
        }
    }

    suspend fun addPoint(point: PointOfInterest): Long {
        importDefaultPoints()
        return dao.insert(point)
    }

    suspend fun updatePoint(point: PointOfInterest) {
        dao.update(point)
    }

    suspend fun deletePoint(point: PointOfInterest) {
        dao.delete(point)
    }

    suspend fun getAllPoints(): List<PointOfInterest> {
        importDefaultPoints()
        return dao.getAllPoints()
    }

    suspend fun getPointById(id: Int): PointOfInterest? {
        return dao.getPointById(id)
    }

    suspend fun searchPoints(query: String): List<PointOfInterest> {
        importDefaultPoints()
        return dao.searchPoints(query)
    }
}
