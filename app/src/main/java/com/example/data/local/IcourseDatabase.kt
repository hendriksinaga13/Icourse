package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ParentConsentEntity::class,
        EducationLevelEntity::class,
        GradeEntity::class,
        SubjectEntity::class,
        ChildProfileEntity::class,
        ChapterEntity::class,
        QuizQuestionEntity::class,
        TeacherProfileEntity::class,
        ClassTypeEntity::class,
        ClassSessionEntity::class,
        BookingEntity::class,
        SubscriptionPlanEntity::class,
        SubscriptionEntity::class,
        VoucherEntity::class,
        FaqItemEntity::class,
        SafetyReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IcourseDatabase : RoomDatabase() {
    abstract fun userAndConsentDao(): UserAndConsentDao
    abstract fun childProfileDao(): ChildProfileDao
    abstract fun curriculumDao(): CurriculumDao
    abstract fun scheduleAndBillingDao(): ScheduleAndBillingDao
    abstract fun supportDao(): SupportDao

    companion object {
        @Volatile
        private var INSTANCE: IcourseDatabase? = null

        fun getInstance(context: Context): IcourseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IcourseDatabase::class.java,
                    "icourse_mvp.db"
                ).build().also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): IcourseDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                IcourseDatabase::class.java
            ).allowMainThreadQueries().build()
        }
    }
}
