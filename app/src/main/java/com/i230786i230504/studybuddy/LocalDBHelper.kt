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
                due_date TEXT,  -- yyyy-MM-dd format required
                due_time TEXT,
                is_completed INTEGER,
                user_id TEXT,
                synced INTEGER DEFAULT 0
            );
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    // ---------------- SAVE USER FOR OFFLINE LOGIN ----------------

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
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE email=? AND password=?",
            arrayOf(email, password)
        )
        val valid = cursor.moveToFirst()
        cursor.close()
        db.close()
        return valid
    }

    // ---------------- TASK STORAGE + SYNC LOGIC ----------------

    fun saveTask(task: TaskModel, userId: Int) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("title", task.title)
        cv.put("description", task.description)
        cv.put("due_date", task.due_date)
        cv.put("due_time", task.due_time)
        cv.put("is_completed", task.is_completed)
        cv.put("user_id", userId.toString())
        cv.put("synced", 0)
        db.insert(TABLE_TASKS, null, cv)
        db.close()
    }

    fun markTaskSynced(localRowId: Int) {
        val db = writableDatabase
        db.execSQL("UPDATE $TABLE_TASKS SET synced=1 WHERE id=$localRowId")
        db.close()
    }

    fun getUnsyncedTasks(userId: Int): ArrayList<TaskModel> {
        val db = readableDatabase
        val list = ArrayList<TaskModel>()
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TASKS WHERE user_id=? AND synced=0",
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val task = TaskModel(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_time")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("is_completed"))
                )
                list.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun getTasks(userId: Int): ArrayList<TaskModel> {
        val tasks = ArrayList<TaskModel>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TASKS WHERE user_id=? ORDER BY id DESC",
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                tasks.add(
                    TaskModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("due_time")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_completed"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return tasks
    }

    fun clearTasks(userId: Int) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "user_id=?", arrayOf(userId.toString()))
        db.close()
    }

    companion object {
        private const val DB_NAME = "StudyBuddyLocal.db"
        private const val DB_VERSION = 4

        const val TABLE_USERS = "users"
        const val TABLE_TASKS = "tasks"
    }
}
