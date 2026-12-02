package com.example.parkolohaz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.getIntOrNull

class ParkolohazDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "parking.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE parking (id INTEGER PRIMARY KEY AUTOINCREMENT, plate TEXT, arrivalTime INTEGER, departureTime INTEGER, fee INTEGER)".trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking".trimIndent())
        onCreate(db)
    }

    fun addParking(parking: Parkolas) {
        val values = ContentValues().apply {
            put("plate", parking.plate)
            put("arrivalTime", parking.arrivalTime)
        }
        writableDatabase.insert("parking", null, values)
    }

    fun getParkings(): List<Parkolas> {
        val parkings = mutableListOf<Parkolas>()
        val cursor = readableDatabase.query("parking", null, null, null, null, null, null)
        with(cursor) {
            while(moveToNext()) {
                val id = getInt(getColumnIndexOrThrow("id"))
                val plate = getString(getColumnIndexOrThrow("plate"))
                val arrivalTime = getInt(getColumnIndexOrThrow("arrivalTime"))
                val departureTime = getIntOrNull(getColumnIndexOrThrow("departureTime"))
                val fee = getIntOrNull(getColumnIndexOrThrow("fee"))
                parkings.add(Parkolas(id, plate, arrivalTime, departureTime, fee))
            }
            close()
        }
        return parkings
    }

    fun updateParking(parking: Parkolas) {
        val values = ContentValues().apply {
            put("plate", parking.plate)
            put("arrivalTime", parking.arrivalTime)
            put("departureTime", parking.departureTime)
            put("fee", parking.fee)
        }
        writableDatabase.update("parking", values, "id = ?", arrayOf(parking.id.toString()))
    }

    fun deleteParking(id: Int) {
        writableDatabase.delete("parking", "id = ?", arrayOf(id.toString()))
    }
}