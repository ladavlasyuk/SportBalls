package com.sportballs.app.mkwsmz

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.content.edit
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun Context.scorebookName(): String {
    val name = "sport_balls.db"
    val target = getDatabasePath(name)
    if (target.exists()) return name
    val previous = databaseList().singleOrNull { it.endsWith(".db") } ?: return name
    val source = getDatabasePath(previous)
    val matches = SQLiteDatabase.openDatabase(source.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
        db.rawQuery("PRAGMA table_info(results)", null).use { cursor ->
            val columns = buildSet {
                while (cursor.moveToNext()) add(cursor.getString(1))
            }
            columns.containsAll(listOf("arena", "mode", "scored", "conceded", "shots", "accurate", "control", "played"))
        }
    }
    if (!matches) return name
    val journals = listOf("-wal", "-journal", "-shm").map { getDatabasePath(previous + it) }
    if (journals.any { it.length() > 0L } || !source.renameTo(target)) return previous
    journals.filter { it.exists() && it.length() == 0L }.forEach { it.delete() }
    return name
}

private class Scorebook(context: Context) : SQLiteOpenHelper(context, context.scorebookName(), null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE results (
            id INTEGER PRIMARY KEY, arena TEXT, mode TEXT, scored INTEGER,
            conceded INTEGER, shots INTEGER, accurate INTEGER, control INTEGER, played INTEGER
        )""")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun read(): List<Record> = readableDatabase.rawQuery(
        "SELECT arena, mode, scored, conceded, shots, accurate, control, played FROM results ORDER BY id DESC",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(Record(Arena.valueOf(cursor.getString(0)), Mode.valueOf(cursor.getString(1)),
                    cursor.getInt(2), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5),
                    cursor.getInt(6), cursor.getLong(7)))
            }
        }
    }

    fun save(record: Record) {
        writableDatabase.insertOrThrow("results", null, ContentValues().apply {
            put("arena", record.arena.name)
            put("mode", record.mode.name)
            put("scored", record.scored)
            put("conceded", record.conceded)
            put("shots", record.shots)
            put("accurate", record.onTarget)
            put("control", record.possession)
            put("played", record.date)
        })
    }

    fun reset(arena: Arena) {
        writableDatabase.delete("results", "arena = ?", arrayOf(arena.name))
    }
}

enum class Page {
    Home, Levels, Stats, History, Settings, Match, Penalty
}

class Season(application: Application) : AndroidViewModel(application) {
    private val book by lazy { Scorebook(application) }
    private val worker = Dispatchers.IO.limitedParallelism(1)
    private val settings = application.getSharedPreferences("preferences", Context.MODE_PRIVATE)

    var records by mutableStateOf(emptyList<Record>())
        private set
    var arena by mutableStateOf(Arena.entries[settings.getInt("arena", 0)])
        private set
    var speed by mutableIntStateOf(settings.getInt("speed", 1))
        private set
    var haptics by mutableStateOf(settings.getBoolean("haptics", true))
        private set
    var page by mutableStateOf(Page.Home)
        private set
    private var previous = Page.Home

    init {
        viewModelScope.launch {
            records = withContext(worker) { book.read() }
        }
    }

    fun select(value: Arena) {
        if (value == arena) return
        arena = value
        settings.edit { putInt("arena", value.ordinal) }
    }

    fun changeSpeed(value: Int) {
        speed = value
        settings.edit { putInt("speed", value) }
    }

    fun toggleFeedback() {
        haptics = !haptics
        settings.edit { putBoolean("haptics", haptics) }
    }

    fun go(destination: Page) {
        previous = if (destination == Page.Settings || destination == Page.Penalty || destination == Page.Match) {
            page
        } else Page.Home
        page = destination
    }

    fun back() {
        page = previous
        previous = Page.Home
    }

    fun record(value: Record) {
        records = listOf(value) + records
        viewModelScope.launch(worker) { book.save(value) }
    }

    fun clearLevel() {
        val current = arena
        records = records.filterNot { it.arena == current }
        viewModelScope.launch(worker) { book.reset(current) }
    }

    override fun onCleared() {
        book.close()
    }
}
