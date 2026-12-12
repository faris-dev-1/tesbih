package com.tasbihpro.app.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.UUID

object PresetSeeder {
    fun seed(db: SupportSQLiteDatabase) {
        val rows = listOf(
            Triple("SubhanAllah", "سُبْحَانَ اللَّهِ", 33),
            Triple("Alhamdulillah", "الْحَمْدُ لِلَّهِ", 33),
            Triple("Allahu Akbar", "اللَّهُ أَكْبَرُ", 34),
            Triple("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", 100),
            Triple("La ilaha illallah", "لَا إِلَهَ إِلَّا اللَّهُ", 100),
            Triple("Salawat upon the Prophet", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", 100),
            Triple("SubhanAllahi wa bihamdihi", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 100)
        )
        rows.forEachIndexed { index, (title, arabic, target) ->
            // Stable IDs and initial timestamps keep a fresh install from overriding cloud progress.
            db.execSQL("""INSERT INTO dhikrs(id,title,arabicText,currentCount,targetCount,reminderInterval,
                lapsCompleted,isArchived,isPreset,sortOrder,createdAt,updatedAt,isDeleted,completedBoundary)
                VALUES(?,?,?,0,?,0,0,0,1,?,0,0,0,0)""",
                arrayOf<Any>(UUID.nameUUIDFromBytes(title.toByteArray()).toString(), title, arabic, target, index))
        }
    }
}
