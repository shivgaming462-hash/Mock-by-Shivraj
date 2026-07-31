package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUser(id: String = "current_user"): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserSync(id: String = "current_user"): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: String = "current_user")
}

@Dao
interface TestAttemptDao {
    @Query("SELECT * FROM test_attempts WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAttemptsForUser(userId: String = "current_user"): Flow<List<TestAttemptEntity>>

    @Query("SELECT * FROM test_attempts ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentAttempts(limit: Int = 30): Flow<List<TestAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TestAttemptEntity)
}

@Dao
interface CachedTestDao {
    @Query("SELECT * FROM cached_tests WHERE cacheKey = :key LIMIT 1")
    suspend fun getCachedTest(key: String): CachedTestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedTest(test: CachedTestEntity)

    @Query("DELETE FROM cached_tests WHERE timestamp < :expiryTime")
    suspend fun deleteExpiredTests(expiryTime: Long)
}
