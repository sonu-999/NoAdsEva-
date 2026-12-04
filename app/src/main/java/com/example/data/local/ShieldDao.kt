package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShieldDao {

    @Query("SELECT * FROM filter_sources ORDER BY isBuiltIn DESC, name ASC")
    fun observeFilterSources(): Flow<List<FilterSourceEntity>>

    @Query("SELECT * FROM filter_sources")
    suspend fun getAllFilterSources(): List<FilterSourceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSourcesIfMissing(sources: List<FilterSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSource(source: FilterSourceEntity)

    @Query("UPDATE filter_sources SET isEnabled = :enabled WHERE id = :id")
    suspend fun setSourceEnabled(id: String, enabled: Boolean)

    @Query(
        "UPDATE filter_sources SET domainCount = :count, lastSyncedAt = :syncedAt, lastSyncStatus = :status WHERE id = :id"
    )
    suspend fun updateSourceSyncInfo(id: String, count: Int, syncedAt: Long, status: String)

    @Query("DELETE FROM filter_sources WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomSource(id: String)

    @Query("SELECT * FROM user_rules ORDER BY createdAt DESC")
    fun observeUserRules(): Flow<List<UserRuleEntity>>

    @Query("SELECT * FROM user_rules")
    suspend fun getAllUserRules(): List<UserRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserRule(rule: UserRuleEntity)

    @Query("DELETE FROM user_rules WHERE domain = :domain")
    suspend fun deleteUserRule(domain: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DnsQueryLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<DnsQueryLogEntity>)

    @Query("SELECT * FROM dns_query_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentLogs(limit: Int = 120): Flow<List<DnsQueryLogEntity>>

    @Query("SELECT * FROM dns_query_logs WHERE timestamp >= :since ORDER BY timestamp ASC")
    fun observeLogsSince(since: Long): Flow<List<DnsQueryLogEntity>>

    @Query("SELECT COUNT(*) FROM dns_query_logs WHERE action = 'BLOCKED'")
    fun observeTotalBlockedCount(): Flow<Long>

    @Query("SELECT COUNT(*) FROM dns_query_logs WHERE action = 'ALLOWED'")
    fun observeTotalAllowedCount(): Flow<Long>

    @Query("SELECT COUNT(*) FROM dns_query_logs WHERE action = 'BLOCKED' AND timestamp >= :since")
    fun observeBlockedCountSince(since: Long): Flow<Long>

    @Query("SELECT COUNT(*) FROM dns_query_logs WHERE action = 'ALLOWED' AND timestamp >= :since")
    fun observeAllowedCountSince(since: Long): Flow<Long>

    @Query(
        "SELECT category, COUNT(*) AS count FROM dns_query_logs " +
            "WHERE action = 'BLOCKED' AND timestamp >= :since GROUP BY category ORDER BY count DESC"
    )
    fun observeCategoryBreakdown(since: Long): Flow<List<CategoryCountRow>>

    @Query(
        "SELECT domain, category, COUNT(*) AS count FROM dns_query_logs " +
            "WHERE action = 'BLOCKED' AND timestamp >= :since GROUP BY domain ORDER BY count DESC LIMIT :limit"
    )
    fun observeTopBlockedDomains(since: Long, limit: Int = 8): Flow<List<DomainCountRow>>

    @Query("DELETE FROM dns_query_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM dns_query_logs WHERE timestamp < :olderThan")
    suspend fun pruneOldLogs(olderThan: Long)
}
