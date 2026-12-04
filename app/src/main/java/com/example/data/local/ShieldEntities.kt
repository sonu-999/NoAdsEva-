package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "filter_sources")
data class FilterSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val url: String,
    val categoryTag: String,
    val isBuiltIn: Boolean,
    val isEnabled: Boolean,
    val domainCount: Int,
    val lastSyncedAt: Long,
    val lastSyncStatus: String,
)

@Entity(tableName = "user_rules")
data class UserRuleEntity(
    @PrimaryKey val domain: String,
    val ruleType: String, // "BLOCK" or "ALLOW"
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "dns_query_logs",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["action", "timestamp"]),
        Index(value = ["domain"]),
    ],
)
data class DnsQueryLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String,
    val action: String, // "BLOCKED" or "ALLOWED"
    val category: String,
    val sourceName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latencyMs: Int = 1,
)

data class CategoryCountRow(
    val category: String,
    val count: Long,
)

data class DomainCountRow(
    val domain: String,
    val category: String,
    val count: Long,
)
