package com.example.habittracker.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Explicit storage codes remain stable if Priority is reordered.
val priorityMigration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE habits_new (
            uid TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT,
            category TEXT NOT NULL, targetCount INTEGER NOT NULL, completedCount INTEGER NOT NULL,
            deadline INTEGER, color INTEGER NOT NULL, createdAt INTEGER NOT NULL, priority INTEGER NOT NULL)""")
        db.execSQL("""INSERT INTO habits_new
            SELECT uid, title, description, category, targetCount, completedCount, deadline, color, createdAt,
                CASE priority WHEN 'LOW' THEN 0 WHEN 'HIGH' THEN 2 ELSE 1 END
            FROM habits""")
        db.execSQL("DROP TABLE habits")
        db.execSQL("ALTER TABLE habits_new RENAME TO habits")
    }
}
