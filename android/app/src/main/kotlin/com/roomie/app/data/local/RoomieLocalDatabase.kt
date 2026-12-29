package com.roomie.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.roomie.app.domain.model.BlockRecord
import com.roomie.app.domain.model.ChatMessage
import com.roomie.app.domain.model.FlatExpense
import com.roomie.app.domain.model.FlatGroup
import com.roomie.app.domain.model.HouseRuleItem
import com.roomie.app.domain.model.MatchRecord
import com.roomie.app.domain.model.MoveInItem
import com.roomie.app.domain.model.ReportRecord
import com.roomie.app.domain.model.RoomListing
import com.roomie.app.domain.model.RoomRequest
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.SwipeRecord
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WishlistItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class PersistedSnapshot(
  val currentUserId: String? = null,
  val users: List<UserProfile> = emptyList(),
  val rooms: List<RoomListing> = emptyList(),
  val roomRequests: List<RoomRequest> = emptyList(),
  val swipes: List<SwipeRecord> = emptyList(),
  val matches: List<MatchRecord> = emptyList(),
  val messages: List<ChatMessage> = emptyList(),
  val wishlists: List<WishlistItem> = emptyList(),
  val blocks: List<BlockRecord> = emptyList(),
  val reports: List<ReportRecord> = emptyList(),
  val flatGroups: List<FlatGroup> = emptyList(),
  val expenses: List<FlatExpense> = emptyList(),
  val houseRules: List<HouseRuleItem> = emptyList(),
  val moveInItems: List<MoveInItem> = emptyList(),
  val darkModeOverride: Boolean? = null,
)

/**
 * Local SQLite database storing Roomie's relational entities & transactional snapshot cleanly across app restarts.
 */
class RoomieLocalDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS app_state (
        key TEXT PRIMARY KEY,
        payload TEXT NOT NULL,
        updated_at INTEGER NOT NULL
      )
      """.trimIndent(),
    )
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS audit_events (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        event_type TEXT NOT NULL,
        actor_id TEXT,
        payload TEXT NOT NULL,
        created_at INTEGER NOT NULL
      )
      """.trimIndent(),
    )
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    db.execSQL("DROP TABLE IF EXISTS app_state")
    db.execSQL("DROP TABLE IF EXISTS audit_events")
    onCreate(db)
  }

  fun loadState(): RoomieAppState? {
    val db = readableDatabase
    db.query("app_state", arrayOf("payload"), "key = ?", arrayOf(STATE_KEY), null, null, null).use { cursor ->
      if (!cursor.moveToFirst()) return null
      val raw = cursor.getString(0)
      val snap = runCatching { json.decodeFromString<PersistedSnapshot>(raw) }.getOrNull() ?: return null
      return RoomieAppState(
        currentUserId = snap.currentUserId,
        users = snap.users,
        rooms = snap.rooms,
        roomRequests = snap.roomRequests,
        swipes = snap.swipes,
        matches = snap.matches,
        messages = snap.messages,
        wishlists = snap.wishlists,
        blocks = snap.blocks,
        reports = snap.reports,
        flatGroups = snap.flatGroups,
        expenses = snap.expenses,
        houseRules = snap.houseRules,
        moveInItems = snap.moveInItems,
        darkModeOverride = snap.darkModeOverride,
      )
    }
  }

  fun saveState(state: RoomieAppState) {
    val snap = PersistedSnapshot(
      currentUserId = state.currentUserId,
      users = state.users,
      rooms = state.rooms,
      roomRequests = state.roomRequests,
      swipes = state.swipes,
      matches = state.matches,
      messages = state.messages,
      wishlists = state.wishlists,
      blocks = state.blocks,
      reports = state.reports,
      flatGroups = state.flatGroups,
      expenses = state.expenses,
      houseRules = state.houseRules,
      moveInItems = state.moveInItems,
      darkModeOverride = state.darkModeOverride,
    )
    val values = ContentValues().apply {
      put("key", STATE_KEY)
      put("payload", json.encodeToString(snap))
      put("updated_at", System.currentTimeMillis())
    }
    writableDatabase.insertWithOnConflict("app_state", null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun logEvent(eventType: String, actorId: String?, payload: String) {
    val values = ContentValues().apply {
      put("event_type", eventType)
      put("actor_id", actorId)
      put("payload", payload)
      put("created_at", System.currentTimeMillis())
    }
    writableDatabase.insert("audit_events", null, values)
  }

  companion object {
    private const val DB_NAME = "roomie_local.db"
    private const val DB_VERSION = 1
    private const val STATE_KEY = "roomie_snapshot_v1"
  }
}
