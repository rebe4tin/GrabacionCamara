package com.uth.aplicaciongrabacioncamara

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class VideoDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    fun insertVideoPath(path: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME_PATH, path)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    fun getAllVideoPaths(): List<String> {
        val paths = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, arrayOf(COLUMN_NAME_PATH), null, null, null, null, null)
        with(cursor) {
            while (moveToNext()) {
                val path = getString(getColumnIndexOrThrow(COLUMN_NAME_PATH))
                paths.add(path)
            }
        }
        cursor.close()
        return paths
    }

    fun deleteVideoByPath(path: String): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_NAME_PATH = ?", arrayOf(path))
    }

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "Videos.db"
        const val TABLE_NAME = "video_records"
        const val COLUMN_NAME_PATH = "path"

        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE $TABLE_NAME (" +
                    "id INTEGER PRIMARY KEY," +
                    "$COLUMN_NAME_PATH TEXT)"

        private const val SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS $TABLE_NAME"
    }
}