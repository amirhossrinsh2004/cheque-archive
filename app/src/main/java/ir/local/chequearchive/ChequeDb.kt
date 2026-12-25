package ir.local.chequearchive

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Cheque(val id: Long, val number: String, val front: String, val back: String, val created: Long)

class ChequeDb(context: Context) : SQLiteOpenHelper(context, "cheques.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE cheques (id INTEGER PRIMARY KEY AUTOINCREMENT, number TEXT NOT NULL UNIQUE, front TEXT NOT NULL, back TEXT NOT NULL, created INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun save(number: String, front: String, back: String): Boolean {
        val v = ContentValues().apply { put("number", number); put("front", front); put("back", back); put("created", System.currentTimeMillis()) }
        return writableDatabase.insertWithOnConflict("cheques", null, v, SQLiteDatabase.CONFLICT_REPLACE) != -1L
    }
    fun search(q: String): List<Cheque> {
        val result = mutableListOf<Cheque>()
        readableDatabase.query("cheques", arrayOf("id","number","front","back","created"), "number LIKE ?", arrayOf("%$q%"), null, null, "created DESC", "100").use { c ->
            while (c.moveToNext()) result.add(Cheque(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)))
        }
        return result
    }
}
