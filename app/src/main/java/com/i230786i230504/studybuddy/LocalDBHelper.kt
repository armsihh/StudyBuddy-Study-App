package com.i230786i230504.studybuddy

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LocalDBHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase?) {

        db?.execSQL("""
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id TEXT UNIQUE,
                email TEXT,
                password TEXT
            );
        """)

        db?.execSQL("""
            CREATE TABLE $TABLE_TASKS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                description TEXT,
                due_date TEXT,
                due_time TEXT,
                is_completed INTEGER,
                user_id TEXT,
                synced INTEGER DEFAULT 1
            );
        """)
    }

    fun saveUserCredentials(userId: String, email: String, password: String) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("user_id", userId)
        cv.put("email", email)
        cv.put("password", password)
        db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    fun validateOfflineLogin(email: String, password: String): Boolean {
        val db = readableDatabase
        val cur = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE email=? AND password=?",
            arrayOf(email, password)
        )
        val ok = cur.moveToFirst()
        cur.close()
        db.close()
        return ok
    }

    fun replaceTasks(userId: Int, tasks: ArrayList<TaskModel>) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "user_id=?", arrayOf(userId.toString()))

        for (task in tasks) {
            val cv = ContentValues()
            cv.put("id", task.id)
            cv.put("title", task.title)
            cv.put("description", task.description)
            cv.put("due_date", task.due_date)
            cv.put("due_time", task.due_time)
            cv.put("is_completed", task.is_completed)
            cv.put("user_id", userId)
            cv.put("synced", 1)
            db.insert(TABLE_TASKS, null, cv)
        }
        db.close()
    }

    fun getTasks(userId: Int): ArrayList<TaskModel> {
        val list = ArrayList<TaskModel>()
        val db = readableDatabase
        val cur = db.rawQuery(
            "SELECT * FROM $TABLE_TASKS WHERE user_id=? ORDER BY id DESC",
            arrayOf(userId.toString())
        )

        while (cur.moveToNext()) {
            list.add(
                TaskModel(
                    cur.getInt(cur.getColumnIndexOrThrow("id")),
                    cur.getString(cur.getColumnIndexOrThrow("title")),
                    cur.getString(cur.getColumnIndexOrThrow("description")),
                    cur.getString(cur.getColumnIndexOrThrow("due_date")),
                    cur.getString(cur.getColumnIndexOrThrow("due_time")),
                    cur.getInt(cur.getColumnIndexOrThrow("is_completed"))
                )
            )
        }

        cur.close()
        db.close()
        return list
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    companion object {
        private const val DB_NAME = "StudyBuddyLocal.db"
        private const val DB_VERSION = 5

        const val TABLE_USERS = "users"
        const val TABLE_TASKS = "tasks"
    }
}
